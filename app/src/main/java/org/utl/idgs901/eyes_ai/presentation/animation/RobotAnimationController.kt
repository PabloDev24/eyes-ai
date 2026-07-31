package org.utl.idgs901.eyes_ai.presentation.animation

import kotlinx.coroutines.flow.StateFlow
import org.utl.idgs901.eyes_ai.domain.model.AssistantStatus

data class RobotAnimationInputs(
    val isListening: Boolean = false,
    val isThinking: Boolean = false,
    val isSpeaking: Boolean = false,
    val hasError: Boolean = false,
    val blink: Boolean = false,
    val audioLevel: Float = 0f,
)

interface RobotAnimationController {
    val inputs: StateFlow<RobotAnimationInputs>

    fun update(status: AssistantStatus, audioLevel: Float)

    fun requestBlink()
}
