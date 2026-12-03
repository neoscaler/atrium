package app.atrium.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import app.atrium.core.model.AppSettings
import app.atrium.core.model.DisplaySource
import app.atrium.core.model.MemoryKind
import app.atrium.core.model.POOL_SOURCES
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
        showVideos = this[Keys.SHOW_VIDEOS] ?: false,
        showClock = this[Keys.SHOW_CLOCK] ?: true,
        showWeather = this[Keys.SHOW_WEATHER] ?: false,
        showExif = this[Keys.SHOW_EXIF] ?: false,
        showMemoryBadge = this[Keys.SHOW_MEMORY_BADGE] ?: true,
        sources = (this[Keys.SOURCES] ?: POOL_SOURCES.map { it.name }.toSet())
            .flatMap { name ->
                // Altbestand: "ALL" aus früheren Versionen in die konkreten Pool-Quellen übersetzen.
                if (name == LEGACY_ALL) POOL_SOURCES.map { it.name } else listOf(name)
            }
            .mapNotNull { runCatching { DisplaySource.valueOf(it) }.getOrNull() }
            .toSet()
            .ifEmpty { POOL_SOURCES },
        albumIds = this[Keys.ALBUM_IDS] ?: emptySet(),
        personIds = this[Keys.PERSON_IDS] ?: emptySet(),
        tagIds = this[Keys.TAG_IDS] ?: emptySet(),
        memoryTypes = (this[Keys.MEMORY_TYPES] ?: setOf(MemoryKind.ON_THIS_DAY.name))
            .mapNotNull { runCatching { MemoryKind.valueOf(it) }.getOrNull() }
            .toSet()
            .ifEmpty { setOf(MemoryKind.ON_THIS_DAY) },
        videoSharePercent = (this[Keys.VIDEO_SHARE_PERCENT] ?: 10).coerceIn(0, 100),
        themeMode = this[Keys.THEME_MODE]
            ?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
            ?: ThemeMode.SYSTEM,
        demoMode = this[Keys.DEMO_MODE] ?: false,
    )

    private fun AppSettings.writeTo(prefs: MutablePreferences) {
        prefs[Keys.INTERVAL_SECONDS] = displayIntervalSeconds
        prefs[Keys.SHUFFLE] = shuffle
        prefs[Keys.KEN_BURNS] = kenBurnsEnabled
        prefs[Keys.CROSSFADE] = crossfadeEnabled
        prefs[Keys.SHOW_VIDEOS] = showVideos
        prefs[Keys.SHOW_CLOCK] = showClock
        prefs[Keys.SHOW_WEATHER] = showWeather
        prefs[Keys.SHOW_EXIF] = showExif
        prefs[Keys.SHOW_MEMORY_BADGE] = showMemoryBadge
        prefs[Keys.SOURCES] = sources.map { it.name }.toSet()
        prefs[Keys.ALBUM_IDS] = albumIds
        prefs[Keys.PERSON_IDS] = personIds
        prefs[Keys.TAG_IDS] = tagIds
        prefs[Keys.MEMORY_TYPES] = memoryTypes.map { it.name }.toSet()
        prefs[Keys.VIDEO_SHARE_PERCENT] = videoSharePercent
        prefs[Keys.THEME_MODE] = themeMode.name
        prefs[Keys.DEMO_MODE] = demoMode
    }

    private object Keys {
        val INTERVAL_SECONDS = intPreferencesKey("display_interval_seconds")
        val SHUFFLE = booleanPreferencesKey("shuffle")
        val KEN_BURNS = booleanPreferencesKey("ken_burns")
        val CROSSFADE = booleanPreferencesKey("crossfade")
        val SHOW_VIDEOS = booleanPreferencesKey("show_videos")
        val SHOW_CLOCK = booleanPreferencesKey("show_clock")
        val SHOW_WEATHER = booleanPreferencesKey("show_weather")
        val SHOW_EXIF = booleanPreferencesKey("show_exif")
        val SHOW_MEMORY_BADGE = booleanPreferencesKey("show_memory_badge")
        val SOURCES = stringSetPreferencesKey("sources")
        val ALBUM_IDS = stringSetPreferencesKey("album_ids")
        val PERSON_IDS = stringSetPreferencesKey("person_ids")
        val TAG_IDS = stringSetPreferencesKey("tag_ids")
        val MEMORY_TYPES = stringSetPreferencesKey("memory_types")
        val VIDEO_SHARE_PERCENT = intPreferencesKey("video_share_percent")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DEMO_MODE = booleanPreferencesKey("demo_mode")
    }

    private companion object {
        const val LEGACY_ALL = "ALL"
    }
}
