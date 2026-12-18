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
import app.atrium.core.model.MemoryCadence
import app.atrium.core.model.MemoryKind
import app.atrium.core.model.PhotoInfo
import app.atrium.core.model.PoolMix
import app.atrium.core.model.TemperatureUnit
import app.atrium.core.model.ThemeMode
import app.atrium.core.model.VideoMix
import app.atrium.core.model.collapseSources
import app.atrium.core.model.legacyMemoryCadence
import app.atrium.core.model.legacyPhotoInfo
import app.atrium.core.model.legacyPhotoInfoMode
import app.atrium.core.model.legacyVideoMix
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
        videoMix = this[Keys.VIDEO_MIX]
            ?.let { runCatching { VideoMix.valueOf(it) }.getOrNull() }
            ?: if (this[Keys.LEGACY_SHOW_VIDEOS] == null && this[Keys.LEGACY_VIDEO_SHARE_PERCENT] == null) {
                VideoMix.ONE_IN_50
            } else {
                legacyVideoMix(
                    showVideos = this[Keys.LEGACY_SHOW_VIDEOS] ?: true,
                    sharePercent = this[Keys.LEGACY_VIDEO_SHARE_PERCENT] ?: 5,
                )
            },
        showClock = this[Keys.SHOW_CLOCK] ?: true,
        clockFormat = this[Keys.CLOCK_FORMAT]
            ?.let { runCatching { ClockFormat.valueOf(it) }.getOrNull() }
            ?: ClockFormat.AUTO,
        showWeather = this[Keys.SHOW_WEATHER] ?: false,
        temperatureUnit = this[Keys.TEMPERATURE_UNIT]
            ?.let { runCatching { TemperatureUnit.valueOf(it) }.getOrNull() }
            ?: TemperatureUnit.AUTO,
        showCalendar = this[Keys.SHOW_CALENDAR] ?: false,
        calendarIds = this[Keys.CALENDAR_IDS]
            ?.mapNotNull { it.toLongOrNull() }
            ?.toSet()
            ?: emptySet(),
        calendarMaxEvents = (this[Keys.CALENDAR_MAX_EVENTS] ?: AppSettings.DEFAULT_CALENDAR_MAX_EVENTS)
            .takeIf { it in AppSettings.calendarMaxEventsChoices }
            ?: AppSettings.DEFAULT_CALENDAR_MAX_EVENTS,
        calendarHideTitles = this[Keys.CALENDAR_HIDE_TITLES] ?: false,
        photoInfo = photoInfo(),
        showMemoryBadge = this[Keys.SHOW_MEMORY_BADGE] ?: true,
        showRecentBadge = this[Keys.SHOW_RECENT_BADGE] ?: false,
        nightDimEnabled = this[Keys.NIGHT_DIM] ?: true,
        sleepWindowEnabled = this[Keys.SLEEP_WINDOW_ENABLED] ?: false,
        sleepStartMinute = (this[Keys.SLEEP_START_MINUTE] ?: 22 * 60).coerceIn(0, 1439),
        sleepEndMinute = (this[Keys.SLEEP_END_MINUTE] ?: 7 * 60).coerceIn(0, 1439),
        screenOffWhenDark = this[Keys.SCREEN_OFF_WHEN_DARK] ?: false,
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
        memoryTypes = memoryTypes(),
        memoryCadence = this[Keys.MEMORY_CADENCE_MINUTES]
            ?.let { minutes -> MemoryCadence.entries.firstOrNull { it.minutes == minutes } }
            ?: legacyMemoryCadence(
                types = memoryTypes(),
                sharePercent = this[Keys.LEGACY_MEMORY_SHARE_PERCENT] ?: 10,
            ),
        poolMix = when (
            this[Keys.POOL_MIX]?.let { runCatching { PoolMix.valueOf(it) }.getOrNull() }
        ) {
            null -> PoolMix.RANDOM
            PoolMix.RANDOM -> PoolMix.RANDOM
            else -> PoolMix.BALANCED
        },
        themeMode = this[Keys.THEME_MODE]
            ?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
            ?: ThemeMode.SYSTEM,
        dynamicColor = this[Keys.DYNAMIC_COLOR] ?: false,
        demoMode = this[Keys.DEMO_MODE] ?: false,
    ).collapseSources()

    private fun Preferences.memoryTypes(): Set<MemoryKind> =
        this[Keys.MEMORY_TYPES]?.let { stored ->
            stored.mapNotNull { runCatching { MemoryKind.valueOf(it) }.getOrNull() }.toSet()
        } ?: setOf(MemoryKind.ON_THIS_DAY)

    private fun Preferences.photoInfo(): PhotoInfo {
        val hasFlags = this[Keys.PHOTO_PLACE_DATE] != null || this[Keys.PHOTO_PEOPLE] != null ||
            this[Keys.PHOTO_CAMERA] != null || this[Keys.PHOTO_DESCRIPTION] != null
        if (hasFlags) {
            return PhotoInfo(
                placeDate = this[Keys.PHOTO_PLACE_DATE] ?: false,
                people = this[Keys.PHOTO_PEOPLE] ?: false,
                camera = this[Keys.PHOTO_CAMERA] ?: false,
                description = this[Keys.PHOTO_DESCRIPTION] ?: false,
            )
        }
        legacyPhotoInfoMode(this[Keys.LEGACY_PHOTO_INFO])?.let { return it }
        return legacyPhotoInfo(
            showExif = this[Keys.LEGACY_SHOW_EXIF] ?: false,
            showPeople = this[Keys.LEGACY_SHOW_PEOPLE] ?: false,
            showCamera = this[Keys.LEGACY_SHOW_CAMERA] ?: false,
            showDescription = this[Keys.LEGACY_SHOW_DESCRIPTION] ?: false,
        )
    }

    private fun AppSettings.writeTo(prefs: MutablePreferences) {
        prefs[Keys.INTERVAL_SECONDS] = displayIntervalSeconds
        prefs[Keys.KEN_BURNS] = kenBurnsEnabled
        prefs[Keys.CROSSFADE] = crossfadeEnabled
        prefs[Keys.VIDEO_MIX] = videoMix.name
        prefs[Keys.SHOW_CLOCK] = showClock
        prefs[Keys.CLOCK_FORMAT] = clockFormat.name
        prefs[Keys.SHOW_WEATHER] = showWeather
        prefs[Keys.TEMPERATURE_UNIT] = temperatureUnit.name
        prefs[Keys.SHOW_CALENDAR] = showCalendar
        prefs[Keys.CALENDAR_IDS] = calendarIds.map { it.toString() }.toSet()
        prefs[Keys.CALENDAR_MAX_EVENTS] = calendarMaxEvents
        prefs[Keys.CALENDAR_HIDE_TITLES] = calendarHideTitles
        prefs[Keys.PHOTO_PLACE_DATE] = photoInfo.placeDate
        prefs[Keys.PHOTO_PEOPLE] = photoInfo.people
        prefs[Keys.PHOTO_CAMERA] = photoInfo.camera
        prefs[Keys.PHOTO_DESCRIPTION] = photoInfo.description
        prefs[Keys.SHOW_MEMORY_BADGE] = showMemoryBadge
        prefs[Keys.SHOW_RECENT_BADGE] = showRecentBadge
        prefs[Keys.NIGHT_DIM] = nightDimEnabled
        prefs[Keys.SLEEP_WINDOW_ENABLED] = sleepWindowEnabled
        prefs[Keys.SLEEP_START_MINUTE] = sleepStartMinute
        prefs[Keys.SLEEP_END_MINUTE] = sleepEndMinute
        prefs[Keys.SCREEN_OFF_WHEN_DARK] = screenOffWhenDark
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
        prefs[Keys.MEMORY_CADENCE_MINUTES] = memoryCadence.minutes
        prefs[Keys.POOL_MIX] = poolMix.name
        prefs[Keys.THEME_MODE] = themeMode.name
        prefs[Keys.DYNAMIC_COLOR] = dynamicColor
        prefs[Keys.DEMO_MODE] = demoMode
    }

    private object Keys {
        val INTERVAL_SECONDS = intPreferencesKey("display_interval_seconds")
        val KEN_BURNS = booleanPreferencesKey("ken_burns")
        val CROSSFADE = booleanPreferencesKey("crossfade")
        val VIDEO_MIX = stringPreferencesKey("video_mix")
        val SHOW_CLOCK = booleanPreferencesKey("show_clock")
        val CLOCK_FORMAT = stringPreferencesKey("clock_format")
        val SHOW_WEATHER = booleanPreferencesKey("show_weather")
        val TEMPERATURE_UNIT = stringPreferencesKey("temperature_unit")
        val SHOW_CALENDAR = booleanPreferencesKey("calendar_enabled")
        val CALENDAR_IDS = stringSetPreferencesKey("calendar_ids")
        val CALENDAR_MAX_EVENTS = intPreferencesKey("calendar_max_events")
        val CALENDAR_HIDE_TITLES = booleanPreferencesKey("calendar_hide_titles")
        val PHOTO_PLACE_DATE = booleanPreferencesKey("photo_place_date")
        val PHOTO_PEOPLE = booleanPreferencesKey("photo_people")
        val PHOTO_CAMERA = booleanPreferencesKey("photo_camera")
        val PHOTO_DESCRIPTION = booleanPreferencesKey("photo_description")
        val SHOW_MEMORY_BADGE = booleanPreferencesKey("show_memory_badge")
        val SHOW_RECENT_BADGE = booleanPreferencesKey("show_recent_badge")
        val NIGHT_DIM = booleanPreferencesKey("night_dim")
        val SLEEP_WINDOW_ENABLED = booleanPreferencesKey("sleep_window_enabled")
        val SLEEP_START_MINUTE = intPreferencesKey("sleep_start_minute")
        val SLEEP_END_MINUTE = intPreferencesKey("sleep_end_minute")
        val SCREEN_OFF_WHEN_DARK = booleanPreferencesKey("screen_off_when_dark")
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
        val MEMORY_CADENCE_MINUTES = intPreferencesKey("memory_cadence_minutes")
        val POOL_MIX = stringPreferencesKey("pool_mix")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val DEMO_MODE = booleanPreferencesKey("demo_mode")

        // Nur lesen: Werte der Vorgängerversion, absichtlich nicht mehr geschrieben.
        val LEGACY_SHOW_VIDEOS = booleanPreferencesKey("show_videos")
        val LEGACY_VIDEO_SHARE_PERCENT = intPreferencesKey("video_share_percent")
        val LEGACY_MEMORY_SHARE_PERCENT = intPreferencesKey("memory_share_percent")
        val LEGACY_SHOW_EXIF = booleanPreferencesKey("show_exif")
        val LEGACY_SHOW_PEOPLE = booleanPreferencesKey("show_people")
        val LEGACY_SHOW_CAMERA = booleanPreferencesKey("show_camera")
        val LEGACY_SHOW_DESCRIPTION = booleanPreferencesKey("show_description")
        val LEGACY_PHOTO_INFO = stringPreferencesKey("photo_info")
    }
}
