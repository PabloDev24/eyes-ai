package org.utl.idgs901.eyes_ai.presentation.animation

import kotlinx.coroutines.flow.StateFlow
import org.utl.idgs901.eyes_ai.domain.model.AssistantStatus

/**
 * Adapter point for a future `robot_face.riv` state machine.
 *
 * The Compose controller remains the active fallback, so no missing raw resource is referenced.
 */
class RiveRobotAnimationController(
    private val fallback: ComposeRobotAnimationController = ComposeRobotAnimationController(),
) : RobotAnimationController {
    override val inputs: StateFlow<RobotAnimationInputs> = fallback.inputs

    override fun update(status: AssistantStatus, audioLevel: Float) {
        fallback.update(status, audioLevel)
    }

    override fun requestBlink() {
        fallback.requestBlink()
    }
}
