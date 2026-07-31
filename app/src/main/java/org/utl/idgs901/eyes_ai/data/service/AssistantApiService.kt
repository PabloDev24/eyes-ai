package org.utl.idgs901.eyes_ai.data.service

import okhttp3.ResponseBody
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Streaming
import org.utl.idgs901.eyes_ai.data.model.CartSpeechRequestDto
import org.utl.idgs901.eyes_ai.data.model.CartVoiceRequestDto
import org.utl.idgs901.eyes_ai.data.model.CartVoiceResponseDto

interface AssistantApiService {
    @POST("api/cart/voice")
    suspend fun sendVoice(
        @Body request: CartVoiceRequestDto,
    ): CartVoiceResponseDto

    @Streaming
    @POST("api/cart/speech")
    suspend fun synthesizeSpeech(
        @Body request: CartSpeechRequestDto,
    ): ResponseBody
}
