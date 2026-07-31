package org.utl.idgs901.eyes_ai.presentation.assistant

import androidx.compose.runtime.Immutable
import org.utl.idgs901.eyes_ai.domain.model.AssistantStatus

@Immutable
data class AssistantUiState(
    val status: AssistantStatus = AssistantStatus.Idle,
    val isConversationActive: Boolean = false,
    val statusMessage: String = "Listo para ayudarte",
    val isInteractionEnabled: Boolean = true,
    val errorMessage: String? = null,
    val audioLevel: Float = 0f,
    val connectionLabel: String = "Disponible",
)
