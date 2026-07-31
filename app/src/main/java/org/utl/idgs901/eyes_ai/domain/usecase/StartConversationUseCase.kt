package org.utl.idgs901.eyes_ai.domain.usecase

import javax.inject.Inject
import org.utl.idgs901.eyes_ai.domain.repository.AssistantRepository

class StartConversationUseCase @Inject constructor(
    private val repository: AssistantRepository,
) {
    suspend operator fun invoke() = repository.startConversation()
}
