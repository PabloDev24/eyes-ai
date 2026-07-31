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
import androidx.compose.ui.geometry.Offset
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import org.utl.idgs901.eyes_ai.ui.theme.ElectricCyan

@Composable
fun ThinkingIndicator(
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "thinking")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1_400, easing = LinearEasing)),
        label = "thinkingRotation",
    )

    Canvas(modifier) {
        val radius = size.minDimension * 0.36f
        repeat(8) { index ->
            val angle = rotation * 2f * PI.toFloat() + index * PI.toFloat() / 4f
            val alpha = 0.2f + index / 10f
            drawCircle(
                color = ElectricCyan.copy(alpha = alpha.coerceAtMost(0.9f)),
                radius = size.minDimension * 0.045f,
                center = Offset(
                    x = center.x + cos(angle) * radius,
                    y = center.y + sin(angle) * radius,
                ),
            )
        }
    }
}
