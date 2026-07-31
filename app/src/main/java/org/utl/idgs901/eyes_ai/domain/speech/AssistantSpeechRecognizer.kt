package org.utl.idgs901.eyes_ai.domain.speech

interface AssistantSpeechRecognizer {
    suspend fun listen(): String

    fun stop()
}
