package org.utl.idgs901.eyes_ai.data.audio

import android.content.Context
import android.media.MediaPlayer
import androidx.annotation.MainThread
import androidx.core.net.toUri
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.utl.idgs901.eyes_ai.domain.audio.AssistantAudioPlayer

@Singleton
class AndroidAssistantAudioPlayer @Inject constructor(
    @ApplicationContext private val context: Context,
) : AssistantAudioPlayer {
    private var mediaPlayer: MediaPlayer? = null
    private var audioFile: File? = null

    override suspend fun play(audio: ByteArray) {
        val file = withContext(Dispatchers.IO) {
            File.createTempFile("space-ai-response-", ".mp3", context.cacheDir).also {
                it.writeBytes(audio)
            }
        }

        withContext(Dispatchers.Main.immediate) {
            stopOnMain()
            audioFile = file
            mediaPlayer = MediaPlayer.create(context, file.toUri()).also { player ->
                checkNotNull(player) { "No se pudo preparar el audio de respuesta" }
                player.setOnCompletionListener { completedPlayer ->
                    completedPlayer.release()
                    mediaPlayer = null
                    deleteAudioFile()
                }
                player.setOnErrorListener { failedPlayer, _, _ ->
                    failedPlayer.release()
                    mediaPlayer = null
                    deleteAudioFile()
                    true
                }
                player.start()
            }
        }
    }

    override fun stop() {
        if (android.os.Looper.myLooper() == android.os.Looper.getMainLooper()) {
            stopOnMain()
        } else {
            android.os.Handler(android.os.Looper.getMainLooper()).post(::stopOnMain)
        }
    }

    @MainThread
    private fun stopOnMain() {
        mediaPlayer?.stopSafely()
        mediaPlayer?.release()
        mediaPlayer = null
        deleteAudioFile()
    }

    private fun deleteAudioFile() {
        audioFile?.delete()
        audioFile = null
    }

    private fun MediaPlayer.stopSafely() {
        if (isPlaying) stop()
    }
}
