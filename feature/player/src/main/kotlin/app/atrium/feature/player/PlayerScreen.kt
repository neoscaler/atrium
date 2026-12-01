package app.atrium.feature.player

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NavigateBefore
import androidx.compose.material.icons.filled.NavigateNext
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.exoplayer.ExoPlayer
import app.atrium.core.input.DisplayInput
import app.atrium.core.media.ImmichMediaFactory
import app.atrium.core.model.MediaAsset
import app.atrium.core.model.MediaKind
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import javax.inject.Inject
import kotlinx.coroutines.delay

@Composable
fun PlayerScreen(
    onOpenSettings: () -> Unit,
    mediaFactory: ImmichMediaFactory,
    exoPlayer: ExoPlayer,
    viewModel: PlayerViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val imageLoader = mediaFactory.imageLoader

    LaunchedEffect(state.showControls) {
        if (state.showControls) {
            delay(5_000)
            viewModel.hideControls()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(Unit) {
                detectTapGestures(onTap = { viewModel.onInput(DisplayInput.Tap) })
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragEnd = { },
                    onHorizontalDrag = { _, dragAmount ->
                        if (dragAmount < -60) viewModel.onInput(DisplayInput.Next)
                        else if (dragAmount > 60) viewModel.onInput(DisplayInput.Previous)
                    },
                )
            },
    ) {
        val current = state.current
        if (state.loading && current == null) {
            Text(
                text = "Lade Medien …",
                color = Color.White,
                modifier = Modifier.align(Alignment.Center),
            )
        }
        state.error?.let { error ->
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.align(Alignment.Center),
            )
        }

        if (current != null) {
            val crossfadeSpec = if (state.settings.crossfadeEnabled) {
                fadeIn(tween(700)) togetherWith fadeOut(tween(700))
            } else {
                fadeIn(tween(0)) togetherWith fadeOut(tween(0))
            }
            AnimatedContent(
                targetState = current,
                transitionSpec = { crossfadeSpec },
                label = "asset",
                modifier = Modifier.fillMaxSize(),
            ) { asset ->
                when (asset.kind) {
                    MediaKind.IMAGE -> ImageStage(
                        asset = asset,
                        next = if (state.next?.isPortrait == true) state.next else null,
                        faces = state.faces,
                        settings = state.settings,
                        imageLoader = imageLoader,
                    )
                    MediaKind.VIDEO -> AssetVideo(
                        asset = asset,
                        exoPlayer = exoPlayer,
                        onEnded = { viewModel.onVideoEnded() },
                    )
                }
            }
        }

        // Overlays
        if (state.settings.showClock) {
            ClockOverlay(modifier = Modifier.align(Alignment.TopStart))
        }
        if (state.settings.showWeather && state.weather != null) {
            WeatherOverlay(
                weather = state.weather!!,
                modifier = Modifier.align(Alignment.TopCenter),
            )
        }
        if (state.settings.showMemoryBadge && current != null) {
            MemoryBadgeOverlay(
                asset = current,
                modifier = Modifier.align(Alignment.TopEnd),
            )
        }
        if (state.settings.showExif && current != null) {
            ExifOverlay(asset = current, modifier = Modifier.align(Alignment.BottomStart))
        }

        // Steuerleiste (Auto-Hide)
        if (state.showControls) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = { viewModel.onInput(DisplayInput.Previous) }) {
                    Icon(Icons.Default.NavigateBefore, contentDescription = "Zurück", tint = Color.White, modifier = Modifier.size(32.dp))
                }
                FloatingActionButton(onClick = { viewModel.togglePause() }) {
                    Icon(if (state.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = "Pause/Play")
                }
                IconButton(onClick = { viewModel.onInput(DisplayInput.Next) }) {
                    Icon(Icons.Default.NavigateNext, contentDescription = "Weiter", tint = Color.White, modifier = Modifier.size(32.dp))
                }
                IconButton(onClick = onOpenSettings) {
                    Icon(Icons.Default.Settings, contentDescription = "Einstellungen", tint = Color.White, modifier = Modifier.size(32.dp))
                }
            }
        }
    }
}

@Composable
private fun ImageStage(
    asset: MediaAsset,
    next: MediaAsset?,
    faces: List<app.atrium.core.model.FaceBox>,
    settings: app.atrium.core.model.AppSettings,
    imageLoader: coil3.ImageLoader,
) {
    val context = LocalContext.current
    if (asset.isPortrait) {
        // Hochkant: unscharfer Fill + Bild eingepasst; bei zwei Hochkantbildern Duo-Split
        Box(Modifier.fillMaxSize()) {
            BlurredBackground(asset)
            if (next != null) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(48.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    PortraitImage(asset, settings, imageLoader, Modifier.weight(1f))
                    PortraitImage(next, settings, imageLoader, Modifier.weight(1f))
                }
            } else {
                PortraitImage(asset, settings, imageLoader, Modifier.align(Alignment.Center))
            }
        }
    } else {
        AssetImage(
            asset = asset,
            faces = faces,
            kenBurnsEnabled = settings.kenBurnsEnabled,
            crossfadeEnabled = settings.crossfadeEnabled,
            intervalSeconds = settings.displayIntervalSeconds,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun PortraitImage(
    asset: MediaAsset,
    settings: app.atrium.core.model.AppSettings,
    imageLoader: coil3.ImageLoader,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    AsyncImage(
        model = ImageRequest.Builder(context)
            .data(asset.thumbnailUrl)
            .apply { if (settings.crossfadeEnabled) crossfade(true) }
            .build(),
        contentDescription = null,
        imageLoader = imageLoader,
        contentScale = ContentScale.Fit,
        modifier = modifier.fillMaxSize(),
    )
}
