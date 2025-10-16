package com.poisonedyouth.fortune

import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

class FortuneService {
    private val fortunes = mutableListOf<Fortune>()

    fun generateBasicReading(message: String): String {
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

    @OptIn(ExperimentalUuidApi::class)
    fun addFortune(request: FortuneRequest): Fortune {
        val text = generateBasicReading(request.message)
        val fortune = Fortune(
            id =  Uuid.random().toHexString(),
            text = text,
            sessionId = request.sessionId,
            questionId = request.questionId
        )
        fortunes.add(fortune)
        return fortune
    }

    fun getFortunesBySession(sessionId: String): List<Fortune> {
        return fortunes.filter { it.sessionId == sessionId }
    }
}