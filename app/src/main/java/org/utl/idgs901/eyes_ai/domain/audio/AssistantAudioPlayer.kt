package org.utl.idgs901.eyes_ai.domain.audio

interface AssistantAudioPlayer {
    suspend fun play(audio: ByteArray)

    fun stop()
}
