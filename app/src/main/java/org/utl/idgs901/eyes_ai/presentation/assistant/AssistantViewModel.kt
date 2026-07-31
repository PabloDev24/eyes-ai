package org.utl.idgs901.eyes_ai.presentation.assistant

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.utl.idgs901.eyes_ai.domain.model.AssistantStatus
import org.utl.idgs901.eyes_ai.domain.model.ConversationTiming
import org.utl.idgs901.eyes_ai.domain.usecase.ObserveAssistantStatusUseCase
import org.utl.idgs901.eyes_ai.domain.usecase.SendQuestionUseCase
import org.utl.idgs901.eyes_ai.domain.usecase.StartConversationUseCase
import org.utl.idgs901.eyes_ai.domain.usecase.StopConversationUseCase

@HiltViewModel
class AssistantViewModel @Inject constructor(
    private val startConversationUseCase: StartConversationUseCase,
    private val stopConversationUseCase: StopConversationUseCase,
    private val sendQuestionUseCase: SendQuestionUseCase,
    observeAssistantStatusUseCase: ObserveAssistantStatusUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(AssistantUiState())
    val uiState: StateFlow<AssistantUiState> = _uiState.asStateFlow()

    private val _effects = MutableSharedFlow<AssistantUiEffect>(extraBufferCapacity = 4)
    val effects: SharedFlow<AssistantUiEffect> = _effects.asSharedFlow()

    private var conversationJob: Job? = null
    private var audioJob: Job? = null

    init {
        viewModelScope.launch {
            observeAssistantStatusUseCase().collect(::applyStatus)
        }
    }

    fun onEvent(event: AssistantUiEvent) {
        when (event) {
            AssistantUiEvent.StartConversation -> startConversation(
                AssistantUiEffect.ConversationStarted,
            )
            AssistantUiEvent.StopConversation -> stopConversation()
            AssistantUiEvent.Retry -> startConversation(AssistantUiEffect.RetryRequested)
            AssistantUiEvent.SimulateResponse -> simulateResponse()
        }
    }

    private fun startConversation(effect: AssistantUiEffect) {
        if (conversationJob?.isActive == true) return

        applyStatus(AssistantStatus.Listening)
        _effects.tryEmit(effect)
        conversationJob = viewModelScope.launch {
            try {
                startConversationUseCase()
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (throwable: Throwable) {
                showError(throwable)
            }
        }
    }

    private fun stopConversation() {
        conversationJob?.cancel()
        conversationJob = null
        applyStatus(AssistantStatus.Idle)
        _effects.tryEmit(AssistantUiEffect.ConversationStopped)
        viewModelScope.launch {
            runCatching { stopConversationUseCase() }
                .onFailure(::showError)
        }
    }

    private fun simulateResponse() {
        if (conversationJob?.isActive == true) return

        conversationJob = viewModelScope.launch {
            applyStatus(AssistantStatus.Thinking)
            delay(ConversationTiming.THINKING_MILLIS)
            sendQuestionUseCase("Pregunta simulada").getOrThrow()
            applyStatus(AssistantStatus.Speaking)
            delay(ConversationTiming.SPEAKING_MILLIS)
            applyStatus(AssistantStatus.Idle)
        }.also { job ->
            job.invokeOnCompletion { throwable ->
                if (throwable != null && throwable !is CancellationException) {
                    viewModelScope.launch { showError(throwable) }
                }
            }
        }
    }

    private fun applyStatus(status: AssistantStatus) {
        if (_uiState.value.status == status && status != AssistantStatus.Error) return

        val nextState = when (status) {
            AssistantStatus.Idle -> AssistantUiState()
            AssistantStatus.Listening -> AssistantUiState(
                status = status,
                isConversationActive = true,
                statusMessage = "Te escucho...",
                connectionLabel = "Escuchando",
            )
            AssistantStatus.Thinking -> AssistantUiState(
                status = status,
                isConversationActive = true,
                statusMessage = "Pensando...",
                isInteractionEnabled = false,
                connectionLabel = "Procesando",
            )
            AssistantStatus.Speaking -> AssistantUiState(
                status = status,
                isConversationActive = true,
                statusMessage = "Respondiendo...",
                connectionLabel = "En línea",
            )
            AssistantStatus.Error -> AssistantUiState(
                status = status,
                statusMessage = "No pude conectarme. Inténtalo nuevamente",
                connectionLabel = "Conexión interrumpida",
                errorMessage = "No pude conectarme. Inténtalo nuevamente",
            )
        }

        _uiState.value = nextState
        updateAudio(status)
    }

    private fun updateAudio(status: AssistantStatus) {
        audioJob?.cancel()
        audioJob = null

        if (status != AssistantStatus.Listening && status != AssistantStatus.Speaking) {
            _uiState.value = _uiState.value.copy(audioLevel = 0f)
            return
        }

        val levels = if (status == AssistantStatus.Listening) {
            LISTENING_AUDIO_PATTERN
        } else {
            SPEAKING_AUDIO_PATTERN
        }
        audioJob = viewModelScope.launch {
            var index = 0
            while (true) {
                _uiState.value = _uiState.value.copy(audioLevel = levels[index % levels.size])
                index++
                delay(ConversationTiming.AUDIO_SAMPLE_MILLIS)
            }
        }
    }

    private fun showError(throwable: Throwable) {
        conversationJob = null
        applyStatus(AssistantStatus.Error)
        _effects.tryEmit(
            AssistantUiEffect.ShowError(
                throwable.message ?: "No pude conectarme. Inténtalo nuevamente",
            ),
        )
    }

    private companion object {
        val LISTENING_AUDIO_PATTERN = floatArrayOf(0.18f, 0.42f, 0.72f, 0.34f, 0.58f, 0.26f)
        val SPEAKING_AUDIO_PATTERN = floatArrayOf(0.32f, 0.78f, 0.46f, 0.92f, 0.55f, 0.68f)
    }
}
