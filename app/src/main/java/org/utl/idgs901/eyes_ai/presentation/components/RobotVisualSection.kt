package org.utl.idgs901.eyes_ai.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import org.utl.idgs901.eyes_ai.domain.model.AssistantStatus
import org.utl.idgs901.eyes_ai.ui.theme.ElectricCyan
import org.utl.idgs901.eyes_ai.ui.theme.SignalBlue
import org.utl.idgs901.eyes_ai.ui.theme.SpaceDimensions
import org.utl.idgs901.eyes_ai.ui.theme.TechCoral

@Composable
fun RobotVisualSection(
    status: AssistantStatus,
    audioLevel: Float,
    compact: Boolean,
    interactionEnabled: Boolean,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var gaze by remember { mutableStateOf(Offset.Zero) }
    LaunchedEffect(gaze) {
        if (gaze != Offset.Zero) {
            delay(850)
            gaze = Offset.Zero
        }
    }
    val errorShake by animateFloatAsState(
        targetValue = if (status == AssistantStatus.Error) 1f else 0f,
        label = "errorShake",
    )
    val errorPhase = if (status == AssistantStatus.Error) {
        val transition = rememberInfiniteTransition(label = "errorInterference")
        val phase by transition.animateFloat(
            initialValue = -1f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(95, easing = LinearEasing)),
            label = "errorPhase",
        )
        phase
    } else {
        0f
    }
    val accent = if (status == AssistantStatus.Error) TechCoral else ElectricCyan

    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        val robotHeightFraction = when {
            maxWidth < 700.dp -> 0.88f
            compact -> 0.96f
            else -> 0.94f
        }
        val robotHeight = maxHeight * robotHeightFraction
        val robotVerticalOffset = if (compact) (-14).dp else (-18).dp

        Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.19f),
                        SignalBlue.copy(alpha = 0.07f),
                        Color.Transparent,
                    ),
                    center = center,
                    radius = size.minDimension * 0.54f,
                ),
                radius = size.minDimension * 0.54f,
            )
        }
        HolographicParticles(Modifier.fillMaxSize())
        RobotFace(
            status = status,
            audioLevel = audioLevel,
            gaze = gaze,
            modifier = Modifier
                .height(robotHeight)
                .aspectRatio(1.35f)
                .widthIn(max = SpaceDimensions.RobotMaxWidth)
                .offset(y = robotVerticalOffset)
                .pointerInput(status, interactionEnabled) {
                    detectTapGestures { position ->
                        gaze = Offset(
                            x = ((position.x / size.width) - 0.5f).coerceIn(-1f, 1f),
                            y = ((position.y / size.height) - 0.5f).coerceIn(-1f, 1f),
                        )
                        if (interactionEnabled) onTap()
                    }
                }
                .semantics {
                    role = Role.Button
                    contentDescription = interactionDescription(status)
                    stateDescription = if (interactionEnabled) {
                        "Disponible"
                    } else {
                        "Procesando"
                    }
                    if (interactionEnabled) {
                        onClick(label = interactionDescription(status)) {
                            onTap()
                            true
                        }
                    } else {
                        disabled()
                    }
                }
                .testTag("robot_interaction")
                .graphicsLayer {
                    translationX = errorPhase * errorShake * 2f
                },
        )
    }
}

private fun interactionDescription(status: AssistantStatus): String = when (status) {
    AssistantStatus.Idle -> "Toca el robot para hablar"
    AssistantStatus.Listening -> "Toca el robot para detener la escucha"
    AssistantStatus.Thinking -> "Robot procesando"
    AssistantStatus.Speaking -> "Toca el robot para detener la respuesta"
    AssistantStatus.Error -> "Toca el robot para reintentar"
}
