package org.utl.idgs901.eyes_ai.domain.model

data class ConversationMessage(
    val id: String,
    val content: String,
    val isFromAssistant: Boolean,
)
