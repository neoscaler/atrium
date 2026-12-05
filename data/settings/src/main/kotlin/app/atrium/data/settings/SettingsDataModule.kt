package app.atrium.data.settings

import app.atrium.domain.AppSettingsRepository
import app.atrium.domain.SecureConfigRepository
import app.atrium.domain.ShowHistoryRepository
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

    @Binds
    abstract fun showHistoryRepository(impl: ShowHistoryRepositoryImpl): ShowHistoryRepository
}
