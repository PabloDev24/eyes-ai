package org.utl.idgs901.eyes_ai.presentation.animation

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.utl.idgs901.eyes_ai.domain.model.AssistantStatus

class ComposeRobotAnimationController : RobotAnimationController {
    private val mutableInputs = MutableStateFlow(RobotAnimationInputs())
    override val inputs: StateFlow<RobotAnimationInputs> = mutableInputs.asStateFlow()

    override fun update(status: AssistantStatus, audioLevel: Float) {
        mutableInputs.value = RobotAnimationInputs(
            isListening = status == AssistantStatus.Listening,
            isThinking = status == AssistantStatus.Thinking,
            isSpeaking = status == AssistantStatus.Speaking,
            hasError = status == AssistantStatus.Error,
            audioLevel = audioLevel.coerceIn(0f, 1f),
        )
    }

    override fun requestBlink() {
        mutableInputs.value = mutableInputs.value.copy(blink = !mutableInputs.value.blink)
    }
}
