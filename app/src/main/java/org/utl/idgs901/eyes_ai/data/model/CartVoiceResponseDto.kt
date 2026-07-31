package org.utl.idgs901.eyes_ai.data.model

import com.google.gson.JsonElement

data class CartVoiceResponseDto(
    val kind: String? = null,
    val spokenMessage: String,
    val isMock: Boolean = false,
    val destinationCode: String? = null,
    val destinationDisplayName: String? = null,
    val estimatedSeconds: Int? = null,
    val sources: List<JsonElement> = emptyList(),
)
