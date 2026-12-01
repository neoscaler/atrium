package app.atrium.domain

import app.atrium.core.model.AppSettings
import app.atrium.core.model.ServerConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface SecureConfigRepository {
    val serverConfig: StateFlow<ServerConfig?>
    suspend fun save(config: ServerConfig)
    suspend fun clear()
}

interface AppSettingsRepository {
    val settings: Flow<AppSettings>
    suspend fun update(transform: (AppSettings) -> AppSettings)
}
