package org.utl.idgs901.eyes_ai.presentation.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import org.utl.idgs901.eyes_ai.domain.model.AssistantStatus
import org.utl.idgs901.eyes_ai.ui.theme.ElectricCyan
import org.utl.idgs901.eyes_ai.ui.theme.SoftTurquoise
import org.utl.idgs901.eyes_ai.ui.theme.TechCoral
import org.utl.idgs901.eyes_ai.ui.theme.VisorBlack
import org.utl.idgs901.eyes_ai.ui.theme.VisorBlue

@Composable
fun RobotVisor(
    status: AssistantStatus,
    audioLevel: Float,
    gaze: Offset,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "visor")
    val scan by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1_100, easing = LinearEasing)),
        label = "visorScan",
    )
    val accent = if (status == AssistantStatus.Error) TechCoral else ElectricCyan
    val glow = when (status) {
        AssistantStatus.Idle -> 0.72f
        AssistantStatus.Listening -> 1.15f
        AssistantStatus.Thinking -> 0.9f
        AssistantStatus.Speaking -> 0.92f + audioLevel * 0.35f
        AssistantStatus.Error -> 0.62f
    }

    BoxWithConstraints(
        modifier = modifier
            .clip(RoundedCornerShape(28))
            .testTag("robot_face"),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val corner = CornerRadius(size.height * 0.28f)
            drawRoundRect(
                brush = Brush.verticalGradient(
                    listOf(VisorBlue, VisorBlack, Color(0xFF020A10)),
                ),
                cornerRadius = corner,
            )
            drawRoundRect(
                color = accent.copy(alpha = 0.16f * glow),
                cornerRadius = corner,
                style = Stroke(width = 2.5f),
            )
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.09f),
                        Color.Transparent,
                    ),
                    endY = size.height * 0.42f,
                ),
                size = Size(size.width, size.height * 0.46f),
                cornerRadius = corner,
            )
            if (status == AssistantStatus.Error) {
                repeat(3) { index ->
                    val y = ((scan + index * 0.31f) % 1f) * size.height
                    drawLine(
                        color = TechCoral.copy(alpha = 0.18f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 2f + index,
                    )
                }
            }
        }

        RobotEyes(
            assistantStatus = status,
            eyeColor = if (status == AssistantStatus.Error) TechCoral else SoftTurquoise,
            glowIntensity = glow,
            animationEnabled = true,
            audioLevel = audioLevel,
            gaze = gaze,
            modifier = Modifier
                .fillMaxWidth(0.76f)
                .fillMaxHeight(0.44f)
                .align(Alignment.Center)
                .offset(y = -maxHeight * 0.12f),
        )
        RobotMouth(
            status = status,
            audioLevel = audioLevel,
            color = accent,
            modifier = Modifier
                .fillMaxWidth(0.38f)
                .fillMaxHeight(0.2f)
                .align(Alignment.Center)
                .offset(y = maxHeight * 0.25f),
        )
        if (status == AssistantStatus.Thinking) {
            ThinkingIndicator(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
                    .size(maxHeight * 0.14f),
            )
        }
    }
}
