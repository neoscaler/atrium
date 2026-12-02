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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.ui.res.painterResource
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.exoplayer.ExoPlayer
import app.atrium.core.input.DisplayInput
import app.atrium.core.model.MediaAsset
import app.atrium.core.model.MediaKind
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.composables.icons.lucide.R as LucideR
import javax.inject.Inject
import kotlinx.coroutines.delay

@Composable
fun PlayerScreen(
    onOpenSettings: () -> Unit,
    imageLoader: coil3.ImageLoader,
    exoPlayer: ExoPlayer,
    viewModel: PlayerViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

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
                text = stringResource(R.string.player_loading),
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White,
                modifier = Modifier.align(Alignment.Center),
            )
        }
        state.error?.let { error ->
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = error,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.error,
                )
                TextButton(onClick = { viewModel.reload() }) { Text(stringResource(R.string.player_retry)) }
            }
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
                        next = state.next,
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

        // Subtle scrims behind overlays/controls so text stays readable on bright photos
        val weather = state.weather
        val compact = LocalConfiguration.current.screenWidthDp < 600
        val showTopBar = state.settings.showClock ||
            (state.settings.showWeather && weather != null) ||
            (state.settings.showMemoryBadge && current != null)
        val showBottomBar = (state.settings.showExif && current != null) || state.showControls
        if (showTopBar) {
            Box(
                Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth()
                    .height(220.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Black.copy(alpha = 0.5f), Color.Transparent),
                        ),
                    ),
            )
        }
        if (showBottomBar) {
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f)),
                        ),
                    ),
            )
        }

        // Top bar: clock left, weather + memory badge right — one row, no overlap
        if (showTopBar) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                if (state.settings.showClock) {
                    ClockOverlay(compact = compact)
                }
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (state.settings.showWeather && weather != null) {
                        WeatherOverlay(weather = weather, compact = compact)
                    }
                    if (state.settings.showMemoryBadge && current != null) {
                        MemoryBadgeOverlay(asset = current, compact = compact)
                    }
                }
            }
        }

        // Bottom bar: EXIF left, control pill right — one row, no overlap
        if (showBottomBar) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (state.settings.showExif && current != null) {
                    ExifOverlay(asset = current, modifier = Modifier.weight(1f, fill = false))
                }
                // Control bar (auto-hide) as translucent pill
                if (state.showControls) {
                    Surface(
                        shape = MaterialTheme.shapes.extraLarge,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(onClick = { viewModel.onInput(DisplayInput.Previous) }) {
                                Icon(painterResource(LucideR.drawable.lucide_ic_chevron_left), contentDescription = stringResource(R.string.player_cd_back), modifier = Modifier.size(24.dp))
                            }
                            FloatingActionButton(onClick = { viewModel.togglePause() }) {
                                Icon(
                                    painterResource(if (state.isPlaying) LucideR.drawable.lucide_ic_pause else LucideR.drawable.lucide_ic_play),
                                    contentDescription = stringResource(R.string.player_cd_pause_play),
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                            IconButton(onClick = { viewModel.onInput(DisplayInput.Next) }) {
                                Icon(painterResource(LucideR.drawable.lucide_ic_chevron_right), contentDescription = stringResource(R.string.player_cd_next), modifier = Modifier.size(24.dp))
                            }
                            IconButton(onClick = onOpenSettings) {
                                Icon(painterResource(LucideR.drawable.lucide_ic_settings), contentDescription = stringResource(R.string.player_cd_settings), modifier = Modifier.size(24.dp))
                            }
                        }
                    }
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
    val wide = LocalConfiguration.current.screenWidthDp >= 600
    if (asset.isPortrait) {
        // Hochkant: unscharfer Fill + Bild eingepasst. Im breiten (Landscape-)Layout
        // immer zwei Bilder nebeneinander mit Crop — der Bildschirm bleibt voll.
        Box(Modifier.fillMaxSize()) {
            BlurredBackground(asset, imageLoader)
            if (wide) {
                val neighbor = next ?: asset
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PortraitImage(asset, settings, imageLoader, Modifier.weight(1f), ContentScale.Crop)
                    PortraitImage(neighbor, settings, imageLoader, Modifier.weight(1f), ContentScale.Crop)
                }
            } else if (next?.isPortrait == true) {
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
            imageLoader = imageLoader,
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
    contentScale: ContentScale = ContentScale.Fit,
) {
    val context = LocalContext.current
    var loadError by remember(asset.id) { mutableStateOf<String?>(null) }
    Box(modifier = modifier.fillMaxSize()) {
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(asset.thumbnailUrl)
                .apply { if (settings.crossfadeEnabled) crossfade(true) }
                .build(),
            contentDescription = null,
            imageLoader = imageLoader,
            contentScale = contentScale,
            onError = { result ->
                loadError = result.result.throwable.message ?: "error"
                app.atrium.core.common.AppLogger.e("Player", "portrait image failed: ${asset.thumbnailUrl}", result.result.throwable)
            },
            modifier = Modifier.fillMaxSize(),
        )
        loadError?.let { error ->
            Text(
                text = error,
                color = Color.White,
                modifier = Modifier.align(Alignment.Center).padding(24.dp),
            )
        }
    }
}
