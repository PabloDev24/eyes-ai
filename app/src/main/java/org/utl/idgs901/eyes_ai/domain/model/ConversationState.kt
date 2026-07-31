package org.utl.idgs901.eyes_ai.domain.model

data class ConversationState(
    val status: AssistantStatus = AssistantStatus.Idle,
    val messages: List<ConversationMessage> = emptyList(),
    val isActive: Boolean = false,
)
