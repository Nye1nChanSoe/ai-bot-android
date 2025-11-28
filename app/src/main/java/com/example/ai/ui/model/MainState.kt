package com.example.ai.ui.model

data class MainState(
    val messages: List<ChatMessage> = listOf(
        ChatMessage(
            role = Role.ASSISTANT,
            content = "I am a helpful assistant and my name is Jack. You can ask me anything!"
        )
    ),
    val userMessage: String = "",
    val isResponseLoading: Boolean = false,
)