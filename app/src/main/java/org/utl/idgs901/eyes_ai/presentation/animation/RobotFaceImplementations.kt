package org.utl.idgs901.eyes_ai.presentation.animation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import org.utl.idgs901.eyes_ai.domain.model.AssistantStatus
import org.utl.idgs901.eyes_ai.presentation.components.RobotFace

@Composable
fun ComposeRobotFace(
    status: AssistantStatus,
    audioLevel: Float,
    modifier: Modifier = Modifier,
    gaze: Offset = Offset.Zero,
) {
    RobotFace(
        status = status,
        audioLevel = audioLevel,
        gaze = gaze,
        modifier = modifier,
    )
}

/**
 * Safe fallback until `res/raw/robot_face.riv` and the Rive runtime are enabled.
 */
@Composable
fun RiveRobotFace(
    status: AssistantStatus,
    audioLevel: Float,
    modifier: Modifier = Modifier,
    gaze: Offset = Offset.Zero,
) {
    ComposeRobotFace(
        status = status,
        audioLevel = audioLevel,
        gaze = gaze,
        modifier = modifier,
    )
}
