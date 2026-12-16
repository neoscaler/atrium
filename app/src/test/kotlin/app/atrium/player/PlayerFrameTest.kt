package app.atrium.player

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.media3.exoplayer.ExoPlayer
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.atrium.core.common.AppDispatchers
import app.atrium.core.designsystem.AtriumTheme
import app.atrium.core.model.AppSettings
import app.atrium.core.model.AssetPage
import app.atrium.core.model.AssetQuery
import app.atrium.core.model.CalendarEvent
import app.atrium.core.model.CalendarRef
import app.atrium.core.model.FaceBox
import app.atrium.core.model.MediaAsset
import app.atrium.core.model.MediaKind
import app.atrium.core.model.PoolMix
import app.atrium.core.model.VideoMix
import app.atrium.core.model.WeatherNow
import app.atrium.demo.FakeImmichRepository
import app.atrium.domain.AppSettingsRepository
import app.atrium.domain.CalendarRepository
import app.atrium.domain.ImmichRepository
import app.atrium.domain.LocationRepository
import app.atrium.domain.ShowHistoryRepository
import app.atrium.domain.WeatherRepository
import app.atrium.feature.player.AssetFeed
import app.atrium.feature.player.PlayerScreen
import app.atrium.feature.player.PlayerViewModel
import coil3.ImageLoader
import coil3.request.ImageRequest
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import java.util.zip.CRC32
import java.util.zip.DeflaterOutputStream
import javax.imageio.ImageIO
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Proves the player never letterboxes and never splits a portrait screen:
 * tablet frames are rendered headless and their pixels checked. Frames land in
 * app/build/reports/player-frames/ for eyeballing.
 *
 * Every asset is preloaded into Coil's memory cache at the exact sizes the
 * player requests, so the rendered frame never races an in-flight decode.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w1280dp-h800dp-xhdpi")
class PlayerFrameTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Before
    fun freezeClock() {
        // Ken Burns animates at the start of every slide; a live clock would never settle.
        composeRule.mainClock.autoAdvance = false
    }

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val frames = ConcurrentHashMap<String, BufferedImage>()
    private val dir = File("build/reports/player-frames").apply { mkdirs() }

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

    private fun render(content: @Composable () -> Unit): @Composable () -> Unit = {
        AtriumTheme(darkTheme = true) { content() }
    }

    /** Solid color asset: any black band in the frame is unmistakable. */
    private fun solidAsset(width: Int, height: Int, rgb: Int, id: String): MediaAsset {
        val dir = File("build/tmp/player-frames").apply { mkdirs() }
        val file = File(dir, "$id.png")
        writeSolidPng(file, width, height, rgb)
        return MediaAsset(
            id = id,
            kind = MediaKind.IMAGE,
            width = width,
            height = height,
            takenAt = "2024-11-21T10:00:00.000Z",
            isFavorite = false,
            city = "Bad Vilbel",
            country = "Germany",
            latitude = null,
            longitude = null,
            thumbnailUrl = file.toURI().toString(),
            originalUrl = file.toURI().toString(),
            videoUrl = null,
        )
    }

    /** Hand-encoded solid PNG: the fixture must not depend on an image codec. */
    private fun writeSolidPng(file: File, width: Int, height: Int, rgb: Int) {
        val r = (rgb shr 16) and 0xFF
        val g = (rgb shr 8) and 0xFF
        val b = rgb and 0xFF
        val raw = ByteArray((width * 3 + 1) * height)
        var i = 0
        repeat(height) {
            raw[i++] = 0
            repeat(width) {
                raw[i++] = r.toByte()
                raw[i++] = g.toByte()
                raw[i++] = b.toByte()
            }
        }
        val idat = ByteArrayOutputStream().also { out ->
            DeflaterOutputStream(out).use { it.write(raw) }
        }.toByteArray()
        val ihdr = ByteArrayOutputStream().also { out ->
            DataOutputStream(out).apply {
                writeInt(width)
                writeInt(height)
                write(byteArrayOf(8, 2, 0, 0, 0))
            }
        }.toByteArray()
        file.outputStream().use { out ->
            out.write(byteArrayOf(0x89.toByte(), 0x50.toByte(), 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A))
            out.write(pngChunk("IHDR", ihdr))
            out.write(pngChunk("IDAT", idat))
            out.write(pngChunk("IEND", ByteArray(0)))
        }
    }

    private fun pngChunk(type: String, data: ByteArray): ByteArray {
        val out = ByteArrayOutputStream()
        DataOutputStream(out).apply {
            writeInt(data.size)
            write(type.toByteArray(Charsets.US_ASCII))
            write(data)
            writeInt(CRC32().apply { update(type.toByteArray(Charsets.US_ASCII)); update(data) }.value.toInt())
        }
        return out.toByteArray()
    }

    private fun Bitmap.toBufferedImage(): BufferedImage {
        val image = BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB)
        val pixels = IntArray(width * height)
        getPixels(pixels, 0, width, 0, 0, width, height)
        image.setRGB(0, 0, width, height, pixels, 0, width)
        return image
    }

    private fun renderAssets(
        name: String,
        assets: List<MediaAsset>,
        faces: List<FaceBox> = emptyList(),
    ): String {
        val imageLoader = ImageLoader.Builder(context)
            // Headless heap is small; the default 25 % evicts the no-size request the
            // blurred background uses before the frame is rendered.
            .memoryCache {
                coil3.memory.MemoryCache.Builder()
                    .maxSizePercent(context, 0.8)
                    .build()
            }
            .build()

        // Exact request sizes PlayerScreen uses, in both orientations: full window,
        // paired cell (window minus the 2 dp seam, split in two).
        val metrics = context.resources.displayMetrics
        val gapPx = (2 * metrics.density).roundToInt()
        val cellWidth = (metrics.widthPixels - gapPx) / 2
        val cellHeight = (metrics.heightPixels - gapPx) / 2
        val sizes = listOf(
            metrics.widthPixels to metrics.heightPixels,
            metrics.heightPixels to metrics.widthPixels,
            cellWidth to metrics.heightPixels,
            cellHeight to metrics.widthPixels,
        )
        runBlocking {
            assets.forEach { asset ->
                sizes.forEach { (w, h) ->
                    imageLoader.execute(
                        ImageRequest.Builder(context).data(asset.thumbnailUrl).size(w, h).build(),
                    )
                }
            }
            // Last pass: the blurred background requests the asset without a size.
            // Run it after the sized decodes so it is not the first cache eviction.
            assets.forEach { asset ->
                imageLoader.execute(ImageRequest.Builder(context).data(asset.thumbnailUrl).build())
            }
        }

        val repository = object : ImmichRepository by FakeImmichRepository(context) {
            override suspend fun searchAssets(query: AssetQuery) = AssetPage(assets, null)
            override suspend fun facesFor(assetId: String) = faces
        }
        val settingsFlow = MutableStateFlow(
            AppSettings(
                displayIntervalSeconds = 3600,
                videoMix = VideoMix.OFF,
                memoryTypes = emptySet(),
                poolMix = PoolMix.RECENT,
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
                Result.success(48.1372 to 11.5756)
        }
        val calendarRepo = object : CalendarRepository {
            override suspend fun calendars(): List<CalendarRef> = emptyList()
            override suspend fun upcoming(
                from: java.time.Instant,
                to: java.time.Instant,
                calendarIds: Set<Long>,
            ): Result<List<CalendarEvent>> = Result.success(emptyList())
        }
        val dispatchers = AppDispatchers()
        val viewModel = PlayerViewModel(
            feed = AssetFeed(repository, dispatchers, NoHistory),
            repository = repository,
            settingsRepository = settingsRepo,
            weatherRepository = weatherRepo,
            locationRepository = locationRepo,
            calendarRepository = calendarRepo,
            dispatchers = dispatchers,
        )
        val content = render {
            PlayerScreen(
                onOpenSettings = {},
                imageLoader = imageLoader,
                exoPlayer = noopExoPlayer(),
                viewModel = viewModel,
            )
        }
        composeRule.setContent { content() }
        // First idle starts the async loads, the sleep plus a looper tick lets
        // Coil's fade finish, the second idle paints the settled frame.
        composeRule.waitForIdle()
        Thread.sleep(1_500)
        org.robolectric.shadows.ShadowLooper.idleMainLooper(1, java.util.concurrent.TimeUnit.SECONDS)
        composeRule.waitForIdle()
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.waitForIdle()

        val bitmap = composeRule.onRoot().captureToImage().asAndroidBitmap()
        val image = bitmap.toBufferedImage()
        frames[name] = image
        ImageIO.write(image, "png", File(dir, "$name.png"))
        bitmap.recycle()
        return name
    }

    private fun frame(name: String): BufferedImage =
        requireNotNull(frames[name]) { "no frame captured for $name" }

    private fun assertNoBlackBands(name: String) {
        val image = frame(name)
        val w = image.width
        val h = image.height
        val band = (h * 0.04).toInt().coerceAtLeast(2)
        val side = (w * 0.04).toInt().coerceAtLeast(2)

        fun blackFraction(x0: Int, y0: Int, x1: Int, y1: Int): Double {
            var black = 0
            var total = 0
            for (y in y0 until y1) {
                for (x in x0 until x1) {
                    val rgb = image.getRGB(x, y)
                    val max = maxOf((rgb shr 16) and 0xFF, (rgb shr 8) and 0xFF, rgb and 0xFF)
                    if (max < 12) black++
                    total++
                }
            }
            return black.toDouble() / total
        }

        val bands = mapOf(
            "top" to blackFraction(0, 0, w, band),
            "bottom" to blackFraction(0, h - band, w, h),
            "left" to blackFraction(0, 0, side, h),
            "right" to blackFraction(w - side, 0, w, h),
        )
        bands.forEach { (edge, fraction) ->
            val percent = "%.1f".format(fraction * 100)
            assertTrue("$name: black band at $edge edge ($percent% black pixels)", fraction < 0.01)
        }
    }

    /** A portrait screen must show one asset, not two tiles side by side. */
    private fun assertSingleImage(name: String) {
        val image = frame(name)
        val midY = image.height / 2
        fun sample(x: Int): IntArray {
            val rgb = image.getRGB(x, midY)
            return intArrayOf((rgb shr 16) and 0xFF, (rgb shr 8) and 0xFF, rgb and 0xFF)
        }
        val left = sample((image.width * 0.2f).toInt())
        val right = sample((image.width * 0.8f).toInt())
        val distance = abs(left[0] - right[0]) + abs(left[1] - right[1]) + abs(left[2] - right[2])
        assertTrue(
            "$name: frame is split into two tiles (left rgb ${left.toList()}, right rgb ${right.toList()})",
            distance < 40,
        )
    }

    /** A landscape screen pairs two portraits: both tiles must be painted. */
    private fun assertTwoTiles(name: String) {
        val image = frame(name)
        val midY = image.height / 2
        fun sample(fraction: Float): IntArray {
            val rgb = image.getRGB((image.width * fraction).toInt(), midY)
            return intArrayOf((rgb shr 16) and 0xFF, (rgb shr 8) and 0xFF, rgb and 0xFF)
        }
        val left = sample(0.25f)
        val right = sample(0.75f)
        val distance = abs(left[0] - right[0]) + abs(left[1] - right[1]) + abs(left[2] - right[2])
        assertTrue(
            "$name: expected two different portrait tiles (left rgb ${left.toList()}, right rgb ${right.toList()})",
            distance > 60,
        )
    }

    @Test
    @Config(qualifiers = "w800dp-h1280dp-xhdpi")
    fun `tablet portrait shows one portrait photo without black bands`() {
        val name = renderAssets(
            "tablet_portrait_photo",
            assets = listOf(
                solidAsset(900, 1600, 0xCC2222, "portrait_photo"),
                solidAsset(900, 1600, 0x2244CC, "portrait_neighbor"),
            ),
        )
        assertNoBlackBands(name)
        assertSingleImage(name)
    }

    @Test
    @Config(qualifiers = "w800dp-h1280dp-xhdpi")
    fun `tablet portrait shows one landscape photo without black bands`() {
        val name = renderAssets(
            "tablet_portrait_screen_landscape_photo",
            assets = listOf(
                solidAsset(1600, 900, 0x22AA44, "landscape_photo"),
                solidAsset(1600, 900, 0xCCAA22, "landscape_neighbor"),
            ),
        )
        assertNoBlackBands(name)
        assertSingleImage(name)
    }

    @Test
    fun `tablet landscape fills the screen with a landscape photo`() {
        val name = renderAssets(
            "tablet_landscape_photo",
            assets = listOf(solidAsset(1600, 900, 0x2244CC, "landscape_photo_landscape_screen")),
        )
        assertNoBlackBands(name)
    }

    @Test
    fun `tablet landscape pairs a portrait photo without black bands`() {
        val name = renderAssets(
            "tablet_landscape_screen_portrait_photo",
            assets = listOf(
                solidAsset(900, 1600, 0xCC22CC, "portrait_photo_landscape_screen"),
                solidAsset(900, 1600, 0x22CC88, "portrait_neighbor_landscape_screen"),
            ),
        )
        assertNoBlackBands(name)
        assertTwoTiles(name)
    }

    @Test
    fun `tablet landscape never pairs a landscape photo with a portrait`() {
        val name = renderAssets(
            "tablet_landscape_screen_portrait_next_to_landscape",
            assets = listOf(
                solidAsset(900, 1600, 0xCC22CC, "solo_portrait_landscape_screen"),
                solidAsset(1600, 900, 0x22CC88, "landscape_after_portrait"),
            ),
        )
        assertNoBlackBands(name)
        assertSingleImage(name)
    }

    @Test
    fun `face at the edge is cropped, not translated into a black band`() {
        val name = renderAssets(
            "landscape_photo_with_edge_face",
            assets = listOf(solidAsset(1600, 900, 0x2288CC, "face_photo")),
            faces = listOf(FaceBox(0.01f, 0.3f, 0.2f, 0.5f)),
        )
        assertNoBlackBands(name)
    }

    @Test
    fun `portrait pair with faces keeps both tiles on their edges`() {
        val name = renderAssets(
            "portrait_duo_with_faces",
            assets = listOf(
                solidAsset(900, 1600, 0xCC6622, "face_portrait"),
                solidAsset(900, 1600, 0x22CC66, "face_portrait_neighbor"),
            ),
            faces = listOf(FaceBox(0.6f, 0.8f, 0.9f, 0.98f)),
        )
        assertNoBlackBands(name)
        assertTwoTiles(name)
    }
}

private object NoHistory : ShowHistoryRepository {
    override suspend fun recentAssets(): Set<String> = emptySet()
    override suspend fun recordShown(assetIds: Collection<String>) = Unit
}
