package org.utl.idgs901.eyes_ai.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import org.utl.idgs901.eyes_ai.domain.model.AssistantStatus

@Composable
fun RobotFace(
    status: AssistantStatus,
    audioLevel: Float,
    gaze: Offset,
    modifier: Modifier = Modifier,
) {
    RobotHead(
        status = status,
        audioLevel = audioLevel,
        gaze = gaze,
        modifier = modifier,
    )
}
