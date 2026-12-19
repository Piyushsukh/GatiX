package com.gatix.presentation.ai_assistant

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gatix.di.AppModule
import com.gatix.domain.model.ChatMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

class AiAssistantViewModel : ViewModel() {
    private val aiUseCase = AppModule.aiAssistantUseCase

    private val _uiState = MutableStateFlow(
        AiAssistantUiState(
            messages = aiUseCase.initialMessages(),
            suggestedPrompts = aiUseCase.suggestedPrompts()
        )
    )
    val uiState = _uiState.asStateFlow()

    fun onInputChange(text: String) {
        _uiState.update { it.copy(inputText = text) }
    }

    fun send(overrideText: String? = null) {
        val text = (overrideText ?: _uiState.value.inputText).trim()
        if (text.isEmpty() || _uiState.value.isThinking) return
        val userMsg = ChatMessage(
            id = UUID.randomUUID().toString(),
            text = text,
            isFromUser = true,
            timestampMillis = System.currentTimeMillis()
        )
        _uiState.update {
            it.copy(
                messages = it.messages + userMsg,
                inputText = "",
                isThinking = true
            )
        }
        viewModelScope.launch {
            val reply = aiUseCase.ask(text)
            _uiState.update {
                it.copy(
                    messages = it.messages + reply,
                    isThinking = false
                )
            }
        }
    }
}
