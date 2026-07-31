package org.utl.idgs901.eyes_ai.domain.repository

import kotlinx.coroutines.flow.Flow
import org.utl.idgs901.eyes_ai.domain.model.AssistantStatus

interface AssistantRepository {
    fun observeStatus(): Flow<AssistantStatus>

    suspend fun startConversation()

    suspend fun stopConversation()

    suspend fun sendQuestion(question: String): Result<String>
}
