package org.utl.idgs901.eyes_ai.data.repository

import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import org.utl.idgs901.eyes_ai.data.datasource.AssistantLocalDataSource
import org.utl.idgs901.eyes_ai.data.datasource.AssistantRemoteDataSource
import org.utl.idgs901.eyes_ai.domain.audio.AssistantAudioPlayer
import org.utl.idgs901.eyes_ai.domain.model.AssistantStatus
import org.utl.idgs901.eyes_ai.domain.repository.AssistantRepository

class AssistantRepositoryImpl @Inject constructor(
    private val localDataSource: AssistantLocalDataSource,
    private val remoteDataSource: AssistantRemoteDataSource,
    private val audioPlayer: AssistantAudioPlayer,
) : AssistantRepository {
    override fun observeStatus(): Flow<AssistantStatus> = localDataSource.observeStatus()

    override suspend fun startConversation() = localDataSource.startConversation()

    override suspend fun stopConversation() = localDataSource.stopConversation()

    override suspend fun sendQuestion(question: String): Result<String> =
        runCatching {
            val voiceResponse = remoteDataSource.sendVoice(question)
            val spokenMessage = voiceResponse.spokenMessage.trim()
            check(spokenMessage.isNotEmpty()) {
                "El servicio de voz no devolvió una respuesta hablable"
            }
            val audio = remoteDataSource.synthesizeSpeech(spokenMessage)
            check(audio.isNotEmpty()) {
                "El servicio de voz devolvió un audio vacío"
            }
            audioPlayer.play(audio)
            spokenMessage
        }
}
