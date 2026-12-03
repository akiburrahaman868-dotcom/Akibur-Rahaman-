package com.example.model

enum class MessageSender {
    USER,
    MYRA
}

data class GroundingSource(
    val title: String,
    val uri: String
)

data class ChatMessage(
    val id: String,
    val sender: MessageSender,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isSpeaking: Boolean = false,
    val modelUsed: String = "Gemini 2.5 Flash",
    val citations: List<GroundingSource> = emptyList()
)
