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
import app.atrium.core.model.ClockFormat
import app.atrium.core.model.MIN_YEAR
import app.atrium.core.model.MemoryKind
import app.atrium.core.model.PoolMix
import app.atrium.core.model.TemperatureUnit
import app.atrium.core.model.ThemeMode
import app.atrium.core.model.collapseSources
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
    private val appearanceHint: AppearanceHint,
) {
    private val dataStore = context.settingsDataStore

    val settings: Flow<AppSettings> = dataStore.data.map { it.toAppSettings() }

    suspend fun update(transform: (AppSettings) -> AppSettings) {
        var written: AppSettings? = null
        dataStore.edit { prefs ->
            val next = transform(prefs.toAppSettings())
            next.writeTo(prefs)
            written = next
        }
        written?.let { appearanceHint.themeMode = it.themeMode }
    }

    private fun Preferences.toAppSettings(): AppSettings = AppSettings(
        displayIntervalSeconds = AppSettings.nearestDisplayInterval(
            this[Keys.INTERVAL_SECONDS] ?: AppSettings.DEFAULT_DISPLAY_INTERVAL_SECONDS,
        ),
        kenBurnsEnabled = this[Keys.KEN_BURNS] ?: true,
        crossfadeEnabled = this[Keys.CROSSFADE] ?: true,
        showVideos = this[Keys.SHOW_VIDEOS] ?: true,
        showClock = this[Keys.SHOW_CLOCK] ?: true,
        clockFormat = this[Keys.CLOCK_FORMAT]
            ?.let { runCatching { ClockFormat.valueOf(it) }.getOrNull() }
            ?: ClockFormat.AUTO,
        showWeather = this[Keys.SHOW_WEATHER] ?: false,
        temperatureUnit = this[Keys.TEMPERATURE_UNIT]
            ?.let { runCatching { TemperatureUnit.valueOf(it) }.getOrNull() }
            ?: TemperatureUnit.AUTO,
        showExif = this[Keys.SHOW_EXIF] ?: false,
        showPeople = this[Keys.SHOW_PEOPLE] ?: false,
        showCamera = this[Keys.SHOW_CAMERA] ?: false,
        showDescription = this[Keys.SHOW_DESCRIPTION] ?: false,
        showMemoryBadge = this[Keys.SHOW_MEMORY_BADGE] ?: true,
        showRecentBadge = this[Keys.SHOW_RECENT_BADGE] ?: true,
        nightDimEnabled = this[Keys.NIGHT_DIM] ?: true,
        sleepWindowEnabled = this[Keys.SLEEP_WINDOW_ENABLED] ?: false,
        sleepStartMinute = (this[Keys.SLEEP_START_MINUTE] ?: 22 * 60).coerceIn(0, 1439),
        sleepEndMinute = (this[Keys.SLEEP_END_MINUTE] ?: 7 * 60).coerceIn(0, 1439),
        burnInProtectionEnabled = this[Keys.BURN_IN_PROTECTION] ?: true,
        albumIds = this[Keys.ALBUM_IDS] ?: emptySet(),
        personIds = this[Keys.PERSON_IDS] ?: emptySet(),
        tagIds = this[Keys.TAG_IDS] ?: emptySet(),
        favoritesOnly = this[Keys.FAVORITES_ONLY] ?: false,
        takenFromYear = this[Keys.TAKEN_FROM_YEAR]?.takeIf { it >= MIN_YEAR },
        excludedAlbumIds = this[Keys.EXCLUDED_ALBUM_IDS] ?: emptySet(),
        excludedPersonIds = this[Keys.EXCLUDED_PERSON_IDS] ?: emptySet(),
        excludedTagIds = this[Keys.EXCLUDED_TAG_IDS] ?: emptySet(),
        minRating = this[Keys.MIN_RATING]?.takeIf { it in 1..5 },
        memoryTypes = (this[Keys.MEMORY_TYPES] ?: setOf(MemoryKind.ON_THIS_DAY.name))
            .mapNotNull { runCatching { MemoryKind.valueOf(it) }.getOrNull() }
            .toSet(),
        videoSharePercent = (this[Keys.VIDEO_SHARE_PERCENT] ?: 5).coerceIn(0, 100),
        memorySharePercent = (this[Keys.MEMORY_SHARE_PERCENT] ?: 10).coerceIn(0, 100),
        poolMix = when (
            this[Keys.POOL_MIX]?.let { runCatching { PoolMix.valueOf(it) }.getOrNull() }
        ) {
            PoolMix.RANDOM -> PoolMix.RANDOM
            else -> PoolMix.BALANCED
        },
        themeMode = this[Keys.THEME_MODE]
            ?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
            ?: ThemeMode.SYSTEM,
        dynamicColor = this[Keys.DYNAMIC_COLOR] ?: false,
        demoMode = this[Keys.DEMO_MODE] ?: false,
    ).collapseSources()

    private fun AppSettings.writeTo(prefs: MutablePreferences) {
        prefs[Keys.INTERVAL_SECONDS] = displayIntervalSeconds
        prefs[Keys.KEN_BURNS] = kenBurnsEnabled
        prefs[Keys.CROSSFADE] = crossfadeEnabled
        prefs[Keys.SHOW_VIDEOS] = showVideos
        prefs[Keys.SHOW_CLOCK] = showClock
        prefs[Keys.CLOCK_FORMAT] = clockFormat.name
        prefs[Keys.SHOW_WEATHER] = showWeather
        prefs[Keys.TEMPERATURE_UNIT] = temperatureUnit.name
        prefs[Keys.SHOW_EXIF] = showExif
        prefs[Keys.SHOW_PEOPLE] = showPeople
        prefs[Keys.SHOW_CAMERA] = showCamera
        prefs[Keys.SHOW_DESCRIPTION] = showDescription
        prefs[Keys.SHOW_MEMORY_BADGE] = showMemoryBadge
        prefs[Keys.SHOW_RECENT_BADGE] = showRecentBadge
        prefs[Keys.NIGHT_DIM] = nightDimEnabled
        prefs[Keys.SLEEP_WINDOW_ENABLED] = sleepWindowEnabled
        prefs[Keys.SLEEP_START_MINUTE] = sleepStartMinute
        prefs[Keys.SLEEP_END_MINUTE] = sleepEndMinute
        prefs[Keys.BURN_IN_PROTECTION] = burnInProtectionEnabled
        prefs[Keys.ALBUM_IDS] = albumIds
        prefs[Keys.PERSON_IDS] = personIds
        prefs[Keys.TAG_IDS] = tagIds
        prefs[Keys.FAVORITES_ONLY] = favoritesOnly
        takenFromYear?.let { prefs[Keys.TAKEN_FROM_YEAR] = it } ?: prefs.remove(Keys.TAKEN_FROM_YEAR)
        prefs[Keys.EXCLUDED_ALBUM_IDS] = excludedAlbumIds
        prefs[Keys.EXCLUDED_PERSON_IDS] = excludedPersonIds
        prefs[Keys.EXCLUDED_TAG_IDS] = excludedTagIds
        minRating?.let { prefs[Keys.MIN_RATING] = it } ?: prefs.remove(Keys.MIN_RATING)
        prefs[Keys.MEMORY_TYPES] = memoryTypes.map { it.name }.toSet()
        prefs[Keys.VIDEO_SHARE_PERCENT] = videoSharePercent
        prefs[Keys.MEMORY_SHARE_PERCENT] = memorySharePercent
        prefs[Keys.POOL_MIX] = poolMix.name
        prefs[Keys.THEME_MODE] = themeMode.name
        prefs[Keys.DYNAMIC_COLOR] = dynamicColor
        prefs[Keys.DEMO_MODE] = demoMode
    }

    private object Keys {
        val INTERVAL_SECONDS = intPreferencesKey("display_interval_seconds")
        val KEN_BURNS = booleanPreferencesKey("ken_burns")
        val CROSSFADE = booleanPreferencesKey("crossfade")
        val SHOW_VIDEOS = booleanPreferencesKey("show_videos")
        val SHOW_CLOCK = booleanPreferencesKey("show_clock")
        val CLOCK_FORMAT = stringPreferencesKey("clock_format")
        val SHOW_WEATHER = booleanPreferencesKey("show_weather")
        val TEMPERATURE_UNIT = stringPreferencesKey("temperature_unit")
        val SHOW_EXIF = booleanPreferencesKey("show_exif")
        val SHOW_PEOPLE = booleanPreferencesKey("show_people")
        val SHOW_CAMERA = booleanPreferencesKey("show_camera")
        val SHOW_DESCRIPTION = booleanPreferencesKey("show_description")
        val SHOW_MEMORY_BADGE = booleanPreferencesKey("show_memory_badge")
        val SHOW_RECENT_BADGE = booleanPreferencesKey("show_recent_badge")
        val NIGHT_DIM = booleanPreferencesKey("night_dim")
        val SLEEP_WINDOW_ENABLED = booleanPreferencesKey("sleep_window_enabled")
        val SLEEP_START_MINUTE = intPreferencesKey("sleep_start_minute")
        val SLEEP_END_MINUTE = intPreferencesKey("sleep_end_minute")
        val BURN_IN_PROTECTION = booleanPreferencesKey("burn_in_protection")
        val ALBUM_IDS = stringSetPreferencesKey("album_ids")
        val PERSON_IDS = stringSetPreferencesKey("person_ids")
        val TAG_IDS = stringSetPreferencesKey("tag_ids")
        val FAVORITES_ONLY = booleanPreferencesKey("favorites_only")
        val TAKEN_FROM_YEAR = intPreferencesKey("taken_from_year")
        val EXCLUDED_ALBUM_IDS = stringSetPreferencesKey("excluded_album_ids")
        val EXCLUDED_PERSON_IDS = stringSetPreferencesKey("excluded_person_ids")
        val EXCLUDED_TAG_IDS = stringSetPreferencesKey("excluded_tag_ids")
        val MIN_RATING = intPreferencesKey("min_rating")
        val MEMORY_TYPES = stringSetPreferencesKey("memory_types")
        val VIDEO_SHARE_PERCENT = intPreferencesKey("video_share_percent")
        val MEMORY_SHARE_PERCENT = intPreferencesKey("memory_share_percent")
        val POOL_MIX = stringPreferencesKey("pool_mix")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val DEMO_MODE = booleanPreferencesKey("demo_mode")
    }
}
