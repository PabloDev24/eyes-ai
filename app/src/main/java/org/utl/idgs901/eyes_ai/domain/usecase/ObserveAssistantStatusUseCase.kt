package org.utl.idgs901.eyes_ai.domain.usecase

import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import org.utl.idgs901.eyes_ai.domain.model.AssistantStatus
import org.utl.idgs901.eyes_ai.domain.repository.AssistantRepository

class ObserveAssistantStatusUseCase @Inject constructor(
    private val repository: AssistantRepository,
) {
    operator fun invoke(): Flow<AssistantStatus> = repository.observeStatus()
}
