package org.utl.idgs901.eyes_ai.presentation.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import org.utl.idgs901.eyes_ai.ui.theme.ElectricCyan

@Composable
fun AudioWaveform(
    audioLevel: Float,
    modifier: Modifier = Modifier,
    barCount: Int = 7,
) {
    val transition = rememberInfiniteTransition(label = "waveform")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing)),
        label = "waveformPhase",
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(22.dp)
            .testTag("audio_waveform"),
    ) {
        val barWidth = size.width / (barCount * 2f - 1f)
        val gap = barWidth
        repeat(barCount) { index ->
            val oscillation = abs(sin(phase * 2f * PI.toFloat() + index * 0.78f))
            val normalizedHeight = (
                0.16f + audioLevel.coerceIn(0f, 1f) * 0.54f + oscillation * 0.3f
                ).coerceIn(0.16f, 1f)
            val height = size.height * normalizedHeight
            val x = index * (barWidth + gap)
            val y = (size.height - height) / 2f
            drawRoundRect(
                color = ElectricCyan.copy(alpha = 0.12f),
                topLeft = Offset(x - 2f, y - 2f),
                size = Size(barWidth + 4f, height + 4f),
                cornerRadius = CornerRadius(barWidth),
            )
            drawRoundRect(
                color = ElectricCyan.copy(alpha = 0.88f),
                topLeft = Offset(x, y),
                size = Size(barWidth, height),
                cornerRadius = CornerRadius(barWidth),
            )
        }
    }
}
