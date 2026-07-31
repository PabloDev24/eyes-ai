package org.utl.idgs901.eyes_ai.presentation.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import org.utl.idgs901.eyes_ai.domain.model.AssistantStatus
import org.utl.idgs901.eyes_ai.presentation.assistant.AssistantUiEvent
import org.utl.idgs901.eyes_ai.presentation.assistant.AssistantUiState
import org.utl.idgs901.eyes_ai.ui.theme.ElectricCyan
import org.utl.idgs901.eyes_ai.ui.theme.MutedText
import org.utl.idgs901.eyes_ai.ui.theme.SpaceDimensions

@Composable
fun AssistantControlPanel(
    uiState: AssistantUiState,
    onEvent: (AssistantUiEvent) -> Unit,
    compact: Boolean,
    modifier: Modifier = Modifier,
) {
    val gap = if (compact) SpaceDimensions.PanelGapCompact else SpaceDimensions.PanelGap
    Column(
        modifier = modifier
            .fillMaxHeight()
            .padding(end = if (compact) 8.dp else 18.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        StatusIndicator(
            status = uiState.status,
            label = uiState.connectionLabel,
        )
        Spacer(Modifier.height(if (compact) 6.dp else 12.dp))
        Text(
            text = "SPACE AI",
            color = ElectricCyan,
            style = if (compact) {
                MaterialTheme.typography.titleLarge
            } else {
                MaterialTheme.typography.headlineMedium
            },
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
        if (!compact) {
            Text(
                text = "Asistente inteligente",
                color = MutedText,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
            )
        }

        Spacer(Modifier.height(gap))
        AnimatedContent(
            targetState = uiState.statusMessage,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "statusMessage",
            modifier = Modifier.testTag("assistant_status"),
        ) { message ->
            Text(
                text = message,
                color = if (uiState.status == AssistantStatus.Error) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.onBackground
                },
                style = if (compact) {
                    MaterialTheme.typography.titleMedium
                } else {
                    MaterialTheme.typography.headlineMedium
                },
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Spacer(Modifier.weight(1f))

        AnimatedVisibility(
            visible = uiState.status == AssistantStatus.Listening ||
                uiState.status == AssistantStatus.Speaking,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            AudioWaveform(
                audioLevel = uiState.audioLevel,
                modifier = Modifier.padding(bottom = gap),
            )
        }

        ConversationButton(
            status = uiState.status,
            enabled = uiState.isButtonEnabled,
            compact = compact,
            onClick = {
                onEvent(
                    when (uiState.status) {
                        AssistantStatus.Idle -> AssistantUiEvent.StartConversation
                        AssistantStatus.Listening,
                        AssistantStatus.Speaking,
                        -> AssistantUiEvent.StopConversation
                        AssistantStatus.Thinking -> return@ConversationButton
                        AssistantStatus.Error -> AssistantUiEvent.Retry
                    },
                )
            },
        )

        if (!compact) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Pulsa el botón y realiza tu pregunta",
                color = MutedText,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
            )
        }
    }
}
