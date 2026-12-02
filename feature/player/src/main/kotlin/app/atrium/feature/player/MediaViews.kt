package app.atrium.feature.player

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import app.atrium.core.common.AppLogger
import app.atrium.core.model.FaceBox
import app.atrium.core.model.MediaAsset
import app.atrium.core.ui.SmartCrop
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.composables.icons.lucide.R as LucideR

/**
 * Bild mit Cover-Crop + Gesichts-Smart-Crop + optionalem Ken-Burns-Zoom.
 */
@Composable
fun AssetImage(
    asset: MediaAsset,
    faces: List<FaceBox>,
    kenBurnsEnabled: Boolean,
    crossfadeEnabled: Boolean,
    intervalSeconds: Int,
    imageLoader: coil3.ImageLoader,
    modifier: Modifier = Modifier,
) {
    var containerSize by remember(asset.id) { mutableStateOf(IntSize.Zero) }
    var loadError by remember(asset.id) { mutableStateOf(false) }
    val context = LocalContext.current
    val density = LocalDensity.current

    val faceOffset = remember(asset.id, faces, containerSize) {
        if (containerSize == IntSize.Zero) {
            0f to 0f
        } else {
            SmartCrop.faceOffset(
                containerWidth = containerSize.width.toFloat(),
                containerHeight = containerSize.height.toFloat(),
                imageWidth = asset.width,
                imageHeight = asset.height,
                faces = faces,
            )
        }
    }

    // Fortschritt 0..1 über das Anzeige-Intervall. Animatable statt animateFloatAsState,
    // sonst startet der Zoom beim ersten Compose direkt auf dem Endwert.
    val kenBurnsProgress = remember(asset.id) { Animatable(0f) }
    LaunchedEffect(asset.id, kenBurnsEnabled, intervalSeconds) {
        if (kenBurnsEnabled) {
            kenBurnsProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = (intervalSeconds * 1000).coerceAtLeast(3_000),
                    easing = LinearEasing,
                ),
            )
        } else {
            kenBurnsProgress.snapTo(0f)
        }
    }

    Box(modifier = modifier.onGloballyPositioned { containerSize = it.size }) {
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(asset.thumbnailUrl)
                .apply {
                    if (containerSize != IntSize.Zero) {
                        size(containerSize.width, containerSize.height)
                    }
                    if (crossfadeEnabled) crossfade(true)
                }
                .build(),
            contentDescription = null,
            imageLoader = imageLoader,
            placeholder = painterResource(LucideR.drawable.lucide_ic_image),
            contentScale = ContentScale.Crop,
            onError = { result ->
                loadError = true
                AppLogger.e("Player", "image load failed: ${asset.thumbnailUrl}", result.result.throwable)
            },
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    // Zoom 1.08 -> 1.25 + Pan. Gesamt-Translation (faceOffset + Pan) wird auf
                    // den durch die Skala verfügbaren Rand geklemmt — faceOffset rechnet mit
                    // Skala 1 und kann sonst zusammen mit dem Pan eine schwarze Kante erzeugen
                    val progress = kenBurnsProgress.value
                    val scale = 1.08f + 0.17f * progress
                    val maxShiftX = (scale - 1f) / 2f * containerSize.width
                    val maxShiftY = (scale - 1f) / 2f * containerSize.height
                    scaleX = scale
                    scaleY = scale
                    translationX = (faceOffset.first + (progress - 0.5f) * 0.05f * containerSize.width)
                        .coerceIn(-maxShiftX, maxShiftX)
                    translationY = (faceOffset.second + (progress - 0.5f) * 0.05f * containerSize.height)
                        .coerceIn(-maxShiftY, maxShiftY)
                },
        )
        if (loadError) {
            Text(
                text = stringResource(R.string.error_image_load),
                color = Color.White,
                modifier = Modifier.align(Alignment.Center).padding(24.dp),
            )
        }
    }
}

/**
 * Video via the single, reused ExoPlayer instance.
 * Plays to the end, then reports onEnded (player advances to the next asset).
 */
@Composable
fun AssetVideo(
    asset: MediaAsset,
    exoPlayer: ExoPlayer,
    onEnded: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var loadError by remember(asset.id) { mutableStateOf(false) }
    Box(modifier = modifier.fillMaxSize()) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                PlayerView(ctx).apply {
                    useController = false
                    // Vollflächig ohne Verzerrung: ZOOM füllt den Screen und cropped statt zu letterboxen
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                }
            },
            update = { it.player = exoPlayer },
        )
        if (loadError) {
            Text(
                text = stringResource(R.string.error_video_load),
                color = Color.White,
                modifier = Modifier.align(Alignment.Center).padding(24.dp),
            )
        }
    }
    LaunchedEffect(asset.id, asset.videoUrl) {
        val url = asset.videoUrl ?: return@LaunchedEffect
        exoPlayer.setMediaItem(MediaItem.fromUri(url))
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
        exoPlayer.play()
    }
    DisposableEffect(asset.id) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED) onEnded()
            }
            override fun onPlayerError(error: PlaybackException) {
                loadError = true
                AppLogger.e("Player", "video playback failed: ${asset.videoUrl} -> ${error.errorCodeName}", error)
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
            exoPlayer.stop()
            exoPlayer.clearMediaItems()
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
        model = ImageRequest.Builder(context).data(asset.thumbnailUrl).build(),
        contentDescription = null,
        imageLoader = imageLoader,
        contentScale = ContentScale.Crop,
        onError = { result ->
            AppLogger.e("Player", "blurred background failed: ${asset.thumbnailUrl}", result.result.throwable)
        },
        modifier = modifier
            .fillMaxSize()
            .blur(32.dp)
            .graphicsLayer { scaleX = 1.2f; scaleY = 1.2f },
    )
}
