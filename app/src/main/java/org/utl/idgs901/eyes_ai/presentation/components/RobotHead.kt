package org.utl.idgs901.eyes_ai.presentation.components

import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import org.utl.idgs901.eyes_ai.domain.model.AssistantStatus
import org.utl.idgs901.eyes_ai.ui.theme.AnimationTokens
import org.utl.idgs901.eyes_ai.ui.theme.CoolSilver
import org.utl.idgs901.eyes_ai.ui.theme.ElectricCyan
import org.utl.idgs901.eyes_ai.ui.theme.PearlWhite

@Composable
fun RobotHead(
    status: AssistantStatus,
    audioLevel: Float,
    gaze: Offset,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "robotBreathing")
    val ambient by transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(AnimationTokens.AMBIENT, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "robotAmbient",
    )
    val density = LocalDensity.current
    val verticalTravel = with(density) { 4.dp.toPx() }

    BoxWithConstraints(
        modifier = modifier.graphicsLayer {
            translationY = ambient * verticalTravel
            rotationZ = ambient * 0.55f
            scaleX = 1f + ambient * 0.006f
            scaleY = 1f + ambient * 0.006f
        },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val mainLeft = size.width * 0.07f
            val mainTop = size.height * 0.1f
            val mainWidth = size.width * 0.86f
            val mainHeight = size.height * 0.82f
            val mainCorner = CornerRadius(mainHeight * 0.3f)
            val earSize = Size(size.width * 0.09f, size.height * 0.35f)
            val earTop = size.height * 0.34f

            drawRoundRect(
                brush = Brush.horizontalGradient(
                    listOf(CoolSilver, PearlWhite, CoolSilver),
                ),
                topLeft = Offset(size.width * 0.015f, earTop),
                size = earSize,
                cornerRadius = CornerRadius(earSize.width * 0.5f),
            )
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    listOf(CoolSilver, PearlWhite, CoolSilver),
                ),
                topLeft = Offset(size.width * 0.895f, earTop),
                size = earSize,
                cornerRadius = CornerRadius(earSize.width * 0.5f),
            )
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.32f),
                topLeft = Offset(mainLeft, mainTop + size.height * 0.035f),
                size = Size(mainWidth, mainHeight),
                cornerRadius = mainCorner,
            )
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White,
                        PearlWhite,
                        CoolSilver,
                        Color(0xFF9DAAB8),
                    ),
                    start = Offset(mainLeft, mainTop),
                    end = Offset(mainLeft + mainWidth, mainTop + mainHeight),
                ),
                topLeft = Offset(mainLeft, mainTop),
                size = Size(mainWidth, mainHeight),
                cornerRadius = mainCorner,
            )
            drawRoundRect(
                color = Color.White.copy(alpha = 0.58f),
                topLeft = Offset(mainLeft + mainWidth * 0.08f, mainTop + mainHeight * 0.08f),
                size = Size(mainWidth * 0.34f, mainHeight * 0.07f),
                cornerRadius = CornerRadius(mainHeight * 0.05f),
            )
            drawRoundRect(
                color = ElectricCyan.copy(alpha = 0.12f),
                topLeft = Offset(mainLeft, mainTop),
                size = Size(mainWidth, mainHeight),
                cornerRadius = mainCorner,
                style = Stroke(width = 2.2f),
            )

            val antennaWidth = size.width * 0.19f
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(PearlWhite, CoolSilver)),
                topLeft = Offset(
                    size.width / 2f - antennaWidth / 2f,
                    size.height * 0.015f,
                ),
                size = Size(antennaWidth, size.height * 0.14f),
                cornerRadius = CornerRadius(size.height * 0.08f),
            )
        }

        RobotVisor(
            status = status,
            audioLevel = audioLevel,
            gaze = gaze,
            modifier = Modifier
                .fillMaxWidth(0.74f)
                .fillMaxHeight(0.58f)
                .align(Alignment.Center)
                .offset(y = maxHeight * 0.035f),
        )
    }
}
