package app.atrium.core.datastore

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import app.atrium.core.model.ServerConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Speichert Server-URL und API-Key verschlüsselt (MasterKey im Android Keystore).
 * Niemals in Logs oder DataStore schreiben.
 */
@Singleton
class SecureStore @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val prefs = EncryptedSharedPreferences.create(
        context,
        FILE_NAME,
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
    )

    private val _config = MutableStateFlow(read())
    val config: StateFlow<ServerConfig?> = _config.asStateFlow()

    fun read(): ServerConfig? {
        val url = prefs.getString(KEY_URL, null) ?: return null
        val key = prefs.getString(KEY_API_KEY, null) ?: return null
        return runCatching { ServerConfig(url, key) }.getOrNull()
    }

    fun save(config: ServerConfig) {
        prefs.edit()
            .putString(KEY_URL, config.serverUrl)
            .putString(KEY_API_KEY, config.apiKey)
            .apply()
        _config.value = config
    }

    fun clear() {
        prefs.edit().clear().apply()
        _config.value = null
    }

    companion object {
        private const val FILE_NAME = "atrium_secure"
        private const val KEY_URL = "server_url"
        private const val KEY_API_KEY = "api_key"
    }
}
