package org.utl.idgs901.eyes_ai.data.datasource

import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import org.utl.idgs901.eyes_ai.domain.model.AssistantStatus
import org.utl.idgs901.eyes_ai.domain.model.ConversationTiming

class AssistantLocalDataSource @Inject constructor() {
    private val status = MutableStateFlow(AssistantStatus.Idle)
    private val conversationMutex = Mutex()

    fun observeStatus(): Flow<AssistantStatus> = status.asStateFlow()

    suspend fun startConversation() {
        if (!conversationMutex.tryLock()) return

        try {
            status.value = AssistantStatus.Listening
            delay(ConversationTiming.LISTENING_MILLIS)
            status.value = AssistantStatus.Thinking
            delay(ConversationTiming.THINKING_MILLIS)
            status.value = AssistantStatus.Speaking
            delay(ConversationTiming.SPEAKING_MILLIS)
            status.value = AssistantStatus.Idle
        } finally {
            conversationMutex.unlock()
        }
    }

    fun stopConversation() {
        status.value = AssistantStatus.Idle
    }

    fun simulatedAnswer(question: String): Result<String> {
        if (question.isBlank()) {
            return Result.failure(IllegalArgumentException("La pregunta no puede estar vacía"))
        }
        return Result.success("Esta es una respuesta local simulada.")
    }
}
