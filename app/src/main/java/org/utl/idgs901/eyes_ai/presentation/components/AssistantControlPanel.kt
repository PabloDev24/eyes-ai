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
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import org.utl.idgs901.eyes_ai.domain.model.AssistantStatus
import org.utl.idgs901.eyes_ai.presentation.assistant.AssistantUiState
import org.utl.idgs901.eyes_ai.ui.theme.ElectricCyan
import org.utl.idgs901.eyes_ai.ui.theme.MutedText

@Composable
fun AssistantControlPanel(
    uiState: AssistantUiState,
    compact: Boolean,
    modifier: Modifier = Modifier,
) {
    val headerGap = if (compact) 18.dp else 24.dp
    val waveformGap = if (compact) 26.dp else 34.dp
    val hintGap = if (compact) 18.dp else 24.dp
    val showWaveform = uiState.status == AssistantStatus.Listening ||
        uiState.status == AssistantStatus.Speaking

    Column(
        modifier = modifier
            .fillMaxHeight()
            .padding(end = if (compact) 8.dp else 18.dp),
        verticalArrangement = Arrangement.Top,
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
                MaterialTheme.typography.titleMedium
            } else {
                MaterialTheme.typography.titleLarge
            },
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
        if (!compact) {
            Text(
                text = "Asistente inteligente",
                color = MutedText,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
            )
        }

        Spacer(Modifier.height(headerGap))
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
                    MaterialTheme.typography.bodyLarge
                } else {
                    MaterialTheme.typography.titleLarge
                },
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Spacer(Modifier.height(waveformGap))

        AnimatedVisibility(
            visible = showWaveform,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            AudioWaveform(
                audioLevel = uiState.audioLevel,
                modifier = Modifier.width(124.dp),
            )
        }

        if (showWaveform) {
            Spacer(Modifier.height(hintGap))
        }

        Text(
            text = interactionHint(uiState.status),
            color = if (uiState.status == AssistantStatus.Error) {
                MaterialTheme.colorScheme.error
            } else {
                ElectricCyan
            },
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            maxLines = 2,
        )
    }
}

private fun interactionHint(status: AssistantStatus): String = when (status) {
    AssistantStatus.Idle -> "Toca el robot para hablar"
    AssistantStatus.Listening -> "Toca el robot para detener"
    AssistantStatus.Thinking -> "Espera un momento"
    AssistantStatus.Speaking -> "Toca el robot para detener"
    AssistantStatus.Error -> "Toca el robot para reintentar"
}
