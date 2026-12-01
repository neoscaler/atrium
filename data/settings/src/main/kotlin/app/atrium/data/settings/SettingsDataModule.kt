package app.atrium.data.settings

import app.atrium.domain.AppSettingsRepository
import app.atrium.domain.SecureConfigRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class SettingsDataModule {
    @Binds
    abstract fun secureConfigRepository(impl: SecureConfigRepositoryImpl): SecureConfigRepository

    @Binds
    abstract fun appSettingsRepository(impl: AppSettingsRepositoryImpl): AppSettingsRepository
}
