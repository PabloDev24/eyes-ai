package org.utl.idgs901.eyes_ai.presentation.assistant

sealed interface AssistantUiEffect {
    data object ConversationStarted : AssistantUiEffect
    data object ConversationStopped : AssistantUiEffect
    data object RetryRequested : AssistantUiEffect
    data class ShowError(val message: String) : AssistantUiEffect
}
