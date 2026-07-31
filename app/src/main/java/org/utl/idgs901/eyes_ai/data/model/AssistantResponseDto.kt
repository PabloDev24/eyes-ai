package org.utl.idgs901.eyes_ai.data.model

data class AssistantResponseDto(
    val message: String,
    val conversationId: String? = null,
)
