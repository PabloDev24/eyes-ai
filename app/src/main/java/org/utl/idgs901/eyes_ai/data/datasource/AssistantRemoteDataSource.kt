package org.utl.idgs901.eyes_ai.data.datasource

import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.utl.idgs901.eyes_ai.data.model.CartSpeechRequestDto
import org.utl.idgs901.eyes_ai.data.model.CartVoiceRequestDto
import org.utl.idgs901.eyes_ai.data.model.CartVoiceResponseDto
import org.utl.idgs901.eyes_ai.data.service.AssistantApiService

class AssistantRemoteDataSource @Inject constructor(
    private val apiService: AssistantApiService,
) {
    suspend fun sendVoice(transcript: String): CartVoiceResponseDto =
        apiService.sendVoice(CartVoiceRequestDto(transcript = transcript))

    suspend fun synthesizeSpeech(text: String): ByteArray =
        withContext(Dispatchers.IO) {
            apiService.synthesizeSpeech(CartSpeechRequestDto(text = text)).bytes()
        }
}
