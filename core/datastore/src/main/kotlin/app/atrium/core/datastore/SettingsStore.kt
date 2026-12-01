package app.atrium.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import app.atrium.core.model.AppSettings
import app.atrium.core.model.DisplaySource
import app.atrium.core.model.ThemeMode
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "atrium_settings",
)

@Singleton
class SettingsStore @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val dataStore = context.settingsDataStore

    val settings: Flow<AppSettings> = dataStore.data.map { prefs ->
        AppSettings(
            displayIntervalSeconds = prefs[Keys.INTERVAL_SECONDS] ?: 15,
            shuffle = prefs[Keys.SHUFFLE] ?: true,
            sources = (prefs[Keys.SOURCES] ?: setOf("ALL"))
                .mapNotNull { runCatching { DisplaySource.valueOf(it) }.getOrNull() }
                .toSet()
                .ifEmpty { setOf(DisplaySource.ALL) },
            showClock = prefs[Keys.SHOW_CLOCK] ?: true,
            showWeather = prefs[Keys.SHOW_WEATHER] ?: false,
            showExif = prefs[Keys.SHOW_EXIF] ?: false,
            themeMode = prefs[Keys.THEME_MODE]
                ?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                ?: ThemeMode.SYSTEM,
        )
    }

    suspend fun update(transform: (AppSettings) -> AppSettings) {
        dataStore.edit { prefs ->
            val current = AppSettings(
                displayIntervalSeconds = prefs[Keys.INTERVAL_SECONDS] ?: 15,
                shuffle = prefs[Keys.SHUFFLE] ?: true,
                sources = (prefs[Keys.SOURCES] ?: setOf("ALL"))
                    .mapNotNull { runCatching { DisplaySource.valueOf(it) }.getOrNull() }
                    .toSet()
                    .ifEmpty { setOf(DisplaySource.ALL) },
                showClock = prefs[Keys.SHOW_CLOCK] ?: true,
                showWeather = prefs[Keys.SHOW_WEATHER] ?: false,
                showExif = prefs[Keys.SHOW_EXIF] ?: false,
                themeMode = prefs[Keys.THEME_MODE]
                    ?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                    ?: ThemeMode.SYSTEM,
            )
            val next = transform(current)
            prefs[Keys.INTERVAL_SECONDS] = next.displayIntervalSeconds
            prefs[Keys.SHUFFLE] = next.shuffle
            prefs[Keys.SOURCES] = next.sources.map { it.name }.toSet()
            prefs[Keys.SHOW_CLOCK] = next.showClock
            prefs[Keys.SHOW_WEATHER] = next.showWeather
            prefs[Keys.SHOW_EXIF] = next.showExif
            prefs[Keys.THEME_MODE] = next.themeMode.name
        }
    }

    private object Keys {
        val INTERVAL_SECONDS = intPreferencesKey("display_interval_seconds")
        val SHUFFLE = booleanPreferencesKey("shuffle")
        val SOURCES = stringSetPreferencesKey("sources")
        val SHOW_CLOCK = booleanPreferencesKey("show_clock")
        val SHOW_WEATHER = booleanPreferencesKey("show_weather")
        val SHOW_EXIF = booleanPreferencesKey("show_exif")
        val THEME_MODE = stringPreferencesKey("theme_mode")
    }
}
