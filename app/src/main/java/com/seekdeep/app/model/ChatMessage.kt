package com.seekdeep.app.model

import java.util.UUID

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val role: String,
    val content: String,
    val reasoning: String? = null,
    val isError: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)
