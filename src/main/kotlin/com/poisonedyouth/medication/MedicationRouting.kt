package com.poisonedyouth.medication

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.json.Json

fun Route.configureMedicationRouting(medicationService: MedicationService) {
    route("/api/medications") {
        
        // MARK: - Medication CRUD Operations
        
        post {
            try {
                val userId = call.request.header("X-User-ID") ?: return@post call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "X-User-ID header is required")
                )
                
                val request = call.receive<CreateMedicationRequest>()
                val medication = medicationService.createMedication(userId, request)
                
                call.respond(HttpStatusCode.Created, medication)
            } catch (e: Exception) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "Invalid request data: ${e.message}")
                )
            }
        }
        
        get {
            try {
                val userId = call.request.header("X-User-ID") ?: return@get call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "X-User-ID header is required")
                )
                
                val medications = medicationService.getMedicationsByUser(userId)
                call.respond(HttpStatusCode.OK, medications)
            } catch (e: Exception) {
                call.respond(
                    HttpStatusCode.InternalServerError,
                    mapOf("error" to "Failed to retrieve medications: ${e.message}")
                )
            }
        }
        
        get("/{id}") {
            try {
                val userId = call.request.header("X-User-ID") ?: return@get call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "X-User-ID header is required")
                )
                
                val id = call.parameters["id"] ?: return@get call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "Medication ID is required")
                )
                
                val medication = medicationService.getMedication(id, userId)
                if (medication != null) {
                    call.respond(HttpStatusCode.OK, medication)
                } else {
                    call.respond(HttpStatusCode.NotFound, mapOf("error" to "Medication not found"))
                }
            } catch (e: Exception) {
                call.respond(
                    HttpStatusCode.InternalServerError,
                    mapOf("error" to "Failed to retrieve medication: ${e.message}")
                )
            }
        }
        
        put("/{id}") {
            try {
                val userId = call.request.header("X-User-ID") ?: return@put call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "X-User-ID header is required")
                )
                
                val id = call.parameters["id"] ?: return@put call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "Medication ID is required")
                )
                
                val request = call.receive<UpdateMedicationRequest>()
                val medication = medicationService.updateMedication(id, userId, request)
                
                if (medication != null) {
                    call.respond(HttpStatusCode.OK, medication)
                } else {
                    call.respond(HttpStatusCode.NotFound, mapOf("error" to "Medication not found"))
                }
            } catch (e: Exception) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "Invalid request data: ${e.message}")
                )
            }
        }
        
        delete("/{id}") {
            try {
                val userId = call.request.header("X-User-ID") ?: return@delete call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "X-User-ID header is required")
                )
                
                val id = call.parameters["id"] ?: return@delete call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "Medication ID is required")
                )
                
                val deleted = medicationService.deleteMedication(id, userId)
                if (deleted) {
                    call.respond(HttpStatusCode.NoContent)
                } else {
                    call.respond(HttpStatusCode.NotFound, mapOf("error" to "Medication not found"))
                }
            } catch (e: Exception) {
                call.respond(
                    HttpStatusCode.InternalServerError,
                    mapOf("error" to "Failed to delete medication: ${e.message}")
                )
            }
        }
        
        // MARK: - Dose Recording Operations
        
        post("/dose") {
            try {
                val userId = call.request.header("X-User-ID") ?: return@post call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "X-User-ID header is required")
                )
                
                val request = call.receive<RecordDoseRequest>()
                val success = medicationService.recordDose(userId, request)
                
                if (success) {
                    call.respond(HttpStatusCode.OK, mapOf("message" to "Dose recorded successfully"))
                } else {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Failed to record dose"))
                }
            } catch (e: Exception) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "Invalid request data: ${e.message}")
                )
            }
        }
        
        post("/side-effect") {
            try {
                val userId = call.request.header("X-User-ID") ?: return@post call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "X-User-ID header is required")
                )
                
                val request = call.receive<Map<String, Any>>()
                val date = request["date"] as? String ?: return@post call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "Date is required")
                )
                val sideEffect = request["sideEffect"] as? String ?: return@post call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "Side effect is required")
                )
                val hasEffect = request["hasEffect"] as? Boolean ?: return@post call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "Has effect flag is required")
                )
                
                val success = medicationService.recordSideEffect(userId, date, sideEffect, hasEffect)
                
                if (success) {
                    call.respond(HttpStatusCode.OK, mapOf("message" to "Side effect recorded successfully"))
                } else {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Failed to record side effect"))
                }
            } catch (e: Exception) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "Invalid request data: ${e.message}")
                )
            }
        }
        
        // MARK: - Calendar and Analytics Operations
        
        get("/calendar/{year}/{month}") {
            try {
                val userId = call.request.header("X-User-ID") ?: return@get call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "X-User-ID header is required")
                )
                
                val year = call.parameters["year"]?.toIntOrNull() ?: return@get call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "Valid year is required")
                )
                val month = call.parameters["month"]?.toIntOrNull() ?: return@get call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "Valid month is required")
                )
                
                if (month !in 1..12) {
                    return@get call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to "Month must be between 1 and 12")
                    )
                }
                
                val calendar = medicationService.getCalendar(userId, year, month)
                call.respond(HttpStatusCode.OK, calendar)
            } catch (e: Exception) {
                call.respond(
                    HttpStatusCode.InternalServerError,
                    mapOf("error" to "Failed to retrieve calendar: ${e.message}")
                )
            }
        }
        
        get("/analytics/adherence/{year}/{month}") {
            try {
                val userId = call.request.header("X-User-ID") ?: return@get call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "X-User-ID header is required")
                )
                
                val year = call.parameters["year"]?.toIntOrNull() ?: return@get call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "Valid year is required")
                )
                val month = call.parameters["month"]?.toIntOrNull() ?: return@get call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "Valid month is required")
                )
                
                if (month !in 1..12) {
                    return@get call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to "Month must be between 1 and 12")
                    )
                }
                
                val adherenceRate = medicationService.getAdherenceRate(userId, year, month)
                call.respond(HttpStatusCode.OK, mapOf("adherenceRate" to adherenceRate))
            } catch (e: Exception) {
                call.respond(
                    HttpStatusCode.InternalServerError,
                    mapOf("error" to "Failed to retrieve adherence rate: ${e.message}")
                )
            }
        }
        
        get("/analytics/stats/{year}/{month}") {
            try {
                val userId = call.request.header("X-User-ID") ?: return@get call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "X-User-ID header is required")
                )
                
                val year = call.parameters["year"]?.toIntOrNull() ?: return@get call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "Valid year is required")
                )
                val month = call.parameters["month"]?.toIntOrNull() ?: return@get call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "Valid month is required")
                )
                
                if (month !in 1..12) {
                    return@get call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to "Month must be between 1 and 12")
                    )
                }
                
                val stats = medicationService.getMonthlyStats(userId, year, month)
                call.respond(HttpStatusCode.OK, stats)
            } catch (e: Exception) {
                call.respond(
                    HttpStatusCode.InternalServerError,
                    mapOf("error" to "Failed to retrieve monthly stats: ${e.message}")
                )
            }
        }
        
        get("/analytics/streak/{year}/{month}") {
            try {
                val userId = call.request.header("X-User-ID") ?: return@get call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "X-User-ID header is required")
                )
                
                val year = call.parameters["year"]?.toIntOrNull() ?: return@get call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "Valid year is required")
                )
                val month = call.parameters["month"]?.toIntOrNull() ?: return@get call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "Valid month is required")
                )
                
                if (month !in 1..12) {
                    return@get call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to "Month must be between 1 and 12")
                    )
                }
                
                val streakAnalysis = medicationService.getStreakAnalysis(userId, year, month)
                call.respond(HttpStatusCode.OK, streakAnalysis)
            } catch (e: Exception) {
                call.respond(
                    HttpStatusCode.InternalServerError,
                    mapOf("error" to "Failed to retrieve streak analysis: ${e.message}")
                )
            }
        }
        
        get("/analytics/side-effects/{year}/{month}") {
            try {
                val userId = call.request.header("X-User-ID") ?: return@get call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "X-User-ID header is required")
                )
                
                val year = call.parameters["year"]?.toIntOrNull() ?: return@get call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "Valid year is required")
                )
                val month = call.parameters["month"]?.toIntOrNull() ?: return@get call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "Valid month is required")
                )
                
                if (month !in 1..12) {
                    return@get call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to "Month must be between 1 and 12")
                    )
                }
                
                val sideEffectAnalysis = medicationService.getSideEffectAnalysis(userId, year, month)
                call.respond(HttpStatusCode.OK, sideEffectAnalysis)
            } catch (e: Exception) {
                call.respond(
                    HttpStatusCode.InternalServerError,
                    mapOf("error" to "Failed to retrieve side effect analysis: ${e.message}")
                )
            }
        }
        
        get("/analytics/perfect-days/{year}/{month}") {
            try {
                val userId = call.request.header("X-User-ID") ?: return@get call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "X-User-ID header is required")
                )
                
                val year = call.parameters["year"]?.toIntOrNull() ?: return@get call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "Valid year is required")
                )
                val month = call.parameters["month"]?.toIntOrNull() ?: return@get call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "Valid month is required")
                )
                
                if (month !in 1..12) {
                    return@get call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to "Month must be between 1 and 12")
                    )
                }
                
                val perfectDays = medicationService.getPerfectAdherenceDays(userId, year, month)
                call.respond(HttpStatusCode.OK, mapOf("perfectDays" to perfectDays))
            } catch (e: Exception) {
                call.respond(
                    HttpStatusCode.InternalServerError,
                    mapOf("error" to "Failed to retrieve perfect adherence days: ${e.message}")
                )
            }
        }
        
        get("/analytics/side-effect-days/{year}/{month}") {
            try {
                val userId = call.request.header("X-User-ID") ?: return@get call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "X-User-ID header is required")
                )
                
                val year = call.parameters["year"]?.toIntOrNull() ?: return@get call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "Valid year is required")
                )
                val month = call.parameters["month"]?.toIntOrNull() ?: return@get call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "Valid month is required")
                )
                
                if (month !in 1..12) {
                    return@get call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to "Month must be between 1 and 12")
                    )
                }
                
                val daysWithSideEffects = medicationService.getDaysWithSideEffects(userId, year, month)
                call.respond(HttpStatusCode.OK, mapOf("daysWithSideEffects" to daysWithSideEffects))
            } catch (e: Exception) {
                call.respond(
                    HttpStatusCode.InternalServerError,
                    mapOf("error" to "Failed to retrieve days with side effects: ${e.message}")
                )
            }
        }
    }
} 