package org.utl.idgs901.eyes_ai.presentation.components

import androidx.compose.animation.core.LinearEasing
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
import org.utl.idgs901.eyes_ai.ui.theme.ElectricCyan

@Composable
fun HolographicParticles(
    modifier: Modifier = Modifier,
) {
    val points = remember {
        listOf(
            Offset(0.15f, 0.24f),
            Offset(0.28f, 0.78f),
            Offset(0.52f, 0.12f),
            Offset(0.68f, 0.86f),
            Offset(0.82f, 0.28f),
            Offset(0.92f, 0.66f),
        )
    }
    val transition = rememberInfiniteTransition(label = "robotParticles")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(9_000, easing = LinearEasing)),
        label = "particleDrift",
    )

    Canvas(modifier.fillMaxSize()) {
        points.forEachIndexed { index, point ->
            val y = (point.y - progress * (0.025f + index * 0.003f) + 1f) % 1f
            drawCircle(
                color = ElectricCyan.copy(alpha = 0.16f + (index % 2) * 0.06f),
                radius = 1.5f + index % 3,
                center = Offset(size.width * point.x, size.height * y),
            )
        }
    }
}
