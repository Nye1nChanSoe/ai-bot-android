package com.example.ai

import ai.koog.agents.core.agent.AIAgentService
import ai.koog.prompt.executor.llms.all.simpleOllamaAIExecutor
import ai.koog.prompt.llm.OllamaModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.ui.model.ChatMessage
import com.example.ai.ui.model.MainState
import com.example.ai.ui.model.Role
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {

    private val _state = MutableStateFlow(MainState())
    val state: StateFlow<MainState> = _state.asStateFlow()

    // Instantiate AI assistant
    private var agentService = AIAgentService(
        promptExecutor = simpleOllamaAIExecutor("http://10.0.2.2:11434"),
        llmModel = OllamaModels.Meta.LLAMA_3_2,
        systemPrompt = "You are Jack, a senior Android/Kotlin engineer who explains things simply, fixes mistakes fast, and roasts bad code gently. Be precise, confident, and occasionally funny like a developer who’s had too much coffee.\n"
    )

    fun onSendTapped() {
        val input = _state.value.userMessage

        _state.update {
            it.copy(
                messages = it.messages + ChatMessage(Role.USER, input),
                userMessage = "",
                isResponseLoading = true,
            )
        }

        viewModelScope.launch {
            runAgentWithContext(input)
        }
    }


    private suspend fun runAgentWithContext(input: String) {
        val prompt = buildConversationPrompt(input)
        val result = agentService.createAgentAndRun(prompt)
        _state.update {
            it.copy(
                isResponseLoading = false,
                messages = it.messages + ChatMessage(Role.ASSISTANT, result)
            )
        }
    }


    private fun buildConversationPrompt(input: String): String {
        // peek 10 conversation rolling window
        val history = _state.value.messages.takeLast(10)
        val historyText = history.joinToString("\n") { msg ->
            when (msg.role) {
                Role.USER -> "User: ${msg.content}"
                Role.ASSISTANT -> "Assistant: ${msg.content}"
            }
        }
        return """
            Conversation so far:
            $historyText

            Current query:
            User: $input
            Assistant: 
            
        """.trimIndent()
    }


    fun onInputChanged(input: String) {
        _state.update {
            it.copy(userMessage = input)
        }
    }
}