package com.poisonedyouth.medication

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.*

class MedicationService(private val medicationRepository: MedicationRepository) {
    
    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    private val dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")
    
    // MARK: - Medication CRUD Operations
    
    suspend fun createMedication(userId: String, request: CreateMedicationRequest): MedicationResponse {
        val medication = Medication(
            id = UUID.randomUUID().toString(),
            userId = userId,
            name = request.name,
            description = request.description,
            dosage = request.dosage,
            frequency = request.frequency,
            instructions = request.instructions,
            startDate = LocalDateTime.parse(request.startDate, dateTimeFormatter),
            endDate = request.endDate?.let { LocalDateTime.parse(it, dateTimeFormatter) }
        )
        
        val createdMedication = medicationRepository.createMedication(medication)
        return mapToResponse(createdMedication)
    }
    
    suspend fun getMedication(id: String, userId: String): MedicationResponse? {
        val medication = medicationRepository.getMedication(id, userId) ?: return null
        val adherenceRate = calculateAdherenceRate(medication)
        return mapToResponse(medication, adherenceRate)
    }
    
    suspend fun updateMedication(id: String, userId: String, request: UpdateMedicationRequest): MedicationResponse? {
        val existingMedication = medicationRepository.getMedication(id, userId) ?: return null
        
        val updatedMedication = existingMedication.copy(
            name = request.name ?: existingMedication.name,
            description = request.description ?: existingMedication.description,
            dosage = request.dosage ?: existingMedication.dosage,
            frequency = request.frequency ?: existingMedication.frequency,
            instructions = request.instructions ?: existingMedication.instructions,
            endDate = request.endDate?.let { LocalDateTime.parse(it, dateTimeFormatter) } ?: existingMedication.endDate,
            isActive = request.isActive ?: existingMedication.isActive,
            updatedAt = LocalDateTime.now()
        )
        
        val medication = medicationRepository.updateMedication(updatedMedication)
        val adherenceRate = calculateAdherenceRate(medication)
        return mapToResponse(medication, adherenceRate)
    }
    
    suspend fun deleteMedication(id: String, userId: String): Boolean {
        return try {
            medicationRepository.deleteMedication(id, userId)
            true
        } catch (e: Exception) {
            false
        }
    }
    
    suspend fun getMedicationsByUser(userId: String): List<MedicationResponse> {
        val medications = medicationRepository.getMedicationsByUser(userId)
        return medications.map { medication ->
            val adherenceRate = calculateAdherenceRate(medication)
            mapToResponse(medication, adherenceRate)
        }
    }
    
    // MARK: - Dose Recording Operations
    
    suspend fun recordDose(userId: String, request: RecordDoseRequest): Boolean {
        return try {
            medicationRepository.recordDose(
                userId = userId,
                medicationId = request.medicationId,
                date = request.date,
                mealType = request.mealType,
                taken = request.taken
            )
            true
        } catch (e: Exception) {
            false
        }
    }
    
    suspend fun recordSideEffect(userId: String, date: String, sideEffect: String, hasEffect: Boolean): Boolean {
        return try {
            medicationRepository.recordSideEffect(userId, date, sideEffect, hasEffect)
            true
        } catch (e: Exception) {
            false
        }
    }
    
    // MARK: - Calendar and Analytics Operations
    
    suspend fun getCalendar(userId: String, year: Int, month: Int): CalendarResponse {
        return medicationRepository.getCalendarForMonth(userId, year, month)
    }
    
    suspend fun getAdherenceRate(userId: String, year: Int, month: Int): Double {
        return medicationRepository.getAdherenceRate(userId, year, month)
    }
    
    suspend fun getDaysWithSideEffects(userId: String, year: Int, month: Int): List<Int> {
        return medicationRepository.getDaysWithSideEffects(userId, year, month)
    }
    
    suspend fun getPerfectAdherenceDays(userId: String, year: Int, month: Int): List<Int> {
        return medicationRepository.getPerfectAdherenceDays(userId, year, month)
    }
    
    suspend fun getMonthlyStats(userId: String, year: Int, month: Int): Map<String, Any> {
        val adherenceRate = medicationRepository.getAdherenceRate(userId, year, month)
        val daysWithSideEffects = medicationRepository.getDaysWithSideEffects(userId, year, month)
        val perfectDays = medicationRepository.getPerfectAdherenceDays(userId, year, month)
        val calendar = medicationRepository.getCalendar(userId, year, month)
        
        val totalDays = calendar?.let { getDaysInMonth(year, month) } ?: 0
        val totalExpectedDoses = totalDays * 3 // 3 comidas por día
        
        val totalTakenDoses = calendar?.let { cal ->
            medicationRepository.countSetBits(cal.breakfastBitmap) +
            medicationRepository.countSetBits(cal.lunchBitmap) +
            medicationRepository.countSetBits(cal.dinnerBitmap)
        } ?: 0
        
        return mapOf(
            "adherenceRate" to adherenceRate,
            "totalDays" to totalDays,
            "totalExpectedDoses" to totalExpectedDoses,
            "totalTakenDoses" to totalTakenDoses,
            "daysWithSideEffects" to daysWithSideEffects,
            "perfectAdherenceDays" to perfectDays,
            "perfectAdherenceCount" to perfectDays.size
        )
    }
    
    // MARK: - Advanced Analytics
    
    suspend fun getStreakAnalysis(userId: String, year: Int, month: Int): Map<String, Any> {
        val calendar = medicationRepository.getCalendar(userId, year, month) ?: return emptyMap()
        val daysInMonth = getDaysInMonth(year, month)
        
        var currentStreak = 0
        var maxStreak = 0
        var missedDays = 0
        
        for (day in 1..daysInMonth) {
            val dayIndex = day - 1
            val breakfast = medicationRepository.getBitFromBitmap(calendar.breakfastBitmap, dayIndex)
            val lunch = medicationRepository.getBitFromBitmap(calendar.lunchBitmap, dayIndex)
            val dinner = medicationRepository.getBitFromBitmap(calendar.dinnerBitmap, dayIndex)
            
            if (breakfast && lunch && dinner) {
                currentStreak++
                maxStreak = maxOf(maxStreak, currentStreak)
            } else {
                if (currentStreak > 0) {
                    missedDays++
                }
                currentStreak = 0
            }
        }
        
        return mapOf(
            "maxStreak" to maxStreak,
            "currentStreak" to currentStreak,
            "missedDays" to missedDays,
            "completionRate" to if (daysInMonth > 0) ((daysInMonth - missedDays).toDouble() / daysInMonth) * 100 else 0.0
        )
    }
    
    suspend fun getSideEffectAnalysis(userId: String, year: Int, month: Int): Map<String, Any> {
        val calendar = medicationRepository.getCalendar(userId, year, month) ?: return emptyMap()
        val daysInMonth = getDaysInMonth(year, month)
        
        val sideEffectCounts = mutableMapOf<String, Int>()
        var daysWithAnySideEffect = 0
        
        for (day in 1..daysInMonth) {
            val dayIndex = day - 1
            val hasNausea = medicationRepository.getBitFromBitmap(calendar.sideEffectNauseaBitmap, dayIndex)
            val hasDizziness = medicationRepository.getBitFromBitmap(calendar.sideEffectDizzinessBitmap, dayIndex)
            val hasFatigue = medicationRepository.getBitFromBitmap(calendar.sideEffectFatigueBitmap, dayIndex)
            val hasHeadache = medicationRepository.getBitFromBitmap(calendar.sideEffectHeadacheBitmap, dayIndex)
            
            if (hasNausea) {
                sideEffectCounts["nausea"] = sideEffectCounts.getOrDefault("nausea", 0) + 1
            }
            if (hasDizziness) {
                sideEffectCounts["dizziness"] = sideEffectCounts.getOrDefault("dizziness", 0) + 1
            }
            if (hasFatigue) {
                sideEffectCounts["fatigue"] = sideEffectCounts.getOrDefault("fatigue", 0) + 1
            }
            if (hasHeadache) {
                sideEffectCounts["headache"] = sideEffectCounts.getOrDefault("headache", 0) + 1
            }
            
            if (hasNausea || hasDizziness || hasFatigue || hasHeadache) {
                daysWithAnySideEffect++
            }
        }
        
        return mapOf(
            "sideEffectCounts" to sideEffectCounts,
            "daysWithAnySideEffect" to daysWithAnySideEffect,
            "sideEffectFrequency" to if (daysInMonth > 0) (daysWithAnySideEffect.toDouble() / daysInMonth) * 100 else 0.0
        )
    }
    
    // MARK: - Helper Functions
    
    private suspend fun calculateAdherenceRate(medication: Medication): Double? {
        val now = LocalDateTime.now()
        val startDate = medication.startDate
        val endDate = medication.endDate ?: now
        
        if (startDate.isAfter(now)) return null
        
        val startYear = startDate.year
        val startMonth = startDate.monthValue
        val endYear = endDate.year
        val endMonth = endDate.monthValue
        
        var totalAdherence = 0.0
        var monthCount = 0
        
        var currentYear = startYear
        var currentMonth = startMonth
        
        while (currentYear < endYear || (currentYear == endYear && currentMonth <= endMonth)) {
            val adherence = medicationRepository.getAdherenceRate(medication.userId, currentYear, currentMonth)
            totalAdherence += adherence
            monthCount++
            
            currentMonth++
            if (currentMonth > 12) {
                currentMonth = 1
                currentYear++
            }
        }
        
        return if (monthCount > 0) totalAdherence / monthCount else null
    }
    
    private fun mapToResponse(medication: Medication, adherenceRate: Double? = null): MedicationResponse {
        return MedicationResponse(
            id = medication.id,
            name = medication.name,
            description = medication.description,
            dosage = medication.dosage,
            frequency = medication.frequency,
            instructions = medication.instructions,
            startDate = medication.startDate.format(dateTimeFormatter),
            endDate = medication.endDate?.format(dateTimeFormatter),
            isActive = medication.isActive,
            adherenceRate = adherenceRate
        )
    }
    
    private fun getDaysInMonth(year: Int, month: Int): Int {
        return java.time.YearMonth.of(year, month).lengthOfMonth()
    }
} 