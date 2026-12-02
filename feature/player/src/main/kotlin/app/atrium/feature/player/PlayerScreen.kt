package app.atrium.feature.player

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.exoplayer.ExoPlayer
import app.atrium.core.designsystem.localizedText
import app.atrium.core.input.DisplayInput
import app.atrium.core.model.AppError
import app.atrium.core.model.FaceBox
import app.atrium.core.model.MediaAsset
import app.atrium.core.model.MediaKind
import app.atrium.core.ui.PlayerLayout
import app.atrium.core.ui.SmartCrop
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.composables.icons.lucide.R as LucideR
import javax.inject.Inject
import kotlin.math.abs
import kotlinx.coroutines.delay

private const val SWIPE_THRESHOLD_PX = 100f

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
            delay(3_000)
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
                // Kumulierte Drag-Distanz: pro Event sind die Deltas zu klein für einen Threshold
                var dragDistance = 0f
                var triggered = false
                detectDragGestures(
                    onDragStart = {
                        dragDistance = 0f
                        triggered = false
                    },
                    onDragEnd = {
                        if (!triggered && abs(dragDistance) > SWIPE_THRESHOLD_PX) {
                            viewModel.onInput(if (dragDistance < 0) DisplayInput.Next else DisplayInput.Previous)
                        }
                        dragDistance = 0f
                        triggered = false
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        dragDistance += dragAmount.x
                        if (!triggered && abs(dragDistance) > SWIPE_THRESHOLD_PX) {
                            triggered = true
                            viewModel.onInput(if (dragDistance < 0) DisplayInput.Next else DisplayInput.Previous)
                        }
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
        if (state.noMedia && current == null && !state.loading) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = stringResource(R.string.player_no_media),
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White,
                )
                TextButton(
                    onClick = onOpenSettings,
                    colors = ButtonDefaults.textButtonColors(contentColor = Color.White),
                ) {
                    Text(stringResource(R.string.player_open_settings))
                }
            }
        }
        state.error?.let { error ->
            // Player-Text immer weiß auf schwarzem Grund (siehe Overlays.kt):
            // Theme-Farben sind im Light-Schema auf dem Foto-Grund unlesbar.
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = error.localizedText(),
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = { viewModel.reload() },
                        colors = ButtonDefaults.textButtonColors(contentColor = Color.White),
                    ) { Text(stringResource(R.string.player_retry)) }
                    if (error is AppError.Unauthorized || error is AppError.NotConfigured) {
                        TextButton(
                            onClick = onOpenSettings,
                            colors = ButtonDefaults.textButtonColors(contentColor = Color.White),
                        ) { Text(stringResource(R.string.player_open_settings)) }
                    }
                }
            }
        }

        if (current != null) {
            val direction = state.direction
            val slideSpec: AnimatedContentTransitionScope<MediaAsset>.() -> ContentTransform =
                if (state.settings.crossfadeEnabled) {
                    // Das alte Bild bleibt stehen, das neue wischt darüber. Würde es
                    // mitwandern, entstünde zwischen beiden ein schwarzer Spalt, sobald
                    // das Vorschaubild (Cache-Miss) noch nicht geladen ist.
                    {
                        slideInHorizontally(tween(700)) { width -> if (direction >= 0) width else -width } togetherWith
                            ExitTransition.KeepUntilTransitionsFinished
                    }
                } else {
                    { EnterTransition.None togetherWith ExitTransition.None }
                }
            // Nachbarn vorladen, damit beim Slide sofort ein fertiges Bild aus dem
            // Memory-Cache da ist: volle Display-Auflösung, für Portrait-Fotos im
            // Querformat zusätzlich die halbe Breite (exakte Zellgröße des Paars).
            // Nur die unmittelbaren Nachbarn — jedes weitere Bild verdrängt sonst
            // das nächste aus dem Cache und der Slide zeigt einen schwarzen Balken.
            val context = LocalContext.current
            val density = LocalDensity.current
            val configuration = LocalConfiguration.current
            val wide = configuration.screenWidthDp > configuration.screenHeightDp
            LaunchedEffect(current.id) {
                val width = (configuration.screenWidthDp * density.density).toInt()
                val height = (configuration.screenHeightDp * density.density).toInt()
                listOf(state.index - 1, state.index + 1)
                    .mapNotNull { state.assets.getOrNull(it) }
                    .forEach { asset ->
                        val assetWidth = asset.width
                        val assetHeight = asset.height
                        imageLoader.enqueue(
                            ImageRequest.Builder(context)
                                .data(asset.thumbnailUrl)
                                .size(width, height)
                                .build(),
                        )
                        if (wide && assetWidth != null && assetHeight != null &&
                            assetHeight > assetWidth
                        ) {
                            imageLoader.enqueue(
                                ImageRequest.Builder(context)
                                    .data(asset.thumbnailUrl)
                                    .size(width / 2, height)
                                    .build(),
                            )
                        }
                    }
            }
            AnimatedContent(
                targetState = current,
                transitionSpec = slideSpec,
                label = "asset",
                modifier = Modifier.fillMaxSize(),
            ) { asset ->
                when (asset.kind) {
                    MediaKind.IMAGE -> ImageStage(
                        asset = asset,
                        next = state.next,
                        facesById = state.facesById,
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

        // Bottom bar: nur noch EXIF links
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
            }
        }

        // Tap-Hinweis: dezentes Slide-Icon unten mittig + kleines Settings-Zahnrad, blendet von selbst aus
        AnimatedVisibility(
            visible = state.showControls,
            enter = fadeIn(tween(300)),
            exit = fadeOut(tween(600)),
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(Modifier.fillMaxSize()) {
                Icon(
                    painter = painterResource(LucideR.drawable.lucide_ic_chevrons_left_right),
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.55f),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(bottom = 96.dp)
                        .size(44.dp),
                )
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(16.dp)
                        .alpha(0.6f),
                ) {
                    Icon(
                        painter = painterResource(LucideR.drawable.lucide_ic_settings),
                        contentDescription = stringResource(R.string.player_cd_settings),
                        tint = Color.White,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ImageStage(
    asset: MediaAsset,
    next: MediaAsset?,
    facesById: Map<String, List<FaceBox>>,
    settings: app.atrium.core.model.AppSettings,
    imageLoader: coil3.ImageLoader,
) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val mode = with(density) {
            PlayerLayout.mode(maxWidth.roundToPx(), maxHeight.roundToPx(), asset.width, asset.height)
        }
        when (mode) {
            PlayerLayout.Mode.PORTRAIT_DUO -> {
                // Querformat: zwei Hochkant vollflächig per Crop, ohne Trennlinie (auf
                // schwarzem Grund eh eine schwarze Kante). Neighbor + Faces pro Asset
                // fixiert, damit mitten in der Slide-Transition nichts springt.
                val neighbor = remember(asset.id) { next ?: asset }
                Row(modifier = Modifier.fillMaxSize()) {
                    PortraitImage(asset, facesById[asset.id].orEmpty(), imageLoader, Modifier.weight(1f), ContentScale.Crop)
                    PortraitImage(neighbor, facesById[neighbor.id].orEmpty(), imageLoader, Modifier.weight(1f), ContentScale.Crop)
                }
            }

            PlayerLayout.Mode.FIT_BLUR -> {
                // Hochformat-Fenster: ganzes Bild, Blur-Fill dahinter statt schwarzer Balken
                BlurredBackground(asset, imageLoader)
                PortraitImage(asset, facesById[asset.id].orEmpty(), imageLoader, Modifier.align(Alignment.Center))
            }

            PlayerLayout.Mode.FULL_BLEED -> AssetImage(
                asset = asset,
                faces = facesById[asset.id].orEmpty(),
                kenBurnsEnabled = settings.kenBurnsEnabled,
                intervalSeconds = settings.displayIntervalSeconds,
                imageLoader = imageLoader,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun PortraitImage(
    asset: MediaAsset,
    faces: List<FaceBox>,
    imageLoader: coil3.ImageLoader,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit,
) {
    val context = LocalContext.current
    var loadError by remember(asset.id) { mutableStateOf(false) }
    var containerSize by remember(asset.id) { mutableStateOf(IntSize.Zero) }
    // Actual pixels from Coil: metadata ratio can differ (EXIF rotation) and
    // would pick the wrong crop window.
    var imageSize by remember(asset.id) { mutableStateOf(IntSize.Zero) }
    val cropAlignment = if (contentScale == ContentScale.Crop) {
        SmartCrop.cropAlignment(
            containerWidth = containerSize.width.toFloat(),
            containerHeight = containerSize.height.toFloat(),
            imageWidth = imageSize.width.takeIf { it > 0 } ?: asset.width,
            imageHeight = imageSize.height.takeIf { it > 0 } ?: asset.height,
            faces = faces,
        )
    } else {
        0f to 0f
    }
    Box(modifier = modifier.fillMaxSize().onGloballyPositioned { containerSize = it.size }) {
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(asset.thumbnailUrl)
                .apply {
                    // Exakte Zellgröße anfordern — muss zum Preload (halbe Breite) passen,
                    // sonst Cache-Miss beim Slide
                    if (containerSize != IntSize.Zero) {
                        size(containerSize.width, containerSize.height)
                    }
                }
                .build(),
            contentDescription = null,
            imageLoader = imageLoader,
            contentScale = contentScale,
            alignment = BiasAlignment(cropAlignment.first, cropAlignment.second),
            onSuccess = { result ->
                val image = result.result.image
                imageSize = IntSize(image.width, image.height)
            },
            onError = { result ->
                loadError = true
                app.atrium.core.common.AppLogger.e("Player", "portrait image failed: ${asset.thumbnailUrl}", result.result.throwable)
            },
            modifier = Modifier.fillMaxSize(),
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
