package com.poisonedyouth.fortune

import kotlinx.serialization.Serializable


@Serializable
data class FortuneRequest(
    val sessionId: String,
    val message: String,
    val questionId: String
)

@Serializable
data class Fortune(
    val id: String,
    val text: String,
    val sessionId: String,
    val questionId: String
)