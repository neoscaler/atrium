package app.atrium.feature.player

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import app.atrium.core.model.FaceBox
import app.atrium.core.model.MediaAsset
import app.atrium.core.ui.SmartCrop
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade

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
    modifier: Modifier = Modifier,
) {
    var containerSize by remember(asset.id) { mutableStateOf(IntSize.Zero) }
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

    val kenBurnsScale by animateFloatAsState(
        targetValue = if (kenBurnsEnabled) 1.08f else 1f,
        animationSpec = tween(
            durationMillis = (intervalSeconds * 1000).coerceAtLeast(3_000),
            easing = LinearEasing,
        ),
        label = "kenBurns",
    )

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
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = kenBurnsScale
                    scaleY = kenBurnsScale
                    translationX = faceOffset.first
                    translationY = faceOffset.second
                },
        )
    }
}

/**
 * Video über die einzelne, wiederverwendete ExoPlayer-Instanz.
 * Spielt bis zum Ende, dann meldet es onEnded (Player wechselt zum nächsten Asset).
 */
@Composable
fun AssetVideo(
    asset: MediaAsset,
    exoPlayer: ExoPlayer,
    onEnded: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AndroidView(
        modifier = modifier.fillMaxSize(),
        factory = { ctx ->
            android.view.SurfaceView(ctx).apply {
                holder.addCallback(object : android.view.SurfaceHolder.Callback {
                    override fun surfaceCreated(h: android.view.SurfaceHolder) {
                        exoPlayer.setVideoSurface(h.surface)
                    }
                    override fun surfaceChanged(h: android.view.SurfaceHolder, format: Int, w: Int, height: Int) = Unit
                    override fun surfaceDestroyed(h: android.view.SurfaceHolder) {
                        exoPlayer.clearVideoSurface(h.surface)
                    }
                })
            }
        },
    )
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
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
            exoPlayer.stop()
            exoPlayer.clearMediaItems()
        }
    }
}

/** Unscharfes Hintergrund-Fill für Hochkantbilder. */
@Composable
fun BlurredBackground(
    asset: MediaAsset,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    AsyncImage(
        model = ImageRequest.Builder(context).data(asset.thumbnailUrl).build(),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .fillMaxSize()
            .blur(32.dp)
            .graphicsLayer { scaleX = 1.2f; scaleY = 1.2f },
    )
}
