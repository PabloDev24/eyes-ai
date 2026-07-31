package org.utl.idgs901.eyes_ai.presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.delay
import org.utl.idgs901.eyes_ai.domain.model.AssistantStatus
import org.utl.idgs901.eyes_ai.ui.theme.AnimationTokens

@Composable
fun RobotEyes(
    assistantStatus: AssistantStatus,
    modifier: Modifier = Modifier,
    eyeColor: Color,
    glowIntensity: Float,
    animationEnabled: Boolean,
    audioLevel: Float,
    gaze: Offset = Offset.Zero,
) {
    val blinkScale = remember { Animatable(1f) }
    LaunchedEffect(animationEnabled) {
        if (!animationEnabled) return@LaunchedEffect
        var blinkIndex = 0
        while (true) {
            delay(BLINK_INTERVALS[blinkIndex % BLINK_INTERVALS.size])
            blinkScale.animateTo(
                targetValue = 0.08f,
                animationSpec = tween(AnimationTokens.BLINK_CLOSE),
            )
            blinkScale.animateTo(
                targetValue = 1f,
                animationSpec = tween(AnimationTokens.BLINK_OPEN),
            )
            blinkIndex++
        }
    }

    val transition = rememberInfiniteTransition(label = "eyeMotion")
    val motion by transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2_800, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "eyeOffset",
    )
    val statusOffset = when (assistantStatus) {
        AssistantStatus.Idle -> motion * 0.025f
        AssistantStatus.Thinking -> motion * 0.085f
        AssistantStatus.Speaking -> motion * 0.012f
        AssistantStatus.Listening,
        AssistantStatus.Error,
        -> 0f
    }
    val openness = when (assistantStatus) {
        AssistantStatus.Listening -> 1.1f
        AssistantStatus.Error -> 0.68f
        AssistantStatus.Speaking -> 1f + audioLevel * 0.07f
        else -> 1f
    }

    Canvas(modifier = modifier) {
        val eyeWidth = size.width * 0.19f
        val baseEyeHeight = size.height * 0.3f
        val eyeHeight = baseEyeHeight * blinkScale.value * openness
        val centerY = size.height * 0.48f
        val coordinatedX = size.width * statusOffset + gaze.x * size.width * 0.035f
        val coordinatedY = gaze.y * size.height * 0.045f
        val leftX = size.width * 0.23f - eyeWidth / 2f + coordinatedX
        val rightX = size.width * 0.77f - eyeWidth / 2f + coordinatedX
        val top = centerY - eyeHeight / 2f + coordinatedY
        val corner = CornerRadius(baseEyeHeight * 0.48f)
        val effectiveGlow = (
            glowIntensity + if (assistantStatus == AssistantStatus.Speaking) audioLevel * 0.25f else 0f
            ).coerceIn(0f, 1.4f)

        listOf(leftX, rightX).forEach { x ->
            drawRoundRect(
                color = eyeColor.copy(alpha = 0.1f * effectiveGlow),
                topLeft = Offset(x - 10f, top - 10f),
                size = Size(eyeWidth + 20f, eyeHeight + 20f),
                cornerRadius = CornerRadius(corner.x + 10f),
            )
            drawRoundRect(
                color = eyeColor.copy(alpha = 0.22f * effectiveGlow),
                topLeft = Offset(x - 4f, top - 4f),
                size = Size(eyeWidth + 8f, eyeHeight + 8f),
                cornerRadius = CornerRadius(corner.x + 4f),
            )
            drawRoundRect(
                color = eyeColor,
                topLeft = Offset(x, top),
                size = Size(eyeWidth, eyeHeight.coerceAtLeast(2f)),
                cornerRadius = corner,
            )
            drawRoundRect(
                color = Color.White.copy(alpha = 0.34f),
                topLeft = Offset(x + eyeWidth * 0.17f, top + eyeHeight * 0.12f),
                size = Size(eyeWidth * 0.48f, (eyeHeight * 0.14f).coerceAtLeast(1f)),
                cornerRadius = corner,
            )
        }
    }
}

private val BLINK_INTERVALS = longArrayOf(3_200L, 4_600L, 2_900L, 5_200L)
