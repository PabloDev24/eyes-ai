package org.utl.idgs901.eyes_ai.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import org.utl.idgs901.eyes_ai.domain.model.AssistantStatus
import org.utl.idgs901.eyes_ai.ui.theme.AnimationTokens
import org.utl.idgs901.eyes_ai.ui.theme.ElectricCyan
import org.utl.idgs901.eyes_ai.ui.theme.PanelGraphite
import org.utl.idgs901.eyes_ai.ui.theme.SignalBlue
import org.utl.idgs901.eyes_ai.ui.theme.SpaceDimensions
import org.utl.idgs901.eyes_ai.ui.theme.TechCoral

@Composable
fun ConversationButton(
    status: AssistantStatus,
    enabled: Boolean,
    compact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val label = buttonLabel(status, compact)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.975f else 1f,
        animationSpec = tween(AnimationTokens.QUICK),
        label = "buttonScale",
    )
    val transition = rememberInfiniteTransition(label = "buttonPulse")
    val pulse by transition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(tween(1_100)),
        label = "buttonPulseAlpha",
    )
    val shape = RoundedCornerShape(18.dp)
    val accent = if (status == AssistantStatus.Error) TechCoral else ElectricCyan
    val brush = if (enabled) {
        Brush.horizontalGradient(
            if (status == AssistantStatus.Error) {
                listOf(TechCoral, SignalBlue)
            } else {
                listOf(ElectricCyan, SignalBlue)
            },
        )
    } else {
        Brush.horizontalGradient(listOf(PanelGraphite, PanelGraphite))
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = SpaceDimensions.ButtonMaxWidth)
            .height(
                if (compact) {
                    SpaceDimensions.ButtonHeightCompact
                } else {
                    SpaceDimensions.ButtonHeight
                },
            )
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.66f
            }
            .drawBehind {
                if (status == AssistantStatus.Listening && enabled) {
                    drawRoundRect(
                        color = accent.copy(alpha = pulse * 0.22f),
                        topLeft = androidx.compose.ui.geometry.Offset(-8f, -8f),
                        size = androidx.compose.ui.geometry.Size(
                            size.width + 16f,
                            size.height + 16f,
                        ),
                        cornerRadius = CornerRadius(24.dp.toPx()),
                    )
                }
            }
            .clip(shape)
            .background(brush)
            .semantics {
                contentDescription = label
                stateDescription = if (enabled) "Disponible" else "No disponible"
                if (!enabled) disabled()
            }
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .testTag("conversation_button"),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (status == AssistantStatus.Thinking) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = MaterialTheme.colorScheme.onSurface,
                    strokeWidth = 2.dp,
                )
            } else {
                Icon(
                    imageVector = when (status) {
                        AssistantStatus.Idle -> Icons.Rounded.Mic
                        AssistantStatus.Listening,
                        AssistantStatus.Speaking,
                        -> Icons.Rounded.StopCircle
                        AssistantStatus.Thinking -> Icons.Rounded.HourglassTop
                        AssistantStatus.Error -> Icons.Rounded.Refresh
                    },
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(22.dp),
                )
            }
            Text(
                text = label,
                color = if (enabled) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
            )
        }
    }
}

private fun buttonLabel(status: AssistantStatus, compact: Boolean): String = when (status) {
    AssistantStatus.Idle -> if (compact) "Hablar" else "Iniciar conversación"
    AssistantStatus.Listening -> "Detener"
    AssistantStatus.Thinking -> "Procesando"
    AssistantStatus.Speaking -> "Detener respuesta"
    AssistantStatus.Error -> "Reintentar"
}
