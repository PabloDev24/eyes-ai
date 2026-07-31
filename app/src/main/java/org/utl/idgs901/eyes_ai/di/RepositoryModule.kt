package org.utl.idgs901.eyes_ai.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import org.utl.idgs901.eyes_ai.data.repository.AssistantRepositoryImpl
import org.utl.idgs901.eyes_ai.domain.repository.AssistantRepository

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindAssistantRepository(
        implementation: AssistantRepositoryImpl,
    ): AssistantRepository
}
