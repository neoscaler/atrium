package app.atrium.core.datastore

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import app.atrium.core.common.AppLogger
import app.atrium.core.model.ServerConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import java.security.KeyStore
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Stores server URL and API key encrypted (master key in the Android Keystore).
 * Never write them to logs or DataStore.
 */
@Singleton
class SecureStore @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val appContext = context.applicationContext
    private var prefs: SharedPreferences? = openStore()

    private val _config = MutableStateFlow(read())
    val config: StateFlow<ServerConfig?> = _config.asStateFlow()

    fun read(): ServerConfig? {
        val store = prefs ?: return null
        return try {
            val url = store.getString(KEY_URL, null) ?: return null
            val key = store.getString(KEY_API_KEY, null) ?: return null
            runCatching { ServerConfig(url, key) }.getOrNull()
        } catch (e: Exception) {
            // A restored or partially wiped device can leave ciphertext without its
            // Keystore key. Start fresh instead of crashing at startup.
            AppLogger.e("SecureStore", "stored config unreadable, resetting", e)
            resetStore()
            prefs = openStore()
            null
        }
    }

    fun save(config: ServerConfig) {
        val store = prefs ?: openStore()?.also { prefs = it } ?: return
        val written = runCatching {
            store.edit()
                .putString(KEY_URL, config.serverUrl)
                .putString(KEY_API_KEY, config.apiKey)
                .commit()
        }.onFailure { e ->
            AppLogger.e("SecureStore", "could not write server config", e)
        }.getOrDefault(false)
        if (written) _config.value = config
    }

    fun clear() {
        prefs?.let { store ->
            runCatching { store.edit().clear().commit() }
                .onFailure { e -> AppLogger.e("SecureStore", "could not clear server config", e) }
        }
        _config.value = null
    }

    private fun openStore(): SharedPreferences? =
        runCatching { createPrefs() }.getOrElse { first ->
            AppLogger.e("SecureStore", "encrypted store unreadable, resetting", first)
            resetStore()
            runCatching { createPrefs() }.getOrElse { second ->
                AppLogger.e("SecureStore", "encrypted store unavailable", second)
                null
            }
        }

    private fun createPrefs(): SharedPreferences {
        val masterKey = MasterKey.Builder(appContext)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        return EncryptedSharedPreferences.create(
            appContext,
            FILE_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
        )
    }

    private fun resetStore() {
        runCatching { appContext.deleteSharedPreferences(FILE_NAME) }
            .onFailure { e -> AppLogger.e("SecureStore", "could not delete encrypted prefs", e) }
        runCatching {
            val keyStore = KeyStore.getInstance(KEYSTORE).apply { load(null) }
            if (keyStore.containsAlias(MasterKey.DEFAULT_MASTER_KEY_ALIAS)) {
                keyStore.deleteEntry(MasterKey.DEFAULT_MASTER_KEY_ALIAS)
            }
        }.onFailure { e -> AppLogger.e("SecureStore", "could not delete master key", e) }
    }

    companion object {
        private const val KEYSTORE = "AndroidKeyStore"
        private const val FILE_NAME = "atrium_secure"
        private const val KEY_URL = "server_url"
        private const val KEY_API_KEY = "api_key"
    }
}
