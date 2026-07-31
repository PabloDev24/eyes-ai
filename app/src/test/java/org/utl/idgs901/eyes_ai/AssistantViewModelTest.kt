package org.utl.idgs901.eyes_ai

import kotlinx.coroutines.delay
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.utl.idgs901.eyes_ai.domain.model.AssistantStatus
import org.utl.idgs901.eyes_ai.domain.model.ConversationTiming
import org.utl.idgs901.eyes_ai.domain.repository.AssistantRepository
import org.utl.idgs901.eyes_ai.domain.usecase.ObserveAssistantStatusUseCase
import org.utl.idgs901.eyes_ai.domain.usecase.SendQuestionUseCase
import org.utl.idgs901.eyes_ai.domain.usecase.StartConversationUseCase
import org.utl.idgs901.eyes_ai.domain.usecase.StopConversationUseCase
import org.utl.idgs901.eyes_ai.presentation.assistant.AssistantUiEvent
import org.utl.idgs901.eyes_ai.presentation.assistant.AssistantViewModel

@OptIn(ExperimentalCoroutinesApi::class)
class AssistantViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: FakeAssistantRepository
    private lateinit var viewModel: AssistantViewModel

    @Before
    fun setUp() {
        repository = FakeAssistantRepository()
        viewModel = AssistantViewModel(
            startConversationUseCase = StartConversationUseCase(repository),
            stopConversationUseCase = StopConversationUseCase(repository),
            sendQuestionUseCase = SendQuestionUseCase(repository),
            observeAssistantStatusUseCase = ObserveAssistantStatusUseCase(repository),
        )
    }

    @Test
    fun initialStateIsIdle() = runTest(mainDispatcherRule.dispatcher) {
        runCurrent()

        assertEquals(AssistantStatus.Idle, viewModel.uiState.value.status)
        assertEquals(0f, viewModel.uiState.value.audioLevel)
    }

    @Test
    fun startConversationChangesToListening() = runTest(mainDispatcherRule.dispatcher) {
        viewModel.onEvent(AssistantUiEvent.StartConversation)

        assertEquals(AssistantStatus.Listening, viewModel.uiState.value.status)
    }

    @Test
    fun conversationTransitionsToThinkingThenSpeakingThenIdle() =
        runTest(mainDispatcherRule.dispatcher) {
            viewModel.onEvent(AssistantUiEvent.StartConversation)
            runCurrent()

            advanceTimeBy(ConversationTiming.LISTENING_MILLIS)
            runCurrent()
            assertEquals(AssistantStatus.Thinking, viewModel.uiState.value.status)

            advanceTimeBy(ConversationTiming.THINKING_MILLIS)
            runCurrent()
            assertEquals(AssistantStatus.Speaking, viewModel.uiState.value.status)

            advanceTimeBy(ConversationTiming.SPEAKING_MILLIS)
            runCurrent()
            assertEquals(AssistantStatus.Idle, viewModel.uiState.value.status)
        }

    @Test
    fun stopConversationCancelsSimulation() = runTest(mainDispatcherRule.dispatcher) {
        viewModel.onEvent(AssistantUiEvent.StartConversation)
        runCurrent()
        advanceTimeBy(800)

        viewModel.onEvent(AssistantUiEvent.StopConversation)
        runCurrent()
        advanceUntilIdle()

        assertEquals(AssistantStatus.Idle, viewModel.uiState.value.status)
        assertEquals(1, repository.stopCalls)
    }

    @Test
    fun duplicateStartIsIgnored() = runTest(mainDispatcherRule.dispatcher) {
        viewModel.onEvent(AssistantUiEvent.StartConversation)
        viewModel.onEvent(AssistantUiEvent.StartConversation)
        runCurrent()

        assertEquals(1, repository.startCalls)
    }

    @Test
    fun startFailureChangesToError() = runTest(mainDispatcherRule.dispatcher) {
        repository.failOnStart = true

        viewModel.onEvent(AssistantUiEvent.StartConversation)
        runCurrent()

        assertEquals(AssistantStatus.Error, viewModel.uiState.value.status)
        assertTrue(viewModel.uiState.value.errorMessage != null)
    }

    @Test
    fun retryRecoversAValidState() = runTest(mainDispatcherRule.dispatcher) {
        repository.failOnStart = true
        viewModel.onEvent(AssistantUiEvent.StartConversation)
        runCurrent()
        repository.failOnStart = false

        viewModel.onEvent(AssistantUiEvent.Retry)
        runCurrent()

        assertEquals(AssistantStatus.Listening, viewModel.uiState.value.status)
        assertEquals(null, viewModel.uiState.value.errorMessage)
    }

    @Test
    fun robotInteractionIsDisabledWhileThinking() = runTest(mainDispatcherRule.dispatcher) {
        viewModel.onEvent(AssistantUiEvent.StartConversation)
        runCurrent()
        advanceTimeBy(ConversationTiming.LISTENING_MILLIS)
        runCurrent()

        assertEquals(AssistantStatus.Thinking, viewModel.uiState.value.status)
        assertFalse(viewModel.uiState.value.isInteractionEnabled)
    }

    @Test
    fun audioLevelAlwaysStaysInRange() = runTest(mainDispatcherRule.dispatcher) {
        viewModel.onEvent(AssistantUiEvent.StartConversation)
        runCurrent()

        repeat(18) {
            advanceTimeBy(ConversationTiming.AUDIO_SAMPLE_MILLIS)
            runCurrent()
            assertTrue(viewModel.uiState.value.audioLevel in 0f..1f)
        }
    }

    @Test
    fun audioLevelReturnsToZeroWhenConversationFinishes() =
        runTest(mainDispatcherRule.dispatcher) {
            viewModel.onEvent(AssistantUiEvent.StartConversation)
            runCurrent()

            advanceTimeBy(
                ConversationTiming.LISTENING_MILLIS +
                    ConversationTiming.THINKING_MILLIS +
                    ConversationTiming.SPEAKING_MILLIS,
            )
            runCurrent()

            assertEquals(AssistantStatus.Idle, viewModel.uiState.value.status)
            assertEquals(0f, viewModel.uiState.value.audioLevel)
        }
}

private class FakeAssistantRepository : AssistantRepository {
    private val status = MutableStateFlow(AssistantStatus.Idle)
    var startCalls = 0
    var stopCalls = 0
    var failOnStart = false

    override fun observeStatus(): Flow<AssistantStatus> = status.asStateFlow()

    override suspend fun startConversation() {
        startCalls++
        if (failOnStart) error("Fallo simulado")
        status.value = AssistantStatus.Listening
        delay(ConversationTiming.LISTENING_MILLIS)
        status.value = AssistantStatus.Thinking
        delay(ConversationTiming.THINKING_MILLIS)
        status.value = AssistantStatus.Speaking
        delay(ConversationTiming.SPEAKING_MILLIS)
        status.value = AssistantStatus.Idle
    }

    override suspend fun stopConversation() {
        stopCalls++
        status.value = AssistantStatus.Idle
    }

    override suspend fun sendQuestion(question: String): Result<String> =
        Result.success("Respuesta simulada")
}
