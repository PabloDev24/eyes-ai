package org.utl.idgs901.eyes_ai.data.datasource

import javax.inject.Inject
import org.utl.idgs901.eyes_ai.data.model.AssistantRequestDto
import org.utl.idgs901.eyes_ai.data.model.AssistantResponseDto
import org.utl.idgs901.eyes_ai.data.service.AssistantApiService

class AssistantRemoteDataSource @Inject constructor(
    private val apiService: AssistantApiService,
) {
    suspend fun sendMessage(message: String): AssistantResponseDto =
        apiService.sendMessage(AssistantRequestDto(message = message))
}
