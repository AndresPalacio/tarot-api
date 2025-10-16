package com.poisonedyouth.medication

import dev.andrewohara.dynamokt.DynamoKtTable
import dev.andrewohara.dynamokt.DynamoKtAttribute
import kotlinx.serialization.Serializable
import java.time.LocalDateTime

@Serializable
@DynamoKtTable(tableName = "Medication")
data class Medication(
    @DynamoKtAttribute(partitionKey = true)
    val id: String,
    
    @DynamoKtAttribute(sortKey = true)
    val userId: String,
    
    val name: String,
    val description: String? = null,
    val dosage: String, // "1 tablet", "2 capsules", etc.
    val frequency: String, // "daily", "twice daily", "three times daily"
    val instructions: String? = null,
    val startDate: LocalDateTime,
    val endDate: LocalDateTime? = null,
    val isActive: Boolean = true,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val updatedAt: LocalDateTime = LocalDateTime.now()
)

@Serializable
@DynamoKtTable(tableName = "MedicationCalendar")
data class MedicationCalendar(
    @DynamoKtAttribute(partitionKey = true)
    val id: String, // Format: "MED#${userId}#${year}-${month}"
    
    @DynamoKtAttribute(sortKey = true)
    val userId: String,
    
    val year: Int,
    val month: Int,
    
    // Bitmap para cada tipo de comida - optimizado para 31 días
    val breakfastBitmap: Long = 0L,  // 1 bit por día (0 = no tomado, 1 = tomado)
    val lunchBitmap: Long = 0L,      // 1 bit por día
    val dinnerBitmap: Long = 0L,     // 1 bit por día
    
    // Bitmap para estados de adherencia (opcional, para casos más complejos)
    val takenOnTimeBitmap: Long = 0L,    // Tomado a tiempo
    val takenLateBitmap: Long = 0L,      // Tomado tarde
    val skippedBitmap: Long = 0L,        // No tomado
    
    // Bitmap para efectos secundarios (múltiples pueden estar activos simultáneamente)
    val sideEffectNauseaBitmap: Long = 0L,
    val sideEffectDizzinessBitmap: Long = 0L,
    val sideEffectFatigueBitmap: Long = 0L,
    val sideEffectHeadacheBitmap: Long = 0L,
    
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val updatedAt: LocalDateTime = LocalDateTime.now()
)

@Serializable
data class MedicationDose(
    val medicationId: String,
    val date: String, // YYYY-MM-DD format
    val mealType: MealType,
    val taken: Boolean,
    val takenAt: LocalDateTime? = null,
    val notes: String? = null
)

@Serializable
enum class MealType {
    BREAKFAST,
    LUNCH,
    DINNER
}

@Serializable
enum class AdherenceStatus {
    TAKEN_ON_TIME,
    TAKEN_LATE,
    SKIPPED
}

@Serializable
data class MedicationResponse(
    val id: String,
    val name: String,
    val description: String?,
    val dosage: String,
    val frequency: String,
    val instructions: String?,
    val startDate: String,
    val endDate: String?,
    val isActive: Boolean,
    val adherenceRate: Double? = null
)

@Serializable
data class CreateMedicationRequest(
    val name: String,
    val description: String? = null,
    val dosage: String,
    val frequency: String,
    val instructions: String? = null,
    val startDate: String,
    val endDate: String? = null
)

@Serializable
data class UpdateMedicationRequest(
    val name: String? = null,
    val description: String? = null,
    val dosage: String? = null,
    val frequency: String? = null,
    val instructions: String? = null,
    val endDate: String? = null,
    val isActive: Boolean? = null
)

@Serializable
data class RecordDoseRequest(
    val medicationId: String,
    val date: String, // YYYY-MM-DD
    val mealType: MealType,
    val taken: Boolean,
    val notes: String? = null
)

@Serializable
data class CalendarResponse(
    val userId: String,
    val year: Int,
    val month: Int,
    val days: List<DayRecord>
)

@Serializable
data class DayRecord(
    val day: Int,
    val breakfast: Boolean,
    val lunch: Boolean,
    val dinner: Boolean,
    val adherenceStatus: AdherenceStatus?,
    val sideEffects: List<String>
) 