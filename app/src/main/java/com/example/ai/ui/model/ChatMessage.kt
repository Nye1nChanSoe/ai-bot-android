package com.example.ai.ui.model

data class ChatMessage(
    val role: Role,
    val content: String
)

enum class Role { USER, ASSISTANT }


