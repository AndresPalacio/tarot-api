package com.poisonedyouth.fortune

import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.application.Application

fun Application.configureRouting(fortuneService: FortuneService) {

    routing {
        route("/api/fortunes"){
            get("/{sessionId}/{questionId}") {
                val sessionId = call.parameters["sessionId"] ?: return@get call.respondText(
                    "Session ID is missing",
                    status = HttpStatusCode.BadRequest
                )
                val questionId = call.parameters["questionId"] ?: return@get call.respondText(
                    "Question ID is missing",
                    status = HttpStatusCode.BadRequest
                )

                val fortune = fortuneService.getFortunesBySession(sessionId)

                call.respond(fortune)
            }
        }
        post("/api/fortunes") {
            val fortune = call.receive<Fortune>()

            val response = fortuneService.addFortune(
                FortuneRequest(
                    sessionId = fortune.sessionId,
                    message = fortune.text,
                    questionId = fortune.questionId
                )
            )

            call.respond(response)

        }
    }
}

private fun generateBasicReading(message: String): String {
    return """Los espíritus han respondido:

Basado en las cartas seleccionadas, te sugiero reflexionar sobre los siguientes aspectos:

1. Observa los símbolos y elementos en cada carta
2. Considera cómo se relacionan entre sí
3. Reflexiona sobre cómo estas imágenes resuenan con tu pregunta

Recuerda que el tarot es una herramienta de introspección y autoconocimiento. 
Las cartas te invitan a explorar diferentes perspectivas de tu situación.

Esta es una lectura temporal mientras se configura el sistema completo. 
Te invitamos a interpretar las cartas según tu intuición y conocimiento del tarot."""
}