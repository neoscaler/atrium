package app.atrium.demo

import app.atrium.core.common.AppDispatchers
import app.atrium.core.designsystem.AtriumTheme
import app.atrium.core.input.DisplayInput
import app.atrium.core.model.AppSettings
import app.atrium.core.model.WeatherNow
import app.atrium.domain.AppSettingsRepository
import app.atrium.domain.WeatherRepository
import app.atrium.feature.player.AssetFeed
import app.atrium.feature.player.PlayerScreen
import app.atrium.feature.player.PlayerViewModel
import android.content.Context
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.media3.exoplayer.ExoPlayer
import app.atrium.core.model.AssetQuery
import app.atrium.domain.ImmichRepository
import app.cash.paparazzi.Paparazzi
import coil3.ImageLoader
import java.io.File
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Rule
import org.junit.Test

/**
 * Headless UI-Screenshots des Players mit Demo-Daten (kein Emulator, kein Immich) via Paparazzi.
 * Ausführen:  ./gradlew :app:recordPaparazziDebug   → PNGs in app/src/test/snapshots/
 *             ./gradlew :app:testPaparazziDebug     → vergleicht gegen die Goldens (CI-geeignet)
 */
class PlayerScreenshotTest {

    @get:Rule
    val paparazzi = Paparazzi()

    @Test
    fun `generiert Screenshots der Demo-Assets inkl Controls`() {
        val context = paparazzi.context
        val imageLoader = ImageLoader.Builder(context).build()
        // ExoPlayer.Builder crasht under Robolectric (registerDeviceIdChangeListener);
        // demo assets are images only, so a no-op proxy is enough.
        val exoPlayer = java.lang.reflect.Proxy.newProxyInstance(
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
        val dispatchers = AppDispatchers()
        // Coil lädt android.resource:// unter Robolectric nicht zuverlässig — auf file:// umbiegen
        val fake = FakeImmichRepository().withFileUrls(context)
        val viewModel = PlayerViewModel(
            feed = AssetFeed(fake, dispatchers),
            repository = fake,
            settingsRepository = settingsRepo,
            weatherRepository = weatherRepo,
            dispatchers = dispatchers,
        )

        val render: @Composable () -> Unit = {
            AtriumTheme(darkTheme = true) {
                PlayerScreen(
                    onOpenSettings = {},
                    imageLoader = imageLoader,
                    exoPlayer = exoPlayer,
                    viewModel = viewModel,
                )
            }
        }

        paparazzi.snapshot(name = "00_warmup") { render() } // Feed + Bilder laden
        Thread.sleep(2500)

        paparazzi.snapshot(name = "01_first_asset") { render() }
        viewModel.onInput(DisplayInput.Tap)
        paparazzi.snapshot(name = "02_controls") { render() }
        viewModel.onInput(DisplayInput.Tap)

        repeat(5) { i ->
            viewModel.advance()
            Thread.sleep(800)
            paparazzi.snapshot(name = "asset_${i + 2}") { render() }
        }
    }

    /** Kopiert die Demo-Drawables ins cacheDir und rewritet die URIs auf file://. */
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

            override suspend fun memoriesOnThisDay() =
                delegate.memoriesOnThisDay().map {
                    it.copy(thumbnailUrl = mapUrl(it.thumbnailUrl), originalUrl = mapUrl(it.originalUrl))
                }
        }
    }
}
