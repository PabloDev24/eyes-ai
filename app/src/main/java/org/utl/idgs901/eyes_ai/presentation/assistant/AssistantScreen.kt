package org.utl.idgs901.eyes_ai.presentation.assistant

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.utl.idgs901.eyes_ai.domain.model.AssistantStatus
import org.utl.idgs901.eyes_ai.presentation.components.AssistantControlPanel
import org.utl.idgs901.eyes_ai.presentation.components.FuturisticBackground
import org.utl.idgs901.eyes_ai.presentation.components.RobotVisualSection
import org.utl.idgs901.eyes_ai.ui.theme.EyesaiTheme
import org.utl.idgs901.eyes_ai.ui.theme.SpaceDimensions

@Composable
fun AssistantScreen(
    uiState: AssistantUiState,
    onEvent: (AssistantUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .testTag("assistant_screen")
            .semantics {
                stateDescription = uiState.statusMessage
                liveRegion = LiveRegionMode.Polite
            },
    ) {
        val compact = maxHeight < 480.dp || maxWidth < 720.dp
        val expanded = maxWidth >= 1_100.dp && maxHeight >= 600.dp
        val screenPadding = when {
            compact -> SpaceDimensions.ScreenPaddingCompact
            expanded -> SpaceDimensions.ScreenPaddingExpanded
            else -> SpaceDimensions.ScreenPadding
        }
        val panelWeight = when {
            compact -> 0.43f
            expanded -> 0.32f
            else -> 0.36f
        }

        FuturisticBackground()
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(screenPadding),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = SpaceDimensions.ContentMaxWidth),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AssistantControlPanel(
                    uiState = uiState,
                    onEvent = onEvent,
                    compact = compact,
                    modifier = Modifier.weight(panelWeight),
                )
                RobotVisualSection(
                    status = uiState.status,
                    audioLevel = uiState.audioLevel,
                    compact = compact,
                    modifier = Modifier.weight(1f - panelWeight),
                )
            }
        }
    }
}

@Preview(name = "Compact Landscape", widthDp = 640, heightDp = 320, showBackground = true)
@Preview(name = "Phone Landscape", widthDp = 800, heightDp = 360, showBackground = true)
@Composable
private fun IdleLandscapePreview() {
    EyesaiTheme {
        AssistantScreen(
            uiState = AssistantUiState(),
            onEvent = {},
        )
    }
}

@Preview(name = "Large Phone Listening", widthDp = 960, heightDp = 432, showBackground = true)
@Composable
private fun ListeningLandscapePreview() {
    EyesaiTheme {
        AssistantScreen(
            uiState = AssistantUiState(
                status = AssistantStatus.Listening,
                isConversationActive = true,
                statusMessage = "Te escucho...",
                audioLevel = 0.72f,
                connectionLabel = "Escuchando",
            ),
            onEvent = {},
        )
    }
}

@Preview(name = "Tablet Thinking", widthDp = 1280, heightDp = 800, showBackground = true)
@Composable
private fun ThinkingLandscapePreview() {
    EyesaiTheme {
        AssistantScreen(
            uiState = AssistantUiState(
                status = AssistantStatus.Thinking,
                isConversationActive = true,
                statusMessage = "Pensando...",
                isButtonEnabled = false,
                connectionLabel = "Procesando",
            ),
            onEvent = {},
        )
    }
}

@Preview(name = "Speaking", widthDp = 800, heightDp = 360, showBackground = true)
@Composable
private fun SpeakingLandscapePreview() {
    EyesaiTheme {
        AssistantScreen(
            uiState = AssistantUiState(
                status = AssistantStatus.Speaking,
                isConversationActive = true,
                statusMessage = "Respondiendo...",
                audioLevel = 0.84f,
                connectionLabel = "En línea",
            ),
            onEvent = {},
        )
    }
}

@Preview(name = "Error", widthDp = 800, heightDp = 360, showBackground = true)
@Preview(
    name = "Large Font Error",
    widthDp = 960,
    heightDp = 432,
    fontScale = 1.5f,
    showBackground = true,
)
@Composable
private fun ErrorLandscapePreview() {
    EyesaiTheme {
        AssistantScreen(
            uiState = AssistantUiState(
                status = AssistantStatus.Error,
                statusMessage = "No pude conectarme. Inténtalo nuevamente",
                errorMessage = "No pude conectarme. Inténtalo nuevamente",
                connectionLabel = "Conexión interrumpida",
            ),
            onEvent = {},
        )
    }
}
