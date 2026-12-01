package app.atrium.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.MutablePreferences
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

    val settings: Flow<AppSettings> = dataStore.data.map { it.toAppSettings() }

    suspend fun update(transform: (AppSettings) -> AppSettings) {
        dataStore.edit { prefs -> transform(prefs.toAppSettings()).writeTo(prefs) }
    }

    private fun Preferences.toAppSettings(): AppSettings = AppSettings(
        displayIntervalSeconds = this[Keys.INTERVAL_SECONDS] ?: 15,
        shuffle = this[Keys.SHUFFLE] ?: true,
        kenBurnsEnabled = this[Keys.KEN_BURNS] ?: true,
        crossfadeEnabled = this[Keys.CROSSFADE] ?: true,
        showClock = this[Keys.SHOW_CLOCK] ?: true,
        showWeather = this[Keys.SHOW_WEATHER] ?: false,
        showExif = this[Keys.SHOW_EXIF] ?: false,
        showMemoryBadge = this[Keys.SHOW_MEMORY_BADGE] ?: true,
        sources = (this[Keys.SOURCES] ?: setOf(DisplaySource.ALL.name))
            .mapNotNull { runCatching { DisplaySource.valueOf(it) }.getOrNull() }
            .toSet()
            .ifEmpty { setOf(DisplaySource.ALL) },
        albumIds = this[Keys.ALBUM_IDS] ?: emptySet(),
        personIds = this[Keys.PERSON_IDS] ?: emptySet(),
        themeMode = this[Keys.THEME_MODE]
            ?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
            ?: ThemeMode.SYSTEM,
        weatherLatitude = this[Keys.WEATHER_LAT],
        weatherLongitude = this[Keys.WEATHER_LON],
        demoMode = this[Keys.DEMO_MODE] ?: false,
    )

    private fun AppSettings.writeTo(prefs: MutablePreferences) {
        prefs[Keys.INTERVAL_SECONDS] = displayIntervalSeconds
        prefs[Keys.SHUFFLE] = shuffle
        prefs[Keys.KEN_BURNS] = kenBurnsEnabled
        prefs[Keys.CROSSFADE] = crossfadeEnabled
        prefs[Keys.SHOW_CLOCK] = showClock
        prefs[Keys.SHOW_WEATHER] = showWeather
        prefs[Keys.SHOW_EXIF] = showExif
        prefs[Keys.SHOW_MEMORY_BADGE] = showMemoryBadge
        prefs[Keys.SOURCES] = sources.map { it.name }.toSet()
        prefs[Keys.ALBUM_IDS] = albumIds
        prefs[Keys.PERSON_IDS] = personIds
        prefs[Keys.THEME_MODE] = themeMode.name
        if (weatherLatitude != null) prefs[Keys.WEATHER_LAT] = weatherLatitude!! else prefs.remove(Keys.WEATHER_LAT)
        if (weatherLongitude != null) prefs[Keys.WEATHER_LON] = weatherLongitude!! else prefs.remove(Keys.WEATHER_LON)
        prefs[Keys.DEMO_MODE] = demoMode
    }

    private object Keys {
        val INTERVAL_SECONDS = intPreferencesKey("display_interval_seconds")
        val SHUFFLE = booleanPreferencesKey("shuffle")
        val KEN_BURNS = booleanPreferencesKey("ken_burns")
        val CROSSFADE = booleanPreferencesKey("crossfade")
        val SHOW_CLOCK = booleanPreferencesKey("show_clock")
        val SHOW_WEATHER = booleanPreferencesKey("show_weather")
        val SHOW_EXIF = booleanPreferencesKey("show_exif")
        val SHOW_MEMORY_BADGE = booleanPreferencesKey("show_memory_badge")
        val SOURCES = stringSetPreferencesKey("sources")
        val ALBUM_IDS = stringSetPreferencesKey("album_ids")
        val PERSON_IDS = stringSetPreferencesKey("person_ids")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val WEATHER_LAT = doublePreferencesKey("weather_lat")
        val WEATHER_LON = doublePreferencesKey("weather_lon")
        val DEMO_MODE = booleanPreferencesKey("demo_mode")
    }
}
