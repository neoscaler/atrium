package app.atrium.data.settings

import app.atrium.core.datastore.SecureStore
import app.atrium.core.datastore.SettingsStore
import app.atrium.core.model.AppSettings
import app.atrium.core.model.ServerConfig
import app.atrium.domain.AppSettingsRepository
import app.atrium.domain.SecureConfigRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SecureConfigRepositoryImpl @Inject constructor(
    private val store: SecureStore,
) : SecureConfigRepository {
    override val serverConfig: StateFlow<ServerConfig?> = store.config
    override suspend fun save(config: ServerConfig) = store.save(config)
    override suspend fun clear() = store.clear()
}

@Singleton
class AppSettingsRepositoryImpl @Inject constructor(
    private val store: SettingsStore,
) : AppSettingsRepository {
    override val settings: Flow<AppSettings> = store.settings
    override suspend fun update(transform: (AppSettings) -> AppSettings) = store.update(transform)
}
