package org.utl.idgs901.eyes_ai.presentation.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import org.utl.idgs901.eyes_ai.ui.theme.AnimationTokens
import org.utl.idgs901.eyes_ai.ui.theme.DeepGraphite
import org.utl.idgs901.eyes_ai.ui.theme.ElectricCyan
import org.utl.idgs901.eyes_ai.ui.theme.SignalBlue
import org.utl.idgs901.eyes_ai.ui.theme.SpaceBlack

private data class BackgroundParticle(
    val x: Float,
    val y: Float,
    val radius: Float,
    val drift: Float,
)

@Composable
fun FuturisticBackground(
    modifier: Modifier = Modifier,
) {
    val particles = remember {
        listOf(
            BackgroundParticle(0.08f, 0.18f, 1.2f, 0.02f),
            BackgroundParticle(0.16f, 0.72f, 1.7f, 0.03f),
            BackgroundParticle(0.31f, 0.42f, 1.0f, 0.018f),
            BackgroundParticle(0.48f, 0.12f, 1.4f, 0.024f),
            BackgroundParticle(0.62f, 0.78f, 1.1f, 0.02f),
            BackgroundParticle(0.73f, 0.28f, 1.8f, 0.028f),
            BackgroundParticle(0.86f, 0.63f, 1.3f, 0.022f),
            BackgroundParticle(0.94f, 0.16f, 0.9f, 0.026f),
        )
    }
    val transition = rememberInfiniteTransition(label = "background")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(AnimationTokens.BACKGROUND, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "backgroundProgress",
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(DeepGraphite, SpaceBlack, Color(0xFF071018)),
            ),
        )

        val haloCenter = Offset(size.width * 0.73f, size.height * 0.5f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    ElectricCyan.copy(alpha = 0.14f),
                    SignalBlue.copy(alpha = 0.05f),
                    Color.Transparent,
                ),
                center = haloCenter,
                radius = size.minDimension * 0.75f,
            ),
            radius = size.minDimension * 0.75f,
            center = haloCenter,
        )

        val gridStep = size.minDimension / 9f
        var x = 0f
        while (x <= size.width) {
            drawLine(
                color = ElectricCyan.copy(alpha = 0.025f),
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = 1f,
            )
            x += gridStep
        }
        var y = 0f
        while (y <= size.height) {
            drawLine(
                color = ElectricCyan.copy(alpha = 0.025f),
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1f,
            )
            y += gridStep
        }

        listOf(0.42f, 0.58f, 0.74f).forEachIndexed { index, radiusFraction ->
            drawCircle(
                color = ElectricCyan.copy(alpha = 0.025f - index * 0.005f),
                radius = size.minDimension * radiusFraction,
                center = haloCenter,
                style = Stroke(width = 1.2f),
            )
        }

        particles.forEach { particle ->
            val animatedY = (particle.y - progress * particle.drift + 1f) % 1f
            drawCircle(
                color = ElectricCyan.copy(alpha = 0.18f),
                radius = particle.radius,
                center = Offset(size.width * particle.x, size.height * animatedY),
            )
        }
    }
}
