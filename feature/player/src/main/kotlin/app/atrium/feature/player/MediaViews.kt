package app.atrium.feature.player

import android.os.SystemClock
import androidx.annotation.OptIn
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.compose.ContentFrame
import app.atrium.core.common.AppLogger
import app.atrium.core.model.FaceBox
import app.atrium.core.model.MediaAsset
import app.atrium.core.ui.KenBurns
import app.atrium.core.ui.KenBurnsMove
import app.atrium.core.ui.SmartCrop
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.composables.icons.lucide.R as LucideR
import kotlinx.coroutines.delay

/** Subtle fade-in when Coil delivers the bitmap (AsyncImage has none built in). */
private const val LOAD_FADE_MS = 300

/** Blur hides all detail: decode small instead of the full preview. */
private const val BLUR_SIZE_PX = 256

/** Front-loaded ease-out: the move reads immediately and settles gently into its hold. */
private val KenBurnsEasing = CubicBezierEasing(0.18f, 0f, 0.25f, 1f)

/**
 * Deterministic move plus its 0..1 progress for one asset. Shared by every
 * layout that animates a cover crop.
 */
@Composable
internal fun rememberKenBurns(
    assetId: String,
    enabled: Boolean,
    intervalSeconds: Int,
): Pair<KenBurnsMove, Animatable<Float, AnimationVector1D>> {
    val move = remember(assetId) { KenBurns.move(assetId.hashCode()) }
    val progress = remember(assetId) { Animatable(0f) }
    LaunchedEffect(assetId, enabled, intervalSeconds) {
        if (enabled) {
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = KenBurns.durationMillis(intervalSeconds).toInt(),
                    easing = KenBurnsEasing,
                ),
            )
        } else {
            progress.snapTo(0f)
        }
    }
    return move to progress
}

/**
 * Zoom plus pan on one layer. A null [move] leaves the frame untouched, so the
 * disabled toggle is a plain cover crop. Translation stays inside the overflow
 * created by the scale (see [KenBurns.MAX_PAN]); no edge can show.
 */
internal fun Modifier.kenBurns(
    move: KenBurnsMove?,
    progress: Animatable<Float, AnimationVector1D>,
): Modifier = graphicsLayer {
    val framing = move?.let { KenBurns.framing(it, progress.value) }
    val scale = framing?.scale ?: 1f
    scaleX = scale
    scaleY = scale
    translationX = (framing?.panX ?: 0f) * size.width
    translationY = (framing?.panY ?: 0f) * size.height
}

/**
 * Bild mit Cover-Crop + Gesichts-Smart-Crop + optionalem Ken-Burns-Zoom.
 */
@Composable
fun AssetImage(
    asset: MediaAsset,
    faces: List<FaceBox>,
    kenBurnsEnabled: Boolean,
    intervalSeconds: Int,
    imageLoader: coil3.ImageLoader,
    requestSize: IntSize,
    modifier: Modifier = Modifier,
) {
    var containerSize by remember(asset.id) { mutableStateOf(IntSize.Zero) }
    // Actual pixels delivered by Coil: the metadata ratio can differ (EXIF
    // rotation / server-side thumbnails) and would crop to the wrong window.
    var imageSize by remember(asset.id) { mutableStateOf(IntSize.Zero) }
    var loadError by remember(asset.id) { mutableStateOf(false) }
    val context = LocalContext.current
    val density = LocalDensity.current

    // Deterministic per asset id: each photo gets its own push, pull or drift and
    // restarts from the same framing on recomposition.
    val (kenBurnsMove, kenBurnsProgress) = rememberKenBurns(
        assetId = asset.id,
        enabled = kenBurnsEnabled,
        intervalSeconds = intervalSeconds,
    )

    // Crop window from the largest face; alignment instead of translation so the
    // image is cropped inside itself and can never expose an edge.
    val cropAlignment = SmartCrop.cropAlignment(
        containerWidth = containerSize.width.toFloat(),
        containerHeight = containerSize.height.toFloat(),
        imageWidth = imageSize.width.takeIf { it > 0 } ?: asset.width,
        imageHeight = imageSize.height.takeIf { it > 0 } ?: asset.height,
        faces = faces,
    )

    Box(modifier = modifier.onGloballyPositioned { containerSize = it.size }) {
        AsyncImage(
            // crossfade(300): gentle fade-in when Coil actually loads the bitmap.
            // Memory-cache hits (the preloaded neighbors) skip the fade and appear
            // instantly, so it never doubles up with the asset transition.
            model = ImageRequest.Builder(context)
                .data(asset.thumbnailUrl)
                .crossfade(LOAD_FADE_MS)
                .apply {
                    // Größe beim ersten Compose festlegen (identisch zum Preload), nicht
                    // erst nach dem ersten Layout: ein ORIGINAL-Request wäre ein Cache-Miss.
                    if (requestSize.width > 0 && requestSize.height > 0) {
                        size(requestSize.width, requestSize.height)
                    }
                }
                .build(),
            contentDescription = null,
            imageLoader = imageLoader,
            contentScale = ContentScale.Crop,
            alignment = BiasAlignment(cropAlignment.first, cropAlignment.second),
            onSuccess = { result ->
                val image = result.result.image
                imageSize = IntSize(image.width, image.height)
            },
            onError = { result ->
                loadError = true
                AppLogger.e("Player", "image load failed: ${asset.thumbnailUrl}", result.result.throwable)
            },
            modifier = Modifier
                .fillMaxSize()
                .kenBurns(
                    move = kenBurnsMove.takeIf { kenBurnsEnabled },
                    progress = kenBurnsProgress,
                ),
        )
        if (loadError) {
            AssetSkipChip(
                icon = LucideR.drawable.lucide_ic_image_off,
                text = stringResource(R.string.player_asset_image_failed),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 96.dp),
            )
        }
    }
}

/**
 * Video via the single, reused ExoPlayer instance.
 * Plays to the end, then reports onEnded. A playback error reports onSkipped
 * immediately: a broken video must never stall the slideshow.
 */
@OptIn(UnstableApi::class)
@Composable
fun AssetVideo(
    asset: MediaAsset,
    exoPlayer: ExoPlayer,
    onEnded: () -> Unit,
    onSkipped: () -> Unit,
    paused: Boolean = false,
    modifier: Modifier = Modifier,
) {
    var loadError by remember(asset.id) { mutableStateOf(false) }
    Box(modifier = modifier.fillMaxSize()) {
        ContentFrame(
            player = exoPlayer,
            // Vollflächig ohne Verzerrung: Crop füllt den Screen und schneidet statt zu letterboxen
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        if (loadError) {
            AssetSkipChip(
                icon = LucideR.drawable.lucide_ic_video_off,
                text = stringResource(R.string.player_asset_video_failed),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 96.dp),
            )
        }
    }
    // One effect for listener and playback: the listener must be registered before
    // prepare, otherwise a fast failure would not reach it.
    DisposableEffect(asset.id, asset.videoUrl) {
        val url = asset.videoUrl
        if (url == null) {
            onDispose { }
        } else {
            val listener = object : Player.Listener {
                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (playbackState == Player.STATE_ENDED) onEnded()
                }
                override fun onPlayerError(error: PlaybackException) {
                    loadError = true
                    AppLogger.e("Player", "video playback failed: $url -> ${error.errorCodeName}", error)
                    onSkipped()
                }
            }
            exoPlayer.addListener(listener)
            exoPlayer.setMediaItem(MediaItem.fromUri(url))
            exoPlayer.prepare()
            exoPlayer.playWhenReady = true
            onDispose {
                exoPlayer.removeListener(listener)
                // Only clear while this asset is still loaded: during the slide
                // transition the outgoing video must not stop the one the next
                // slide just prepared.
                val loaded = exoPlayer.currentMediaItem?.localConfiguration?.uri?.toString()
                if (loaded == url) {
                    exoPlayer.stop()
                    exoPlayer.clearMediaItems()
                }
            }
        }
    }
    // Nachtmodus hält das Video an, statt es hinter dem schwarzen Overlay weiterzudekodieren.
    LaunchedEffect(paused) {
        if (paused) exoPlayer.pause() else exoPlayer.play()
    }
    val stallWatchdog = remember(asset.id) { VideoStallWatchdog() }
    LaunchedEffect(asset.id, paused, exoPlayer) {
        if (paused) return@LaunchedEffect
        stallWatchdog.reset(SystemClock.elapsedRealtime())
        while (true) {
            delay(VIDEO_WATCHDOG_POLL_MS)
            val now = SystemClock.elapsedRealtime()
            if (stallWatchdog.onSample(exoPlayer.currentPosition, now)) {
                loadError = true
                AppLogger.e("Player", "video stalled: ${asset.videoUrl}")
                onSkipped()
                break
            }
        }
    }
}

/** Blurred background fill for portrait images. */
@Composable
fun BlurredBackground(
    asset: MediaAsset,
    imageLoader: coil3.ImageLoader,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    AsyncImage(
        model = ImageRequest.Builder(context)
            .data(asset.thumbnailUrl)
            .size(BLUR_SIZE_PX, BLUR_SIZE_PX)
            .crossfade(LOAD_FADE_MS)
            .build(),
        contentDescription = null,
        imageLoader = imageLoader,
        contentScale = ContentScale.Crop,
        onError = { result ->
            AppLogger.e("Player", "blurred background failed: ${asset.thumbnailUrl}", result.result.throwable)
        },
        modifier = modifier
            .fillMaxSize()
            .blur(32.dp)
            .graphicsLayer {
                // Scale 1.2 covers the transparent fringe the blur samples beyond
                // the image edges. The layer is static, so the blur is rasterized
                // once and then cached — no per-frame cost for 24/7.
                scaleX = 1.2f
                scaleY = 1.2f
            },
    )
}
