package org.utl.idgs901.eyes_ai.presentation.assistant

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun AssistantRoute(
    viewModel: AssistantViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val hapticFeedback = LocalHapticFeedback.current

    LaunchedEffect(viewModel, hapticFeedback) {
        viewModel.effects.collect { effect ->
            val feedbackType = when (effect) {
                AssistantUiEffect.ConversationStarted,
                AssistantUiEffect.ConversationStopped,
                AssistantUiEffect.RetryRequested,
                -> HapticFeedbackType.ContextClick
                is AssistantUiEffect.ShowError -> HapticFeedbackType.LongPress
            }
            hapticFeedback.performHapticFeedback(feedbackType)
        }
    }

    AssistantScreen(
        uiState = uiState,
        onEvent = viewModel::onEvent,
    )
}
