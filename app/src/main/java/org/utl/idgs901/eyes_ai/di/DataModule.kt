package org.utl.idgs901.eyes_ai.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import org.utl.idgs901.eyes_ai.data.model.AssistantResponseDto
import org.utl.idgs901.eyes_ai.data.service.AssistantApiService

@Module
@InstallIn(SingletonComponent::class)
object DataModule {
    @Provides
    @Singleton
    fun provideAssistantApiService(): AssistantApiService = object : AssistantApiService {
        override suspend fun sendMessage(
            request: org.utl.idgs901.eyes_ai.data.model.AssistantRequestDto,
        ): AssistantResponseDto {
            error("El servicio remoto todavía no está configurado")
        }
    }
}
