package org.utl.idgs901.eyes_ai.data.speech

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.suspendCancellableCoroutine
import org.utl.idgs901.eyes_ai.domain.speech.AssistantSpeechRecognizer
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

@Singleton
class AndroidAssistantSpeechRecognizer @Inject constructor(
    @ApplicationContext private val context: Context,
) : AssistantSpeechRecognizer {
    private var recognizer: SpeechRecognizer? = null

    override suspend fun listen(): String = suspendCancellableCoroutine { continuation ->
        check(
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.RECORD_AUDIO,
            ) == PackageManager.PERMISSION_GRANTED,
        ) {
            "Permiso de micrófono denegado"
        }
        check(SpeechRecognizer.isRecognitionAvailable(context)) {
            "El reconocimiento de voz no está disponible en este dispositivo"
        }

        val speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context)
        recognizer = speechRecognizer
        speechRecognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) = Unit
            override fun onBeginningOfSpeech() = Unit
            override fun onRmsChanged(rmsdB: Float) = Unit
            override fun onBufferReceived(buffer: ByteArray?) = Unit
            override fun onEndOfSpeech() = Unit
            override fun onPartialResults(partialResults: Bundle?) = Unit
            override fun onEvent(eventType: Int, params: Bundle?) = Unit

            override fun onResults(results: Bundle?) {
                val transcript = results
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    ?.trim()
                    .orEmpty()
                if (transcript.isEmpty()) {
                    resumeFailure(IllegalArgumentException("No se pudo reconocer lo que dijiste"))
                } else {
                    resumeSuccess(transcript)
                }
            }

            override fun onError(error: Int) {
                Log.e(LOG_TAG, "SpeechRecognizer error code=$error (${errorMessage(error)})")
                resumeFailure(RuntimeException(errorMessage(error)))
            }

            private fun resumeSuccess(transcript: String) {
                if (continuation.isActive) continuation.resume(transcript)
                releaseRecognizer()
            }

            private fun resumeFailure(error: Throwable) {
                if (continuation.isActive) continuation.resumeWithException(error)
                releaseRecognizer()
            }
        })

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-MX")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
        }
        speechRecognizer.startListening(intent)

        continuation.invokeOnCancellation { stop() }
    }

    override fun stop() {
        recognizer?.cancel()
        releaseRecognizer()
    }

    private fun releaseRecognizer() {
        recognizer?.destroy()
        recognizer = null
    }

    private fun errorMessage(error: Int): String = when (error) {
        SpeechRecognizer.ERROR_AUDIO -> "No se pudo acceder al micrófono"
        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Permiso de micrófono denegado"
        SpeechRecognizer.ERROR_NETWORK,
        SpeechRecognizer.ERROR_NETWORK_TIMEOUT,
        -> "No se pudo conectar al reconocimiento de voz"
        SpeechRecognizer.ERROR_NO_MATCH -> "No se reconocieron palabras"
        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No detecté voz"
        else -> "No se pudo reconocer la voz"
    }

    private companion object {
        const val LOG_TAG = "SpaceAiSpeech"
    }
}
