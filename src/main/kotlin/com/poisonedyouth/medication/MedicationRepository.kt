package com.poisonedyouth.medication

import dev.andrewohara.dynamokt.DataClassTableSchema
import dev.andrewohara.dynamokt.DynamoKtTable
import dev.andrewohara.dynamokt.DynamoKtTableSchema
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedAsyncClient
import software.amazon.awssdk.enhanced.dynamodb.Key
import software.amazon.awssdk.enhanced.dynamodb.model.Page
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional
import software.amazon.awssdk.enhanced.dynamodb.model.QueryEnhancedRequest
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.*

class MedicationRepository(private val dynamoDbEnhancedClient: DynamoDbEnhancedAsyncClient) {
    
    private val medicationTable = dynamoDbEnhancedClient.table("Medication", DataClassTableSchema(Medication::class))
    private val calendarTable = dynamoDbEnhancedClient.table("MedicationCalendar", DataClassTableSchema(MedicationCalendar::class))
    
    // MARK: - Medication Operations
    
    suspend fun createMedication(medication: Medication): Medication {
        return medicationTable.putItem(medication).await()
    }
    
    suspend fun getMedication(id: String, userId: String): Medication? {
        val key = Key.builder()
            .partitionValue(id)
            .sortValue(userId)
            .build()
        return medicationTable.getItem(key).await()
    }
    
    suspend fun updateMedication(medication: Medication): Medication {
        return medicationTable.updateItem(medication).await()
    }
    
    suspend fun deleteMedication(id: String, userId: String) {
        val key = Key.builder()
            .partitionValue(id)
            .sortValue(userId)
            .build()
        medicationTable.deleteItem(key).await()
    }
    
    suspend fun getMedicationsByUser(userId: String): List<Medication> {
        val queryConditional = QueryConditional.sortBeginsWith(
            Key.builder().partitionValue(userId).build()
        )
        
        val queryRequest = QueryEnhancedRequest.builder()
            .queryConditional(queryConditional)
            .build()
        
        val pages = calendarTable.query(queryRequest).await()
        return pages.flatMap { it.items() }
    }
    
    // MARK: - Bitmap Operations
    
    suspend fun recordDose(userId: String, medicationId: String, date: String, mealType: MealType, taken: Boolean) {
        val (year, month, day) = parseDate(date)
        val calendarId = "MED#$userId#$year-$month"
        
        // Obtener o crear el calendario del mes
        var calendar = getCalendar(calendarId, userId) ?: createCalendar(userId, year, month)
        
        // Actualizar el bitmap correspondiente
        calendar = when (mealType) {
            MealType.BREAKFAST -> calendar.copy(
                breakfastBitmap = updateBitmap(calendar.breakfastBitmap, day - 1, taken)
            )
            MealType.LUNCH -> calendar.copy(
                lunchBitmap = updateBitmap(calendar.lunchBitmap, day - 1, taken)
            )
            MealType.DINNER -> calendar.copy(
                dinnerBitmap = updateBitmap(calendar.dinnerBitmap, day - 1, taken)
            )
        }
        
        calendar = calendar.copy(updatedAt = LocalDateTime.now())
        calendarTable.putItem(calendar).await()
    }
    
    suspend fun recordSideEffect(userId: String, date: String, sideEffect: String, hasEffect: Boolean) {
        val (year, month, day) = parseDate(date)
        val calendarId = "MED#$userId#$year-$month"
        
        var calendar = getCalendar(calendarId, userId) ?: createCalendar(userId, year, month)
        
        calendar = when (sideEffect.lowercase()) {
            "nausea" -> calendar.copy(
                sideEffectNauseaBitmap = updateBitmap(calendar.sideEffectNauseaBitmap, day - 1, hasEffect)
            )
            "dizziness" -> calendar.copy(
                sideEffectDizzinessBitmap = updateBitmap(calendar.sideEffectDizzinessBitmap, day - 1, hasEffect)
            )
            "fatigue" -> calendar.copy(
                sideEffectFatigueBitmap = updateBitmap(calendar.sideEffectFatigueBitmap, day - 1, hasEffect)
            )
            "headache" -> calendar.copy(
                sideEffectHeadacheBitmap = updateBitmap(calendar.sideEffectHeadacheBitmap, day - 1, hasEffect)
            )
            else -> calendar
        }
        
        calendar = calendar.copy(updatedAt = LocalDateTime.now())
        calendarTable.putItem(calendar).await()
    }
    
    suspend fun getCalendar(userId: String, year: Int, month: Int): MedicationCalendar? {
        val calendarId = "MED#$userId#$year-$month"
        return getCalendar(calendarId, userId)
    }
    
    private suspend fun getCalendar(calendarId: String, userId: String): MedicationCalendar? {
        val key = Key.builder()
            .partitionValue(calendarId)
            .sortValue(userId)
            .build()
        return calendarTable.getItem(key).await()
    }
    
    private suspend fun createCalendar(userId: String, year: Int, month: Int): MedicationCalendar {
        val calendarId = "MED#$userId#$year-$month"
        val calendar = MedicationCalendar(
            id = calendarId,
            userId = userId,
            year = year,
            month = month
        )
        return calendarTable.putItem(calendar).await()
    }
    
    // MARK: - Bitmap Utility Functions
    
    private fun updateBitmap(bitmap: Long, position: Int, value: Boolean): Long {
        val mask = 1L shl position
        return if (value) {
            bitmap or mask
        } else {
            bitmap and mask.inv()
        }
    }
    
    fun getBitFromBitmap(bitmap: Long, position: Int): Boolean {
        val mask = 1L shl position
        return (bitmap and mask) != 0L
    }
    
    fun countSetBits(bitmap: Long): Int {
        return bitmap.countOneBits()
    }
    
    fun getDaysWithBitSet(bitmap: Long): List<Int> {
        val days = mutableListOf<Int>()
        for (i in 0..30) { // 31 días máximo
            if (getBitFromBitmap(bitmap, i)) {
                days.add(i + 1)
            }
        }
        return days
    }
    
    // MARK: - Advanced Queries using Bitmap Operations
    
    suspend fun getAdherenceRate(userId: String, year: Int, month: Int): Double {
        val calendar = getCalendar(userId, year, month) ?: return 0.0
        
        val totalExpected = getDaysInMonth(year, month) * 3 // 3 comidas por día
        val totalTaken = countSetBits(calendar.breakfastBitmap) + 
                        countSetBits(calendar.lunchBitmap) + 
                        countSetBits(calendar.dinnerBitmap)
        
        return if (totalExpected > 0) (totalTaken.toDouble() / totalExpected) * 100 else 0.0
    }
    
    suspend fun getDaysWithSideEffects(userId: String, year: Int, month: Int): List<Int> {
        val calendar = getCalendar(userId, year, month) ?: return emptyList()
        
        val sideEffectBitmap = calendar.sideEffectNauseaBitmap or 
                              calendar.sideEffectDizzinessBitmap or 
                              calendar.sideEffectFatigueBitmap or 
                              calendar.sideEffectHeadacheBitmap
        
        return getDaysWithBitSet(sideEffectBitmap)
    }
    
    suspend fun getPerfectAdherenceDays(userId: String, year: Int, month: Int): List<Int> {
        val calendar = getCalendar(userId, year, month) ?: return emptyList()
        
        val perfectDays = mutableListOf<Int>()
        val daysInMonth = getDaysInMonth(year, month)
        
        for (day in 1..daysInMonth) {
            val dayIndex = day - 1
            val breakfast = getBitFromBitmap(calendar.breakfastBitmap, dayIndex)
            val lunch = getBitFromBitmap(calendar.lunchBitmap, dayIndex)
            val dinner = getBitFromBitmap(calendar.dinnerBitmap, dayIndex)
            
            if (breakfast && lunch && dinner) {
                perfectDays.add(day)
            }
        }
        
        return perfectDays
    }
    
    // MARK: - Helper Functions
    
    private fun parseDate(date: String): Triple<Int, Int, Int> {
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        val localDate = java.time.LocalDate.parse(date, formatter)
        return Triple(localDate.year, localDate.monthValue, localDate.dayOfMonth)
    }
    
    private fun getDaysInMonth(year: Int, month: Int): Int {
        return java.time.YearMonth.of(year, month).lengthOfMonth()
    }
    
    fun getCalendarForMonth(userId: String, year: Int, month: Int): CalendarResponse {
        val calendar = getCalendar(userId, year, month) ?: return CalendarResponse(userId, year, month, emptyList())
        val daysInMonth = getDaysInMonth(year, month)
        
        val days = (1..daysInMonth).map { day ->
            val dayIndex = day - 1
            val breakfast = getBitFromBitmap(calendar.breakfastBitmap, dayIndex)
            val lunch = getBitFromBitmap(calendar.lunchBitmap, dayIndex)
            val dinner = getBitFromBitmap(calendar.dinnerBitmap, dayIndex)
            
            val sideEffects = mutableListOf<String>()
            if (getBitFromBitmap(calendar.sideEffectNauseaBitmap, dayIndex)) sideEffects.add("nausea")
            if (getBitFromBitmap(calendar.sideEffectDizzinessBitmap, dayIndex)) sideEffects.add("dizziness")
            if (getBitFromBitmap(calendar.sideEffectFatigueBitmap, dayIndex)) sideEffects.add("fatigue")
            if (getBitFromBitmap(calendar.sideEffectHeadacheBitmap, dayIndex)) sideEffects.add("headache")
            
            val adherenceStatus = when {
                breakfast && lunch && dinner -> AdherenceStatus.TAKEN_ON_TIME
                breakfast || lunch || dinner -> AdherenceStatus.TAKEN_LATE
                else -> AdherenceStatus.SKIPPED
            }
            
            DayRecord(
                day = day,
                breakfast = breakfast,
                lunch = lunch,
                dinner = dinner,
                adherenceStatus = adherenceStatus,
                sideEffects = sideEffects
            )
        }
        
        return CalendarResponse(userId, year, month, days)
    }
} 