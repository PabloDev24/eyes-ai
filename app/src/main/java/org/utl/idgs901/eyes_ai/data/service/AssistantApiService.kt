package org.utl.idgs901.eyes_ai.data.service

import org.utl.idgs901.eyes_ai.data.model.AssistantRequestDto
import org.utl.idgs901.eyes_ai.data.model.AssistantResponseDto

interface AssistantApiService {
    suspend fun sendMessage(request: AssistantRequestDto): AssistantResponseDto
}
