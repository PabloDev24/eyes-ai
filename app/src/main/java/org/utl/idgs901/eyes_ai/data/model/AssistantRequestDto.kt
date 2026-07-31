package org.utl.idgs901.eyes_ai.data.model

data class AssistantRequestDto(
    val message: String,
    val conversationId: String? = null,
)
