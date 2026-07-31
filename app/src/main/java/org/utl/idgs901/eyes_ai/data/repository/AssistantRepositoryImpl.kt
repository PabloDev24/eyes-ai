package org.utl.idgs901.eyes_ai.data.repository

import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import org.utl.idgs901.eyes_ai.data.datasource.AssistantLocalDataSource
import org.utl.idgs901.eyes_ai.domain.model.AssistantStatus
import org.utl.idgs901.eyes_ai.domain.repository.AssistantRepository

class AssistantRepositoryImpl @Inject constructor(
    private val localDataSource: AssistantLocalDataSource,
) : AssistantRepository {
    override fun observeStatus(): Flow<AssistantStatus> = localDataSource.observeStatus()

    override suspend fun startConversation() = localDataSource.startConversation()

    override suspend fun stopConversation() = localDataSource.stopConversation()

    override suspend fun sendQuestion(question: String): Result<String> =
        localDataSource.simulatedAnswer(question)
}
