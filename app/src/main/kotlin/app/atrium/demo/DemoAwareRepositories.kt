package app.atrium.demo

import app.atrium.BuildConfig
import app.atrium.core.model.Album
import app.atrium.core.model.AssetPage
import app.atrium.core.model.AssetQuery
import app.atrium.core.model.CalendarEvent
import app.atrium.core.model.CalendarRef
import app.atrium.core.model.FaceBox
import app.atrium.core.model.LibraryStats
import app.atrium.core.model.MediaAsset
import app.atrium.core.model.MediaFilter
import app.atrium.core.model.MemoryKind
import app.atrium.core.model.Person
import app.atrium.core.model.Tag
import app.atrium.core.model.WeatherNow
import app.atrium.data.calendar.CalendarProviderRepository
import app.atrium.data.immich.ImmichRepositoryImpl
import app.atrium.data.location.LocationManagerRepository
import app.atrium.data.weather.OpenMeteoRepository
import app.atrium.domain.AppSettingsRepository
import app.atrium.domain.CalendarRepository
import app.atrium.domain.ImmichRepository
import app.atrium.domain.LocationRepository
import app.atrium.domain.WeatherRepository
import java.time.Instant
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/**
 * Leitet im Demo-Modus (nur Debug-Builds) auf lokale Beispieldaten um,
 * sonst an das echte Immich-Repository durch.
 */
class DemoAwareImmichRepository @Inject constructor(
    private val real: ImmichRepositoryImpl,
    private val fake: FakeImmichRepository,
    private val settingsRepository: AppSettingsRepository,
) : ImmichRepository {

    private suspend fun demoActive() = BuildConfig.DEBUG && settingsRepository.settings.first().demoMode

    override suspend fun albums(): List<Album> = if (demoActive()) fake.albums() else real.albums()

    override suspend fun people(): List<Person> = if (demoActive()) fake.people() else real.people()

    override suspend fun tags(): List<Tag> = if (demoActive()) fake.tags() else real.tags()

    override suspend fun searchAssets(query: AssetQuery): AssetPage =
        if (demoActive()) fake.searchAssets(query) else real.searchAssets(query)

    override suspend fun randomAssets(query: AssetQuery): List<MediaAsset> =
        if (demoActive()) fake.randomAssets(query) else real.randomAssets(query)

    override suspend fun facesFor(assetId: String): List<FaceBox> =
        if (demoActive()) fake.facesFor(assetId) else real.facesFor(assetId)

    override suspend fun memories(types: Set<MemoryKind>): List<MediaAsset> =
        if (demoActive()) fake.memories(types) else real.memories(types)

    override suspend fun statistics(filter: MediaFilter): LibraryStats =
        if (demoActive()) fake.statistics(filter) else real.statistics(filter)
}

/** Gleiches Prinzip fürs Wetter: im Demo-Modus feste Beispieldaten statt Open-Meteo. */
class DemoAwareWeatherRepository @Inject constructor(
    private val real: OpenMeteoRepository,
    private val settingsRepository: AppSettingsRepository,
) : WeatherRepository {

    private suspend fun demoActive() = BuildConfig.DEBUG && settingsRepository.settings.first().demoMode

    override suspend fun currentWeather(latitude: Double, longitude: Double): Result<WeatherNow> =
        if (demoActive()) {
            Result.success(WeatherNow(temperatureC = 18.5, weatherCode = 2, isDay = true))
        } else {
            real.currentWeather(latitude, longitude)
        }
}

/** Gleiches Prinzip für den Standort: im Demo-Modus feste Beispiel-Koordinaten (Wien). */
class DemoAwareLocationRepository @Inject constructor(
    private val real: LocationManagerRepository,
    private val settingsRepository: AppSettingsRepository,
) : LocationRepository {

    private suspend fun demoActive() = BuildConfig.DEBUG && settingsRepository.settings.first().demoMode

    override suspend fun currentLocation(): Result<Pair<Double, Double>> =
        if (demoActive()) {
            Result.success(48.2082 to 16.3738)
        } else {
            real.currentLocation()
        }
}

/** Gleiches Prinzip für Kalender: im Demo-Modus Beispieltermine statt des Geräte-Providers. */
class DemoAwareCalendarRepository @Inject constructor(
    private val real: CalendarProviderRepository,
    private val fake: FakeCalendarRepository,
    private val settingsRepository: AppSettingsRepository,
) : CalendarRepository {

    private suspend fun demoActive() = BuildConfig.DEBUG && settingsRepository.settings.first().demoMode

    override suspend fun calendars(): List<CalendarRef> =
        if (demoActive()) fake.calendars() else real.calendars()

    override suspend fun upcoming(
        from: Instant,
        to: Instant,
        calendarIds: Set<Long>,
    ): Result<List<CalendarEvent>> =
        if (demoActive()) {
            fake.upcoming(from, to, calendarIds)
        } else {
            real.upcoming(from, to, calendarIds)
        }
}
