package org.utl.idgs901.eyes_ai.presentation.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import org.utl.idgs901.eyes_ai.domain.model.AssistantStatus

@Composable
fun RobotMouth(
    status: AssistantStatus,
    audioLevel: Float,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "mouth")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(520, easing = LinearEasing)),
        label = "mouthPhase",
    )

    Canvas(modifier = modifier) {
        val strokeWidth = (size.minDimension * 0.08f).coerceAtLeast(2f)
        val center = Offset(size.width / 2f, size.height / 2f)

        when (status) {
            AssistantStatus.Idle -> {
                val smile = Path().apply {
                    moveTo(size.width * 0.32f, size.height * 0.38f)
                    quadraticTo(
                        size.width * 0.5f,
                        size.height * 0.72f,
                        size.width * 0.68f,
                        size.height * 0.38f,
                    )
                }
                drawPath(
                    path = smile,
                    color = color.copy(alpha = 0.16f),
                    style = Stroke(strokeWidth * 2.8f, cap = StrokeCap.Round),
                )
                drawPath(
                    path = smile,
                    color = color,
                    style = Stroke(strokeWidth, cap = StrokeCap.Round),
                )
            }
            AssistantStatus.Listening -> {
                drawCircle(
                    color = color.copy(alpha = 0.18f),
                    radius = strokeWidth * 2.4f,
                    center = center,
                )
                drawCircle(color = color, radius = strokeWidth * 0.9f, center = center)
            }
            AssistantStatus.Thinking -> {
                repeat(3) { index ->
                    val pulse = 0.55f + 0.45f *
                        abs(sin(phase * 2f * PI.toFloat() + index * 0.8f))
                    drawCircle(
                        color = color.copy(alpha = pulse),
                        radius = strokeWidth * 0.62f,
                        center = Offset(
                            size.width * (0.4f + index * 0.1f),
                            center.y,
                        ),
                    )
                }
            }
            AssistantStatus.Speaking -> {
                val movement = abs(sin(phase * 2f * PI.toFloat()))
                val opening = size.height *
                    (0.16f + audioLevel.coerceIn(0f, 1f) * 0.38f + movement * 0.12f)
                val width = size.width * 0.28f
                drawRoundRect(
                    color = color.copy(alpha = 0.18f),
                    topLeft = Offset(center.x - width / 2f - 5f, center.y - opening / 2f - 5f),
                    size = Size(width + 10f, opening + 10f),
                    cornerRadius = CornerRadius(opening),
                )
                drawRoundRect(
                    color = color,
                    topLeft = Offset(center.x - width / 2f, center.y - opening / 2f),
                    size = Size(width, opening),
                    cornerRadius = CornerRadius(opening),
                )
            }
            AssistantStatus.Error -> {
                val worried = Path().apply {
                    moveTo(size.width * 0.32f, size.height * 0.64f)
                    quadraticTo(
                        size.width * 0.5f,
                        size.height * 0.3f,
                        size.width * 0.68f,
                        size.height * 0.64f,
                    )
                }
                drawPath(
                    path = worried,
                    color = color,
                    style = Stroke(strokeWidth, cap = StrokeCap.Round),
                )
            }
        }
    }
}
