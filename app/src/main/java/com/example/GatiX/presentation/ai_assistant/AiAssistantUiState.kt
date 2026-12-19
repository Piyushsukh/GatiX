package com.gatix.presentation.ai_assistant

import com.gatix.domain.model.ChatMessage

data class AiAssistantUiState(
    val messages: List<ChatMessage> = emptyList(),
    val suggestedPrompts: List<String> = emptyList(),
    val inputText: String = "",
    val isThinking: Boolean = false
)
