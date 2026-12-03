package app.atrium.demo

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.media3.exoplayer.ExoPlayer
import app.atrium.core.common.AppDispatchers
import app.atrium.core.designsystem.AtriumTheme
import app.atrium.core.input.DisplayInput
import app.atrium.core.model.AppError
import app.atrium.core.model.AppSettings
import app.atrium.core.model.AssetPage
import app.atrium.core.model.AssetQuery
import app.atrium.core.model.MediaAsset
import app.atrium.core.model.MemoryKind
import app.atrium.core.model.WeatherNow
import app.atrium.domain.AppSettingsRepository
import app.atrium.domain.ImmichRepository
import app.atrium.domain.LocationRepository
import app.atrium.domain.WeatherRepository
import app.atrium.feature.player.AssetFeed
import app.atrium.feature.player.PlayerScreen
import app.atrium.feature.player.PlayerViewModel
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import coil3.ImageLoader
import com.android.resources.ScreenOrientation
import java.io.File
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Rule
import org.junit.Test

/**
 * Headless UI screenshots of the player with demo data (no emulator, no Immich) via Paparazzi.
 * Run:  ./gradlew :app:recordPaparazziDebug   → PNGs in app/src/test/snapshots/
 *       ./gradlew :app:verifyPaparazziDebug   → compares against goldens (CI-ready)
 */
class PlayerScreenshotTest {

    @get:Rule
    val paparazzi = Paparazzi()

    private fun makeViewModel(
        context: Context,
        // Coil does not load android.resource:// reliably under Robolectric — rewrite to file://
        repository: ImmichRepository = FakeImmichRepository().withFileUrls(context),
    ): PlayerViewModel {
        val settingsFlow = MutableStateFlow(
            AppSettings(
                displayIntervalSeconds = 3600,
                showClock = true,
                showWeather = true,
                showExif = true,
                showMemoryBadge = true,
            ),
        )
        val settingsRepo = object : AppSettingsRepository {
            override val settings: Flow<AppSettings> = settingsFlow
            override suspend fun update(transform: (AppSettings) -> AppSettings) {
                settingsFlow.value = transform(settingsFlow.value)
            }
        }
        val weatherRepo = object : WeatherRepository {
            override suspend fun currentWeather(latitude: Double, longitude: Double): Result<WeatherNow> =
                Result.success(WeatherNow(temperatureC = 18.5, weatherCode = 2, isDay = true))
        }
        val locationRepo = object : LocationRepository {
            override suspend fun currentLocation(): Result<Pair<Double, Double>> =
                Result.success(48.2082 to 16.3738)
        }
        val dispatchers = AppDispatchers()
        return PlayerViewModel(
            feed = AssetFeed(repository, dispatchers),
            repository = repository,
            settingsRepository = settingsRepo,
            weatherRepository = weatherRepo,
            locationRepository = locationRepo,
            dispatchers = dispatchers,
        )
    }

    private fun render(player: PlayerViewModel, imageLoader: ImageLoader, exoPlayer: ExoPlayer): @Composable () -> Unit = {
        AtriumTheme(darkTheme = true) {
            PlayerScreen(
                onOpenSettings = {},
                imageLoader = imageLoader,
                exoPlayer = exoPlayer,
                viewModel = player,
            )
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
        val context = paparazzi.context
        val imageLoader = ImageLoader.Builder(context).build()
        val viewModel = makeViewModel(context)
        val exoPlayer = noopExoPlayer()
        val render = render(viewModel, imageLoader, exoPlayer)

        paparazzi.snapshot(name = "phone_00_warmup") { render() }
        Thread.sleep(2500)

        paparazzi.snapshot(name = "phone_01_first_asset") { render() }
        viewModel.onInput(DisplayInput.Tap)
        paparazzi.snapshot(name = "phone_02_controls") { render() }
        viewModel.onInput(DisplayInput.Tap)

        repeat(5) { i ->
            viewModel.advance()
            Thread.sleep(800)
            paparazzi.snapshot(name = "phone_asset_${i + 2}") { render() }
        }
    }

    @Test
    fun `landscape wide`() {
        // PIXEL_TABLET (2560x1600) crasht den Test-JVM (native graphics SIGABRT) — PIXEL landscape reicht
        paparazzi.unsafeUpdateConfig(
            deviceConfig = DeviceConfig.PIXEL.copy(orientation = ScreenOrientation.LANDSCAPE),
        )
        val context = paparazzi.context
        val imageLoader = ImageLoader.Builder(context).build()
        val viewModel = makeViewModel(context)
        val exoPlayer = noopExoPlayer()
        val render = render(viewModel, imageLoader, exoPlayer)

        paparazzi.snapshot(name = "landscape_00_warmup") { render() }
        Thread.sleep(2500)

        paparazzi.snapshot(name = "landscape_01_first_asset") { render() }
        viewModel.onInput(DisplayInput.Tap)
        paparazzi.snapshot(name = "landscape_02_controls") { render() }
        viewModel.onInput(DisplayInput.Tap)

        // durch die Assets blättern — auch Hochkant-Assets im breiten Layout (Duo-Split)
        repeat(5) { i ->
            viewModel.advance()
            Thread.sleep(2500)
            paparazzi.snapshot(name = "landscape_asset_${i + 2}") { render() }
        }
    }

    /** Status cards: feed errors and the empty feed — the black-screen states. */
    @Test
    fun `status panels`() {
        val context = paparazzi.context
        val imageLoader = ImageLoader.Builder(context).build()
        val exoPlayer = noopExoPlayer()

        val offline = makeViewModel(context, repository = failingRepository(AppError.NoNetwork))
        val offlineRender = render(offline, imageLoader, exoPlayer)
        Thread.sleep(1_500)
        paparazzi.snapshot(name = "status_00_no_network") { offlineRender() }

        val unauthorized = makeViewModel(context, repository = failingRepository(AppError.Unauthorized))
        val unauthorizedRender = render(unauthorized, imageLoader, exoPlayer)
        Thread.sleep(1_500)
        paparazzi.snapshot(name = "status_01_unauthorized") { unauthorizedRender() }

        val empty = makeViewModel(context, repository = emptyRepository())
        val emptyRender = render(empty, imageLoader, exoPlayer)
        Thread.sleep(1_500)
        paparazzi.snapshot(name = "status_02_no_media") { emptyRender() }
    }

    private fun failingRepository(error: AppError): ImmichRepository =
        object : ImmichRepository by FakeImmichRepository() {
            override suspend fun searchAssets(query: AssetQuery): AssetPage = throw error
        }

    private fun emptyRepository(): ImmichRepository =
        object : ImmichRepository by FakeImmichRepository() {
            override suspend fun searchAssets(query: AssetQuery): AssetPage = AssetPage(emptyList(), null)
            override suspend fun memories(types: Set<MemoryKind>): List<MediaAsset> = emptyList()
        }

    /** Copies the demo drawables into cacheDir and rewrites URIs to file://. */
    private fun FakeImmichRepository.withFileUrls(context: Context): ImmichRepository {
        val delegate = this
        val dir = File(context.cacheDir, "demo-photos").apply { mkdirs() }
        fun mapUrl(url: String): String {
            val name = Uri.parse(url).lastPathSegment ?: return url
            val id = context.resources.getIdentifier(name, "drawable", context.packageName)
            if (id == 0) return url
            val f = File(dir, "$name.jpg")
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
