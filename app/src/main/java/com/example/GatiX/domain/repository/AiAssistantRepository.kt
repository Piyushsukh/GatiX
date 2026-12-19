package com.gatix.domain.repository

import com.gatix.domain.model.ChatMessage

interface AiAssistantRepository {
    suspend fun askAssistant(prompt: String): ChatMessage
    fun getInitialMessages(): List<ChatMessage>
    fun getSuggestedPrompts(): List<String>
}
