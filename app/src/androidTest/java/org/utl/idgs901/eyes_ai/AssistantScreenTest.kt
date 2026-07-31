package org.utl.idgs901.eyes_ai

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test
import org.utl.idgs901.eyes_ai.domain.model.AssistantStatus
import org.utl.idgs901.eyes_ai.presentation.assistant.AssistantScreen
import org.utl.idgs901.eyes_ai.presentation.assistant.AssistantUiEvent
import org.utl.idgs901.eyes_ai.presentation.assistant.AssistantUiState
import org.utl.idgs901.eyes_ai.ui.theme.EyesaiTheme

class AssistantScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun idleShowsInitialContentAndAccessibleAction() {
        setContent(AssistantUiState())

        composeRule.onNodeWithText("Listo para ayudarte").assertIsDisplayed()
        composeRule.onNodeWithTag("conversation_button")
            .assertIsDisplayed()
            .assertHasClickAction()
        composeRule.onNodeWithTag("assistant_screen").assertIsDisplayed()
    }

    @Test
    fun tappingStartChangesTheLocalScreenToListening() {
        composeRule.setContent {
            var state by remember { mutableStateOf(AssistantUiState()) }
            EyesaiTheme {
                AssistantScreen(
                    uiState = state,
                    onEvent = { event ->
                        if (event == AssistantUiEvent.StartConversation) {
                            state = state.copy(
                                status = AssistantStatus.Listening,
                                statusMessage = "Te escucho...",
                                connectionLabel = "Escuchando",
                                audioLevel = 0.5f,
                            )
                        }
                    },
                )
            }
        }

        composeRule.onNodeWithTag("conversation_button").performClick()

        composeRule.onNodeWithText("Te escucho...").assertIsDisplayed()
        composeRule.onNodeWithText("Detener").assertIsDisplayed()
    }

    @Test
    fun thinkingDisablesTheButton() {
        setContent(
            AssistantUiState(
                status = AssistantStatus.Thinking,
                statusMessage = "Pensando...",
                isButtonEnabled = false,
                connectionLabel = "Procesando",
            ),
        )

        composeRule.onNodeWithTag("conversation_button").assertIsNotEnabled()
        composeRule.onNodeWithText("Procesando").assertIsDisplayed()
    }

    @Test
    fun speakingShowsStopResponseAndWaveform() {
        setContent(
            AssistantUiState(
                status = AssistantStatus.Speaking,
                statusMessage = "Respondiendo...",
                audioLevel = 0.8f,
                connectionLabel = "En línea",
            ),
        )

        composeRule.onNodeWithTag("conversation_button")
            .assert(hasText("Detener respuesta") or hasText("Detener"))
        composeRule.onNodeWithTag("audio_waveform").assertIsDisplayed()
    }

    @Test
    fun errorShowsRetry() {
        setContent(
            AssistantUiState(
                status = AssistantStatus.Error,
                statusMessage = "No pude conectarme. Inténtalo nuevamente",
                connectionLabel = "Conexión interrumpida",
            ),
        )

        composeRule.onNodeWithText("Reintentar").assertIsDisplayed()
    }

    @Test
    fun primaryActionRemainsAvailableInCompactContent() {
        setContent(AssistantUiState())

        composeRule.onNodeWithTag("conversation_button")
            .assertIsDisplayed()
            .assertHasClickAction()
    }

    private fun setContent(state: AssistantUiState) {
        composeRule.setContent {
            EyesaiTheme {
                AssistantScreen(
                    uiState = state,
                    onEvent = {},
                )
            }
        }
    }
}
