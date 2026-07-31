package org.utl.idgs901.eyes_ai.presentation.assistant

sealed interface AssistantUiEvent {
    data object StartConversation : AssistantUiEvent
    data object StopConversation : AssistantUiEvent
    data object Retry : AssistantUiEvent
    data object SimulateResponse : AssistantUiEvent
}
