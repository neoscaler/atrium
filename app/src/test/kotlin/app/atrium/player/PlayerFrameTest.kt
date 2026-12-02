package app.atrium.player

import androidx.compose.runtime.Composable
import androidx.media3.exoplayer.ExoPlayer
import app.atrium.core.common.AppDispatchers
import app.atrium.core.designsystem.AtriumTheme
import app.atrium.core.model.AppSettings
import app.atrium.core.model.AssetPage
import app.atrium.core.model.AssetQuery
import app.atrium.core.model.FaceBox
import app.atrium.core.model.MediaAsset
import app.atrium.core.model.MediaKind
import app.atrium.core.model.WeatherNow
import app.atrium.demo.FakeImmichRepository
import app.atrium.domain.AppSettingsRepository
import app.atrium.domain.ImmichRepository
import app.atrium.domain.LocationRepository
import app.atrium.domain.WeatherRepository
import app.atrium.feature.player.AssetFeed
import app.atrium.feature.player.PlayerScreen
import app.atrium.feature.player.PlayerViewModel
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import app.cash.paparazzi.Snapshot
import app.cash.paparazzi.SnapshotHandler
import coil3.ImageLoader
import coil3.request.ImageRequest
import com.android.resources.ScreenOrientation
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import java.util.zip.CRC32
import java.util.zip.DeflaterOutputStream
import javax.imageio.ImageIO
import kotlin.math.abs
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * Proves the player never letterboxes and never splits a portrait screen:
 * tablet frames are rendered headless and their pixels checked. Frames land in
 * app/build/reports/player-frames/ for eyeballing.
 *
 * Decoding while layoutlib renders aborts the test JVM, so every asset is
 * preloaded into Coil's memory cache at the exact sizes the player requests.
 */
class PlayerFrameTest {

    private class FrameCapture : SnapshotHandler {
        val frames = ConcurrentHashMap<String, BufferedImage>()
        private val dir = File("build/reports/player-frames").apply { mkdirs() }

        override fun newFrameHandler(snapshot: Snapshot, frameCount: Int, fps: Int) =
            object : SnapshotHandler.FrameHandler {
                override fun handle(image: BufferedImage) {
                    val key = snapshot.name ?: "frame"
                    frames[key] = image
                    ImageIO.write(image, "png", File(dir, "$key.png"))
                }

                override fun close() = Unit
            }

        override fun close() = Unit
    }

    private val capture = FrameCapture()

    @get:Rule
    val paparazzi = Paparazzi(snapshotHandler = capture)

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

    /**
     * PNG writer without java.awt: layoutlib aborts the JVM when the test
     * creates AWT images, so the solid frames are encoded by hand.
     */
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

    private fun renderAssets(
        name: String,
        assets: List<MediaAsset>,
        faces: List<FaceBox> = emptyList(),
    ): String {
        val context = paparazzi.context
        val imageLoader = ImageLoader.Builder(context).build()

        // Exact request sizes PlayerScreen uses, in both orientations: full window,
        // half window (portrait pair). Anything not cached would decode during the
        // render and abort layoutlib.
        val device = DeviceConfig.PIXEL_TABLET
        val sizes = listOf(
            device.screenWidth to device.screenHeight,
            device.screenHeight to device.screenWidth,
            device.screenWidth / 2 to device.screenHeight,
            device.screenHeight / 2 to device.screenWidth,
        )
        runBlocking {
            assets.forEach { asset ->
                sizes.forEach { (w, h) ->
                    imageLoader.execute(
                        ImageRequest.Builder(context).data(asset.thumbnailUrl).size(w, h).build(),
                    )
                }
                imageLoader.execute(ImageRequest.Builder(context).data(asset.thumbnailUrl).build())
            }
        }

        val repository = object : ImmichRepository by FakeImmichRepository() {
            override suspend fun searchAssets(query: AssetQuery) = AssetPage(assets, null)
            override suspend fun facesFor(assetId: String) = faces
        }
        val settingsFlow = MutableStateFlow(AppSettings(displayIntervalSeconds = 3600))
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
        val dispatchers = AppDispatchers()
        val viewModel = PlayerViewModel(
            feed = AssetFeed(repository, dispatchers),
            repository = repository,
            settingsRepository = settingsRepo,
            weatherRepository = weatherRepo,
            locationRepository = locationRepo,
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
        // First pass starts the async loads, the second one renders the settled frame.
        paparazzi.snapshot(name = name) { content() }
        Thread.sleep(300)
        paparazzi.snapshot(name = name) { content() }
        return name
    }

    private fun frame(name: String): BufferedImage =
        requireNotNull(capture.frames[name]) { "no frame captured for $name" }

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

    private fun tablet(orientation: ScreenOrientation) {
        paparazzi.unsafeUpdateConfig(deviceConfig = DeviceConfig.PIXEL_TABLET.copy(orientation = orientation))
    }

    @Test
    fun `tablet portrait shows one portrait photo without black bands`() {
        tablet(ScreenOrientation.PORTRAIT)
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
    fun `tablet portrait shows one landscape photo without black bands`() {
        tablet(ScreenOrientation.PORTRAIT)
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
        tablet(ScreenOrientation.LANDSCAPE)
        val name = renderAssets(
            "tablet_landscape_photo",
            assets = listOf(solidAsset(1600, 900, 0x2244CC, "landscape_photo_landscape_screen")),
        )
        assertNoBlackBands(name)
    }

    @Test
    fun `tablet landscape pairs a portrait photo without black bands`() {
        tablet(ScreenOrientation.LANDSCAPE)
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
    fun `face at the edge is cropped, not translated into a black band`() {
        tablet(ScreenOrientation.LANDSCAPE)
        val name = renderAssets(
            "landscape_photo_with_edge_face",
            assets = listOf(solidAsset(1600, 900, 0x2288CC, "face_photo")),
            faces = listOf(FaceBox(0.01f, 0.3f, 0.2f, 0.5f)),
        )
        assertNoBlackBands(name)
    }

    @Test
    fun `portrait pair with faces keeps both tiles on their edges`() {
        tablet(ScreenOrientation.LANDSCAPE)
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
