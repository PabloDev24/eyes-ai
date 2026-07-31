package org.utl.idgs901.eyes_ai.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.utl.idgs901.eyes_ai.domain.model.AssistantStatus
import org.utl.idgs901.eyes_ai.ui.theme.ElectricCyan
import org.utl.idgs901.eyes_ai.ui.theme.MutedText
import org.utl.idgs901.eyes_ai.ui.theme.SignalBlue
import org.utl.idgs901.eyes_ai.ui.theme.SuccessMint
import org.utl.idgs901.eyes_ai.ui.theme.TechCoral

@Composable
fun StatusIndicator(
    status: AssistantStatus,
    label: String,
    modifier: Modifier = Modifier,
) {
    val color = assistantAccent(status)
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(8.dp)
                .background(color, CircleShape),
        )
        Text(
            text = label,
            color = if (status == AssistantStatus.Error) color else MutedText,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
        )
    }
}

fun assistantAccent(status: AssistantStatus): Color = when (status) {
    AssistantStatus.Idle -> SuccessMint
    AssistantStatus.Listening -> ElectricCyan
    AssistantStatus.Thinking -> SignalBlue
    AssistantStatus.Speaking -> ElectricCyan
    AssistantStatus.Error -> TechCoral
}
