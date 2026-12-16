package app.atrium.demo

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.media3.exoplayer.ExoPlayer
import app.atrium.core.common.AppDispatchers
import app.atrium.core.designsystem.AtriumTheme
import app.atrium.core.designsystem.LocalWindowWidthSizeClass
import app.atrium.core.designsystem.widthSizeClassOf
import app.atrium.core.input.DisplayInput
import app.atrium.core.model.AppError
import app.atrium.core.model.AppSettings
import app.atrium.core.model.AssetPage
import app.atrium.core.model.AssetQuery
import app.atrium.core.model.CalendarEvent
import app.atrium.core.model.CalendarRef
import app.atrium.core.model.ClockFormat
import app.atrium.core.model.MediaAsset
import app.atrium.core.model.MemoryKind
import app.atrium.core.model.PhotoInfo
import app.atrium.core.model.PoolMix
import app.atrium.core.model.VideoMix
import app.atrium.core.model.WeatherNow
import app.atrium.domain.AppSettingsRepository
import app.atrium.domain.CalendarRepository
import app.atrium.domain.ImmichRepository
import app.atrium.domain.LocationRepository
import app.atrium.domain.ShowHistoryRepository
import app.atrium.domain.WeatherRepository
import app.atrium.feature.player.AssetFeed
import app.atrium.feature.player.LocalClock
import app.atrium.feature.player.PlayerScreen
import app.atrium.feature.player.PlayerViewModel
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.test.junit4.createComposeRule
import app.atrium.testing.snapStable
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import coil3.ImageLoader
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import java.io.File
import java.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import java.time.LocalDateTime
import java.time.LocalTime
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Headless UI screenshots of the player with demo data (no emulator, no Immich).
 * Run:  ./gradlew :app:recordRoborazziDebug   → PNGs in app/src/test/screenshots/
 *       ./gradlew :app:verifyRoborazziDebug   → compares against goldens
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = RobolectricDeviceQualifiers.Pixel5)
class PlayerScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val imageLoaders = mutableListOf<ImageLoader>()

    /**
     * Coil decodes on Dispatchers.IO by default. A decode still in flight when a test ends
     * outlives the Robolectric sandbox and then aborts the native graphics runtime
     * ("JniConstants: Class not found"), which killed the whole test JVM. Decoding inline keeps
     * the work on the test thread and makes the capture deterministic.
     */
    private fun newImageLoader(): ImageLoader =
        ImageLoader.Builder(context)
            .coroutineContext(Dispatchers.Unconfined)
            .build()
            .also { imageLoaders += it }

    @After
    fun shutDownImageLoaders() {
        imageLoaders.forEach { it.shutdown() }
        imageLoaders.clear()
    }

    private val content = mutableStateOf<@Composable () -> Unit>({})
    private val contentKey = mutableIntStateOf(0)

    @Before
    fun setUp() {
        // Frozen clock: Ken Burns and the asset transition would otherwise keep
        // the composition busy for the whole display interval.
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            key(contentKey.intValue) { content.value() }
        }
    }

    private fun snap(path: String, block: @Composable () -> Unit) {
        content.value = block
        contentKey.intValue++
        composeRule.waitForIdle()
        composeRule.snapStable(path)
    }

    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun makeViewModel(
        context: Context,
        // Coil does not load android.resource:// reliably under Robolectric — rewrite to file://
        repository: ImmichRepository = FakeImmichRepository(context).withFileUrls(context),
        settings: AppSettings = AppSettings(
            displayIntervalSeconds = 3600,
            videoMix = VideoMix.OFF,
            showClock = true,
            showWeather = true,
            photoInfo = PhotoInfo.MINIMAL,
            showMemoryBadge = true,
            poolMix = PoolMix.RECENT,
        ),
        weather: WeatherNow = WeatherNow(temperatureC = 18.5, weatherCode = 2, isDay = true),
        calendarEvents: List<CalendarEvent> = emptyList(),
    ): PlayerViewModel {
        val settingsFlow = MutableStateFlow(settings)
        val settingsRepo = object : AppSettingsRepository {
            override val settings: Flow<AppSettings> = settingsFlow
            override suspend fun update(transform: (AppSettings) -> AppSettings) {
                settingsFlow.value = transform(settingsFlow.value)
            }
        }
        val weatherRepo = object : WeatherRepository {
            override suspend fun currentWeather(latitude: Double, longitude: Double): Result<WeatherNow> =
                Result.success(weather)
        }
        val locationRepo = object : LocationRepository {
            override suspend fun currentLocation(): Result<Pair<Double, Double>> =
                Result.success(48.2082 to 16.3738)
        }
        val calendarRepo = object : CalendarRepository {
            override suspend fun calendars(): List<CalendarRef> = emptyList()
            override suspend fun upcoming(
                from: java.time.Instant,
                to: java.time.Instant,
                calendarIds: Set<Long>,
            ): Result<List<CalendarEvent>> = Result.success(calendarEvents)
        }
        val dispatchers = AppDispatchers()
        return PlayerViewModel(
            feed = AssetFeed(repository, dispatchers, NoHistory),
            repository = repository,
            settingsRepository = settingsRepo,
            weatherRepository = weatherRepo,
            locationRepository = locationRepo,
            calendarRepository = calendarRepo,
            dispatchers = dispatchers,
        )
    }

    private fun render(player: PlayerViewModel, imageLoader: ImageLoader, exoPlayer: ExoPlayer): @Composable () -> Unit = {
        CompositionLocalProvider(
            LocalClock provides { LocalDateTime.of(2024, 11, 21, 9, 41) },
            LocalWindowWidthSizeClass provides widthSizeClassOf(LocalConfiguration.current),
        ) {
            AtriumTheme(darkTheme = true) {
                PlayerScreen(
                    onOpenSettings = {},
                    imageLoader = imageLoader,
                    exoPlayer = exoPlayer,
                    viewModel = player,
                )
            }
        }
    }

    // ExoPlayer.Builder crashes under Robolectric (registerDeviceIdChangeListener);
    // demo assets are images only, so a no-op proxy is enough.
    private fun noopExoPlayer(): ExoPlayer =
        java.lang.reflect.Proxy.newProxyInstance(
            ExoPlayer::class.java.classLoader,
            arrayOf(ExoPlayer::class.java),
        ) { _, method, _ ->
            when (method.returnType) {
                java.lang.Boolean.TYPE -> false
                java.lang.Integer.TYPE -> 0
                java.lang.Long.TYPE -> 0L
                else -> null
            }
        } as ExoPlayer

    @Test
    fun `phone portrait`() {
        val imageLoader = newImageLoader()
        val viewModel = makeViewModel(context)
        val exoPlayer = noopExoPlayer()
        val render = render(viewModel, imageLoader, exoPlayer)

        snap("player/phone_01_first_asset.png") { render() }
        viewModel.onInput(DisplayInput.Tap)
        snap("player/phone_02_controls.png") { render() }
        viewModel.onInput(DisplayInput.Tap)

        repeat(5) { i ->
            viewModel.advance()
            snap("player/phone_asset_${i + 2}.png") { render() }
        }
    }

    @Test
    @Config(qualifiers = "w851dp-h393dp-440dpi")
    fun `landscape wide`() {
        val imageLoader = newImageLoader()
        val viewModel = makeViewModel(context)
        val exoPlayer = noopExoPlayer()
        val render = render(viewModel, imageLoader, exoPlayer)

        snap("player/landscape_01_first_asset.png") { render() }
        viewModel.onInput(DisplayInput.Tap)
        snap("player/landscape_02_controls.png") { render() }
        viewModel.onInput(DisplayInput.Tap)

        // durch die Assets blättern — auch Hochkant-Assets im breiten Layout (Duo-Split)
        repeat(5) { i ->
            viewModel.advance()
            snap("player/landscape_asset_${i + 2}.png") { render() }
        }
    }

    /** Pixel Tablet in the dock: 1280x800 dp at 320 dpi = 2560x1600 px, controls visible. */
    @Test
    @Config(qualifiers = "w1280dp-h800dp-320dpi")
    fun `pixel tablet controls`() {
        val viewModel = makeViewModel(context)
        val render = render(viewModel, newImageLoader(), noopExoPlayer())

        snap("player/pixel_tablet_01_first_asset.png") { render() }
        viewModel.onInput(DisplayInput.Tap)
        snap("player/pixel_tablet_02_controls.png") { render() }
    }

    @Test
    @Config(qualifiers = "w1280dp-h800dp-160dpi")
    fun `twelve hour clock`() {
        val viewModel = makeViewModel(
            context,
            settings = AppSettings(
                displayIntervalSeconds = 3600,
                videoMix = VideoMix.OFF,
                showClock = true,
                showWeather = true,
                photoInfo = PhotoInfo.MINIMAL,
                poolMix = PoolMix.RECENT,
                clockFormat = ClockFormat.H12,
            ),
        )
        snap("player/landscape_12h.png") {
            render(viewModel, newImageLoader(), noopExoPlayer())()
        }
    }

    @Test
    @Config(qualifiers = "w1280dp-h800dp-160dpi")
    fun `tablet portrait pair`() {
        val repository = unsplashRepository(
            listOf(
                unsplashAsset("u-portrait-1", "portrait-1", 1200, 1800, "2024-05-01T10:00:00Z", "Zermatt", "Switzerland"),
                unsplashAsset("u-portrait-2", "portrait-2", 1200, 1800, "2024-04-01T10:00:00Z", "Pragser Wildsee", "Italy"),
            ),
        )
        val viewModel = makeViewModel(context, repository)
        snap("player/tablet_pair.png") { render(viewModel, newImageLoader(), noopExoPlayer())() }
    }

    @Test
    @Config(qualifiers = "w1280dp-h800dp-160dpi")
    fun `tablet landscape`() {
        val repository = unsplashRepository(
            listOf(
                unsplashAsset("u-landscape", "landscape-1", 1800, 1125, "2024-06-01T10:00:00Z", "Alaska", "USA"),
            ),
        )
        val viewModel = makeViewModel(context, repository)
        snap("player/tablet_landscape.png") { render(viewModel, newImageLoader(), noopExoPlayer())() }
    }

    @Test
    @Config(qualifiers = "w1280dp-h800dp-160dpi")
    fun `weather at night`() {
        val repository = unsplashRepository(
            listOf(
                unsplashAsset("u-landscape", "landscape-1", 1800, 1125, "2024-06-01T10:00:00Z", "Alaska", "USA"),
            ),
        )
        val viewModel = makeViewModel(
            context,
            repository,
            weather = WeatherNow(temperatureC = 8.0, weatherCode = 0, isDay = false),
        )
        snap("player/tablet_weather_night.png") { render(viewModel, newImageLoader(), noopExoPlayer())() }
    }

    @Test
    @Config(qualifiers = "w1280dp-h800dp-160dpi")
    fun `metadata overlays tablet`() {
        val imageLoader = newImageLoader()
        val exoPlayer = noopExoPlayer()
        val details = AppSettings(
            displayIntervalSeconds = 3600,
            videoMix = VideoMix.OFF,
            showClock = false,
            showWeather = false,
            photoInfo = PhotoInfo(placeDate = true, people = true, camera = true, description = true),
            poolMix = PoolMix.RECENT,
        )

        val on = makeViewModel(context, settings = details)
        snap("player/metadata_tablet_all_on.png") { render(on, imageLoader, exoPlayer)() }

        val off = makeViewModel(
            context,
            settings = details.copy(photoInfo = PhotoInfo.OFF),
        )
        snap("player/metadata_tablet_all_off.png") { render(off, imageLoader, exoPlayer)() }
    }

    @Test
    fun `metadata overlay compact`() {
        val imageLoader = newImageLoader()
        val exoPlayer = noopExoPlayer()
        val viewModel = makeViewModel(
            context,
            settings = AppSettings(
                displayIntervalSeconds = 3600,
                videoMix = VideoMix.OFF,
                showClock = false,
                showWeather = false,
                photoInfo = PhotoInfo(placeDate = true, people = true, camera = true, description = true),
                poolMix = PoolMix.RECENT,
            ),
        )
        snap("player/metadata_phone_compact.png") { render(viewModel, imageLoader, exoPlayer)() }
    }

    @Test
    @Config(qualifiers = "w1280dp-h800dp-160dpi")
    fun `calendar card tablet`() {
        val repository = unsplashRepository(
            listOf(
                unsplashAsset("u-landscape", "landscape-1", 1800, 1125, "2024-06-01T10:00:00Z", "Alaska", "USA"),
            ),
        )
        val viewModel = makeViewModel(
            context,
            repository,
            settings = AppSettings(
                displayIntervalSeconds = 3600,
                videoMix = VideoMix.OFF,
                showClock = true,
                showWeather = true,
                photoInfo = PhotoInfo.MINIMAL,
                poolMix = PoolMix.RECENT,
                showCalendar = true,
                calendarMaxEvents = 4,
            ),
            calendarEvents = calendarDemoEvents(),
        )
        snap("player/calendar_tablet.png") {
            render(viewModel, newImageLoader(), noopExoPlayer())()
        }
    }

    @Test
    fun `calendar card phone`() {
        val viewModel = makeViewModel(
            context,
            settings = AppSettings(
                displayIntervalSeconds = 3600,
                videoMix = VideoMix.OFF,
                showClock = true,
                showWeather = false,
                photoInfo = PhotoInfo.OFF,
                poolMix = PoolMix.RECENT,
                showCalendar = true,
                calendarMaxEvents = 4,
            ),
            calendarEvents = calendarDemoEvents(),
        )
        snap("player/calendar_phone.png") {
            render(viewModel, newImageLoader(), noopExoPlayer())()
        }
    }

    /** Datum passend zur festen [LocalClock] der Screenshots, nicht relativ zur Laufzeit. */
    private fun calendarDemoEvents(): List<CalendarEvent> {
        val base = Instant.parse("2024-11-21T00:00:00Z")
        return listOf(
            CalendarEvent(
                id = 1L,
                title = "Reinigung",
                start = base,
                end = base.plus(java.time.Duration.ofDays(1)),
                allDay = true,
            ),
            CalendarEvent(
                id = 2L,
                title = "Zahnarzt",
                start = Instant.parse("2024-11-21T11:15:00Z"),
                end = Instant.parse("2024-11-21T12:00:00Z"),
                allDay = false,
            ),
            CalendarEvent(
                id = 3L,
                title = "Abendessen mit Anna",
                start = Instant.parse("2024-11-21T18:00:00Z"),
                end = Instant.parse("2024-11-21T20:00:00Z"),
                allDay = false,
            ),
            CalendarEvent(
                id = 4L,
                title = "Konzert",
                start = Instant.parse("2024-11-23T19:30:00Z"),
                end = Instant.parse("2024-11-23T22:00:00Z"),
                allDay = false,
            ),
            CalendarEvent(
                id = 5L,
                title = "Wanderung",
                start = Instant.parse("2024-11-27T08:00:00Z"),
                end = Instant.parse("2024-11-27T12:00:00Z"),
                allDay = false,
            ),
        )
    }

    @Test
    fun `sleep overlay`() {
        val now = LocalTime.now()
        val minute = now.hour * 60 + now.minute
        val viewModel = makeViewModel(
            context,
            settings = AppSettings(
                displayIntervalSeconds = 3600,
                videoMix = VideoMix.OFF,
                showClock = false,
                showWeather = false,
                poolMix = PoolMix.RECENT,
                sleepWindowEnabled = true,
                sleepStartMinute = (minute - 5 + 24 * 60) % (24 * 60),
                sleepEndMinute = (minute + 5) % (24 * 60),
            ),
        )
        snap("player/sleep_overlay.png") {
            render(viewModel, newImageLoader(), noopExoPlayer())()
        }
    }

    /** Status cards: feed errors and the empty feed — the black-screen states. */
    @Test
    fun `status panels`() {
        val imageLoader = newImageLoader()
        val exoPlayer = noopExoPlayer()

        val offline = makeViewModel(context, repository = failingRepository(AppError.NoNetwork))
        val offlineRender = render(offline, imageLoader, exoPlayer)
        snap("player/status_00_no_network.png") { offlineRender() }

        val unauthorized = makeViewModel(context, repository = failingRepository(AppError.Unauthorized))
        val unauthorizedRender = render(unauthorized, imageLoader, exoPlayer)
        snap("player/status_01_unauthorized.png") { unauthorizedRender() }

        val empty = makeViewModel(context, repository = emptyRepository())
        val emptyRender = render(empty, imageLoader, exoPlayer)
        snap("player/status_02_no_media.png") { emptyRender() }
    }

    private fun unsplashAsset(
        id: String,
        name: String,
        width: Int,
        height: Int,
        takenAt: String,
        city: String,
        country: String,
    ): MediaAsset {
        val url = requireNotNull(this::class.java.getResource("/unsplash/$name.jpg")).toURI().toString()
        return MediaAsset(
            id = id,
            kind = app.atrium.core.model.MediaKind.IMAGE,
            width = width,
            height = height,
            takenAt = takenAt,
            isFavorite = false,
            city = city,
            country = country,
            latitude = null,
            longitude = null,
            thumbnailUrl = url,
            originalUrl = url,
            videoUrl = null,
        )
    }

    private fun unsplashRepository(assets: List<MediaAsset>): ImmichRepository =
        object : ImmichRepository by FakeImmichRepository(context) {
            override suspend fun searchAssets(query: AssetQuery) = AssetPage(assets, null)
            override suspend fun memories(types: Set<MemoryKind>): List<MediaAsset> = emptyList()
            override suspend fun facesFor(assetId: String) = emptyList<app.atrium.core.model.FaceBox>()
        }

    private fun failingRepository(error: AppError): ImmichRepository =
        object : ImmichRepository by FakeImmichRepository(context) {
            override suspend fun searchAssets(query: AssetQuery): AssetPage = throw error
        }

    private fun emptyRepository(): ImmichRepository =
        object : ImmichRepository by FakeImmichRepository(context) {
            override suspend fun searchAssets(query: AssetQuery): AssetPage = AssetPage(emptyList(), null)
            override suspend fun memories(types: Set<MemoryKind>): List<MediaAsset> = emptyList()
        }

    /** Copies the demo drawables into cacheDir and rewrites URIs to file://. */
    private fun FakeImmichRepository.withFileUrls(context: Context): ImmichRepository {
        val delegate = this
        val dir = File(context.cacheDir, "demo-photos").apply { mkdirs() }
        fun mapUrl(url: String): String {
            val id = Uri.parse(url).lastPathSegment?.toIntOrNull() ?: return url
            if (id == 0) return url
            val f = File(dir, "$id.jpg")
            if (!f.exists()) {
                context.resources.openRawResource(id).use { input -> f.outputStream().use { input.copyTo(it) } }
            }
            return f.toURI().toString()
        }
        return object : ImmichRepository by delegate {
            override suspend fun searchAssets(query: AssetQuery) =
                delegate.searchAssets(query).let { page ->
                    page.copy(items = page.items.map {
                        it.copy(thumbnailUrl = mapUrl(it.thumbnailUrl), originalUrl = mapUrl(it.originalUrl))
                    })
                }

            override suspend fun memories(types: Set<MemoryKind>) =
                delegate.memories(types).map {
                    it.copy(thumbnailUrl = mapUrl(it.thumbnailUrl), originalUrl = mapUrl(it.originalUrl))
                }
        }
    }
}

private object NoHistory : ShowHistoryRepository {
    override suspend fun recentAssets(): Set<String> = emptySet()
    override suspend fun recordShown(assetIds: Collection<String>) = Unit
}
