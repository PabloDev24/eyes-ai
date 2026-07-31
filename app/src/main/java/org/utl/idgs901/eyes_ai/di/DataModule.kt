package org.utl.idgs901.eyes_ai.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import org.utl.idgs901.eyes_ai.data.audio.AndroidAssistantAudioPlayer
import org.utl.idgs901.eyes_ai.data.service.AssistantApiService
import org.utl.idgs901.eyes_ai.data.speech.AndroidAssistantSpeechRecognizer
import org.utl.idgs901.eyes_ai.domain.audio.AssistantAudioPlayer
import org.utl.idgs901.eyes_ai.domain.speech.AssistantSpeechRecognizer

@Module
@InstallIn(SingletonComponent::class)
object DataModule {
    private const val API_BASE_URL = "https://app-spaceia-api-core.azurewebsites.net/"

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    @Provides
    @Singleton
    fun provideAssistantApiService(client: OkHttpClient): AssistantApiService =
        Retrofit.Builder()
            .baseUrl(API_BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AssistantApiService::class.java)
}

@Module
@InstallIn(SingletonComponent::class)
abstract class AudioModule {
    @Binds
    @Singleton
    abstract fun bindAssistantAudioPlayer(
        implementation: AndroidAssistantAudioPlayer,
    ): AssistantAudioPlayer
}

@Module
@InstallIn(SingletonComponent::class)
abstract class SpeechModule {
    @Binds
    @Singleton
    abstract fun bindAssistantSpeechRecognizer(
        implementation: AndroidAssistantSpeechRecognizer,
    ): AssistantSpeechRecognizer
}
