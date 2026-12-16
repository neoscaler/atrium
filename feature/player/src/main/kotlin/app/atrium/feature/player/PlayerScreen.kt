package app.atrium.feature.player

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.ui.res.painterResource
import androidx.compose.material3.Icon
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.exoplayer.ExoPlayer
import app.atrium.core.designsystem.LocalWindowWidthSizeClass
import app.atrium.core.input.DisplayInput
import app.atrium.core.model.FaceBox
import app.atrium.core.model.MediaAsset
import app.atrium.core.model.MediaKind
import app.atrium.core.model.resolve
import app.atrium.core.ui.PlayerLayout
import app.atrium.core.ui.SmartCrop
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.composables.icons.lucide.R as LucideR
import javax.inject.Inject
import kotlin.math.abs
import kotlinx.coroutines.delay

private val SWIPE_THRESHOLD = 100.dp

/** Abstand zwischen zwei Asset-Wechseln, ab dem von schnellem Wischen ausgegangen wird. */
private const val FAST_SWIPE_MS = 1_200L

/** Zusätzliche Slides voraus, solange schnell gewischt wird. */
private const val FAST_SWIPE_LOOKAHEAD = 3

/** Nachlauf des Swipe-Hinweises nach der letzten Wischgeste. */
private const val SWIPE_HINT_LINGER_MS = 3_000L

/** Sichtbare Naht zwischen den beiden Bildern eines Querformat-Paars. */
private val PAIR_GAP = 2.dp

private val SLEEP_WAKE_MS = 30_000L

/** Chrome buttons sit on top of arbitrary photos, so their hit target is generous. */
private val CHROME_BUTTON_SIZE = 56.dp
private val CHROME_ICON_SIZE = 28.dp

@Composable
fun PlayerScreen(
    onOpenSettings: () -> Unit,
    imageLoader: coil3.ImageLoader,
    exoPlayer: ExoPlayer,
    viewModel: PlayerViewModel = hiltViewModel(),
    sleepOverlay: Boolean = true,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    // Antippen weckt aus dem Schlafffenster für 30 s, danach wieder schwarz. Im Dream
    // gehört der Override dem Service, deshalb steuert ihn der Player nur selbst.
    LaunchedEffect(sleepOverlay, state.sleepActive) {
        if (sleepOverlay && !state.sleepActive && state.sleepOverridden) {
            viewModel.setSleepOverridden(false)
        }
    }
    LaunchedEffect(sleepOverlay, state.sleepOverridden) {
        if (sleepOverlay && state.sleepOverridden) {
            delay(SLEEP_WAKE_MS)
            viewModel.setSleepOverridden(false)
        }
    }
    NightWindowBrightness(active = sleepOverlay && state.sleepActive)

    BackHandler(enabled = state.albumBrowserOpen || state.album != null) {
        viewModel.back()
    }

    LaunchedEffect(state.showControls) {
        if (state.showControls) {
            delay(3_000)
            viewModel.hideControls()
        }
    }

    // Drag in page units for the swipe hint. Kept as a state object so touch
    // updates reach only the indicator, not the whole player tree.
    val swipeDrag = remember { mutableFloatStateOf(0f) }
    val swipeThresholdPx = with(LocalDensity.current) { SWIPE_THRESHOLD.toPx() }

    // Der Hinweis hängt nicht an den Controls: ein Wisch setzt showControls
    // zurück, die Punkte sollen aber während der Geste und danach noch
    // SWIPE_HINT_LINGER_MS sichtbar bleiben.
    var swipeHintLinger by remember { mutableStateOf(false) }
    var swipeHintRestart by remember { mutableIntStateOf(0) }
    var swiping by remember { mutableStateOf(false) }
    val swipeHintVisible = state.showControls || swipeHintLinger

    fun showSwipeHint() {
        swipeHintLinger = true
        swipeHintRestart++
    }

    LaunchedEffect(swipeHintRestart, swipeHintLinger, swiping) {
        if (swipeHintLinger && !swiping) {
            delay(SWIPE_HINT_LINGER_MS)
            swipeHintLinger = false
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(state.albumBrowserOpen) {
                if (!state.albumBrowserOpen) {
                    detectTapGestures(onTap = {
                        val controlsVisible = state.showControls
                        viewModel.onInput(DisplayInput.Tap)
                        if (controlsVisible) swipeHintLinger = false
                    })
                }
            }
            .pointerInput(swipeThresholdPx, state.albumBrowserOpen) {
                if (state.albumBrowserOpen) return@pointerInput
                // Kumulierte Drag-Distanz: pro Event sind die Deltas zu klein für einen Threshold
                var dragDistance = 0f
                var triggered = false
                detectDragGestures(
                    onDragStart = {
                        dragDistance = 0f
                        triggered = false
                        swipeDrag.floatValue = 0f
                        swiping = true
                        showSwipeHint()
                    },
                    onDragEnd = {
                        if (!triggered && abs(dragDistance) > swipeThresholdPx) {
                            viewModel.onInput(if (dragDistance < 0) DisplayInput.Next else DisplayInput.Previous)
                        }
                        dragDistance = 0f
                        triggered = false
                        swipeDrag.floatValue = 0f
                        swiping = false
                        showSwipeHint()
                    },
                    onDragCancel = {
                        dragDistance = 0f
                        triggered = false
                        swipeDrag.floatValue = 0f
                        swiping = false
                        showSwipeHint()
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        dragDistance += dragAmount.x
                        swipeDrag.floatValue = (dragDistance / swipeThresholdPx).coerceIn(-1f, 1f)
                        if (!triggered && abs(dragDistance) > swipeThresholdPx) {
                            triggered = true
                            viewModel.onInput(if (dragDistance < 0) DisplayInput.Next else DisplayInput.Previous)
                            showSwipeHint()
                        }
                    },
                )
            },
    ) {
        val current = state.current
        val context = LocalContext.current
        val density = LocalDensity.current
        val configuration = LocalConfiguration.current
        val wide = configuration.screenWidthDp > configuration.screenHeightDp
        // Einheitliche Pixelgrößen für Anzeige und Vorladen: Coil cached pro URL und
        // akzeptiert ein Bild nur, wenn es die angeforderte Größe abdeckt. Weichen
        // Vorladen und Anzeige ab, ist jeder Slide ein Neudekodieren (schwarzes Bild).
        val stageSize = with(density) { IntSize(maxWidth.roundToPx(), maxHeight.roundToPx()) }
        val cellSize = with(density) {
            IntSize(((stageSize.width - PAIR_GAP.roundToPx()) / 2).coerceAtLeast(1), stageSize.height)
        }
        val preloadController = remember(imageLoader) {
            PreloadController(CoilPreloadSink(context.applicationContext, imageLoader))
        }
        val pagesByAsset = remember(state.pages) { state.pages.associateBy { it.first.id } }
        DisposableEffect(preloadController) {
            onDispose { preloadController.clear() }
        }
        LaunchedEffect(wide) { viewModel.setWindowLandscape(wide) }
        // Nachbarn seitenweise vorladen, in der exakten Größe, in der sie erscheinen
        // (Paar-Zellen halb so breit). Bei schnellem Wischen wächst das Fenster in
        // Wischrichtung, damit auch der übernächste Slide schon dekodiert ist.
        var lastAssetChangeAt by remember { mutableStateOf(0L) }
        LaunchedEffect(state.index, state.pages, state.page, stageSize, wide) {
            val now = android.os.SystemClock.elapsedRealtime()
            val fastSwipe = lastAssetChangeAt != 0L && now - lastAssetChangeAt < FAST_SWIPE_MS
            lastAssetChangeAt = now
            val lookahead = if (fastSwipe) FAST_SWIPE_LOOKAHEAD else 0
            val ahead = 1 + if (state.direction > 0) lookahead else 0
            val behind = 1 + if (state.direction < 0) lookahead else 0
            val pages = buildList {
                state.page?.takeIf { it.second != null }?.let(::add)
                PreloadWindow.indices(state.index, state.pages.size, ahead, behind)
                    .mapNotNullTo(this) { state.pages.getOrNull(it) }
            }
            val targets = pages.flatMap { page ->
                val size = if (page.second != null) cellSize else stageSize
                page.assets.map { asset ->
                    PreloadTarget(
                        assetId = asset.id,
                        requests = listOf(PreloadRequest(asset.thumbnailUrl, size.width, size.height)),
                    )
                }
            }
            preloadController.sync(targets)
        }
        if (state.loading && current == null) {
            PlayerLoadingIndicator(modifier = Modifier.align(Alignment.Center))
        }
        if (state.noMedia && current == null && !state.loading) {
            NoMediaPanel(
                onOpenSettings = onOpenSettings,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 24.dp),
            )
        }

        if (current != null) {
            val direction = state.direction
            AnimatedContent(
                targetState = current,
                transitionSpec = assetTransitionSpec(
                    direction = direction,
                    crossfadeEnabled = state.settings.crossfadeEnabled,
                ),
                label = "asset",
                modifier = Modifier.fillMaxSize(),
            ) { asset ->
                when (asset.kind) {
                    MediaKind.IMAGE -> ImageStage(
                        page = pagesByAsset[asset.id] ?: PlayerPage(asset),
                        stageSize = stageSize,
                        cellSize = cellSize,
                        facesById = state.facesById,
                        settings = state.settings,
                        imageLoader = imageLoader,
                    )
                    MediaKind.VIDEO -> AssetVideo(
                        asset = asset,
                        exoPlayer = exoPlayer,
                        onEnded = { viewModel.onVideoEnded(asset.id) },
                        onSkipped = { viewModel.onVideoFailed(asset.id) },
                        paused = state.nightDim || state.sleepActive,
                    )
                }
            }
        }

        // Scrims hinter den Overlay-Leisten: weicher 3-Stop-Verlauf statt harter Kante, damit
        // weiße Schrift (plus Schatten, siehe Overlays.kt) auch auf hellen Fotos lesbar bleibt
        val weather = state.weather
        val widthSizeClass = LocalWindowWidthSizeClass.current
        val compact = widthSizeClass == WindowWidthSizeClass.Compact
        // Paar im Querformat: jedes Bild trägt seine eigenen Overlays an den Ecken seiner Zelle.
        // Typografie bleibt kompakt, weil eine Zelle nur halb so breit ist wie der Screen.
        val duoPair = state.page
            ?.takeIf { wide && it.second != null }
            ?.let { it.first to it.second!! }
        val duo = duoPair != null
        // Große Overlays nur auf echter Tablet-Fläche: ein Phone im Querformat ist zwar
        // Expanded, aber mit ~400 dp Höhe zu flach für die größte Stufe.
        val largeCanvas = widthSizeClass != WindowWidthSizeClass.Compact &&
            configuration.screenHeightDp >= 600
        // Badges und EXIF bleiben im Paar kompakt, die Uhr nicht: sie soll dieselbe
        // Größe tragen wie auf einem Einzelbild derselben Fläche.
        val scenicOverlaySize = when {
            compact -> OverlaySize.Compact
            largeCanvas -> OverlaySize.Large
            else -> OverlaySize.Regular
        }
        val overlaySize = if (duo) OverlaySize.Compact else scenicOverlaySize
        val horizontalInset = when (overlaySize) {
            OverlaySize.Compact -> 16.dp
            OverlaySize.Regular -> 28.dp
            OverlaySize.Large -> 40.dp
        }
        val verticalInset = when (overlaySize) {
            OverlaySize.Compact -> 16.dp
            OverlaySize.Regular -> 24.dp
            OverlaySize.Large -> 32.dp
        }
        // Die Uhr bleibt im Paar scenic, solange die Zelle breit genug ist. Die
        // EXIF-Unterkante richtet sich nach dieser tatsächlichen Uhr-Größe.
        val duoCellWidth = (maxWidth - horizontalInset * 2 - PAIR_GAP) / 2
        val duoClockSize = if (duoCellWidth < 520.dp) overlaySize else scenicOverlaySize
        val exifLift = exifBottomLift(
            clockSize = if (duo) duoClockSize else overlaySize,
            exifSize = overlaySize,
        ).takeIf { state.settings.showClock } ?: 0.dp
        val temperatureUnit = state.settings.temperatureUnit
            .resolve(LocalConfiguration.current.locales[0].country)
        fun visibleBadge(asset: MediaAsset?): MediaAsset? = asset?.takeIf {
            !state.showControls &&
                it.hasVisibleSourceBadge(state.settings.showMemoryBadge, state.settings.showRecentBadge)
        }
        val badges = if (duoPair != null) {
            listOf(visibleBadge(duoPair.first), visibleBadge(duoPair.second))
        } else {
            listOf(visibleBadge(current))
        }
        val showTopBar = badges.any { it != null }
        val details = state.settings.showExif || state.settings.showPeople ||
            state.settings.showCamera || state.settings.showDescription
        // Terminkarte nur auf einem ganzen Bild: in einer Paar-Zelle fehlt die Höhe.
        val calendarVisible = state.settings.showCalendar && !duo && state.events.isNotEmpty()
        val showBottomBar = state.settings.showClock ||
            (state.settings.showWeather && weather != null) ||
            (details && current != null) ||
            calendarVisible ||
            state.showControls
        if (showTopBar) {
            Box(
                Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth()
                    .height(if (compact) 120.dp else 150.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.5f),
                                Color.Black.copy(alpha = 0.2f),
                                Color.Transparent,
                            ),
                        ),
                    ),
            )
        }
        if (showBottomBar) {
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(
                        when {
                            compact -> if (calendarVisible) 240.dp else 200.dp
                            largeCanvas -> if (calendarVisible) 400.dp else 320.dp
                            calendarVisible -> 340.dp
                            else -> 260.dp
                        },
                    )
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.45f),
                                Color.Black.copy(alpha = 0.65f),
                            ),
                        ),
                    ),
            )
        }

        // Obere Leiste: Quellen-Badge links, Wetter rechts (am äußersten Rand). Im Paar hat jede
        // Zelle ihr eigenes Badge an ihrem linken Rand. Die Badges weichen dem Settings-Zahnrad,
        // solange die Controls sichtbar sind. Die vier Ecken bleiben klar verteilt:
        // TL controls, TR context, BL clock, BR exif.
        if (badges.any { it != null }) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical))
                    .padding(horizontal = horizontalInset, vertical = verticalInset)
                    .burnInDrift(state.settings.burnInProtectionEnabled),
                horizontalArrangement = Arrangement.spacedBy(PAIR_GAP),
            ) {
                badges.forEachIndexed { index, asset ->
                    // Zweite Kachel: Badge mit demselben Innenabstand zur Naht wie die
                    // linke Kachel zum Screen-Rand.
                    Box(
                        Modifier
                            .weight(1f)
                            .padding(start = if (index == 0) 0.dp else horizontalInset),
                    ) {
                        if (asset != null) {
                            SourceBadgeOverlay(
                                asset = asset,
                                size = overlaySize,
                                showMemory = state.settings.showMemoryBadge,
                                showRecent = state.settings.showRecentBadge,
                            )
                        }
                    }
                }
            }
        }

        // Untere Leiste: Uhr mit Wetter links, EXIF rechts, beide unten verankert (Alignment.Bottom).
        // Das Datum steht als Label über der Uhr; die EXIF-Grundlinie wird an die Zeit angeglichen.
        // Das Wetter sitzt bewusst bei der Uhr statt oben rechts: dort liegt im
        // Pixel-Tablet-Hub-Modus das Cast-Symbol des Systems.
        // Nur vertikale Safe-Insets: horizontale Insets (Cutout, Seitenleiste) würden die ganze
        // Leiste verschieben, während die Bilder full-bleed bleiben — dann klebt das linke EXIF
        // an der Naht und die Uhr rückt vom linken Rand weg.
        if (showBottomBar) {
            val clockWeather = weather.takeIf { state.settings.showWeather }
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical))
                    .padding(horizontal = horizontalInset, vertical = verticalInset)
                    .burnInDrift(state.settings.burnInProtectionEnabled),
                verticalAlignment = Alignment.Bottom,
            ) {
                if (duoPair != null) {
                    // Linke Zelle: Uhr, Wetter und EXIF des linken Bildes, rechte Zelle: EXIF des
                    // rechten. Jede Zelle hält den Screen-Randabstand auch zur Naht hin,
                    // sonst klebt der EXIF-Text des linken Bildes am rechten Bild.
                    Box(Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Bottom,
                        ) {
                            if (state.settings.showClock || clockWeather != null) {
                                ClockOverlay(
                                    size = duoClockSize,
                                    weather = clockWeather,
                                    showClock = state.settings.showClock,
                                    temperatureUnit = temperatureUnit,
                                    clockFormat = state.settings.clockFormat,
                                    dateSize = overlaySize,
                                )
                            }
                            if (details) {
                                Spacer(Modifier.weight(1f))
                                ExifOverlay(
                                    asset = duoPair.first,
                                    size = overlaySize,
                                    showLocationDate = state.settings.showExif,
                                    showPeople = state.settings.showPeople,
                                    showCamera = state.settings.showCamera,
                                    showDescription = state.settings.showDescription,
                                    modifier = Modifier.padding(end = horizontalInset, bottom = exifLift),
                                )
                            }
                        }
                    }
                    Spacer(Modifier.width(PAIR_GAP))
                    Box(Modifier.weight(1f)) {
                        if (details) {
                            ExifOverlay(
                                asset = duoPair.second,
                                size = overlaySize,
                                showLocationDate = state.settings.showExif,
                                showPeople = state.settings.showPeople,
                                showCamera = state.settings.showCamera,
                                showDescription = state.settings.showDescription,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(bottom = exifLift),
                            )
                        }
                    }
                } else {
                    if (calendarVisible || state.settings.showClock || clockWeather != null) {
                        // Karte über der Uhr, gleiche linke Kante: wächst nach oben, die
                        // Uhr-Baseline bleibt Bezugspunkt für die EXIF-Ausrichtung.
                        Column(
                            verticalArrangement = Arrangement.spacedBy(
                                if (overlaySize == OverlaySize.Large) 18.dp else 12.dp,
                            ),
                        ) {
                            if (calendarVisible) {
                                CalendarOverlay(
                                    events = state.events,
                                    size = overlaySize,
                                    maxEvents = if (compact) {
                                        1
                                    } else {
                                        state.settings.calendarMaxEvents
                                    },
                                    hideTitles = state.settings.calendarHideTitles,
                                    clockFormat = state.settings.clockFormat,
                                )
                            }
                            if (state.settings.showClock || clockWeather != null) {
                                ClockOverlay(
                                    size = overlaySize,
                                    weather = clockWeather,
                                    showClock = state.settings.showClock,
                                    temperatureUnit = temperatureUnit,
                                    clockFormat = state.settings.clockFormat,
                                    dateSize = overlaySize,
                                )
                            }
                        }
                    }
                    if (details && current != null) {
                        Spacer(Modifier.weight(1f))
                        ExifOverlay(
                            asset = current,
                            size = overlaySize,
                            showLocationDate = state.settings.showExif,
                            showPeople = state.settings.showPeople,
                            showCamera = state.settings.showCamera,
                            showDescription = state.settings.showDescription,
                            modifier = Modifier.padding(bottom = exifLift),
                        )
                    }
                }
            }
        }

        val showSleepOverlay = state.sleepActive && sleepOverlay
        AnimatedVisibility(
            visible = showSleepOverlay,
            enter = fadeIn(tween(1_200)),
            exit = fadeOut(tween(800)),
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .pointerInput(Unit) {
                        detectTapGestures { viewModel.setSleepOverridden(true) }
                    },
                contentAlignment = Alignment.Center,
            ) {
                NightClock(
                    clockFormat = state.settings.clockFormat,
                    modifier = Modifier.burnInDrift(state.settings.burnInProtectionEnabled),
                )
            }
        }

        // Settings-Zahnrad und Album-Auswahl oben links, nur solange die Controls sichtbar sind.
        // Jedes Icon bekommt einen eigenen Kreis-Scrim, damit es auch ohne obere Leiste lesbar ist.
        // Nur vertikale Safe-Insets, damit die Leiste an derselben 28-dp-Kante sitzt wie
        // Chips und Uhr — horizontale Cutout-Insets würden sie nach rechts schieben.
        AnimatedVisibility(
            visible = state.showControls && !state.sleepActive,
            enter = controlsEnterTransition,
            exit = controlsExitTransition,
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical))
                        .padding(horizontal = horizontalInset, vertical = verticalInset),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ChromeIconButton(
                        icon = LucideR.drawable.lucide_ic_settings,
                        contentDescription = stringResource(R.string.player_cd_settings),
                        onClick = onOpenSettings,
                    )
                    ChromeIconButton(
                        icon = LucideR.drawable.lucide_ic_images,
                        contentDescription = stringResource(R.string.player_cd_albums),
                        onClick = viewModel::openAlbumBrowser,
                        active = state.album != null,
                    )
                }
            }
        }

        // Swipe-Hinweis unten mittig, unabhängig von den Controls: bleibt während
        // der Geste und SWIPE_HINT_LINGER_MS nach dem letzten Wisch stehen.
        AnimatedVisibility(
            visible = swipeHintVisible && !state.sleepActive,
            enter = controlsEnterTransition,
            exit = controlsExitTransition,
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(bottom = verticalInset + 4.dp)
                        .background(Color.Black.copy(alpha = 0.3f), CircleShape)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    SwipeHintIndicator(
                        dragProgress = swipeDrag,
                        contentDescription = stringResource(R.string.player_swipe_hint),
                    )
                }
            }
        }

        // Fehlerkarte über allem: liegt auch über noch sichtbarem Medium aus dem letzten
        // erfolgreichen Load, damit der Zustand nicht mit dem Bild konkurriert.
        AnimatedContent(
            targetState = state.error,
            transitionSpec = {
                (errorPanelEnterTransition togetherWith errorPanelExitTransition)
            },
            contentAlignment = Alignment.Center,
            label = "error",
            modifier = Modifier.align(Alignment.Center),
        ) { error ->
            if (error != null) {
                AppErrorPanel(
                    error = error,
                    onRetry = { viewModel.reload() },
                    onOpenSettings = onOpenSettings,
                    modifier = Modifier.padding(horizontal = 24.dp),
                )
            }
        }

        // Album-Auswahl über allem: eigene Aufgabe, deshalb Theme-Flächen statt Foto-Scrim.
        if (state.albumBrowserOpen) {
            AlbumBrowser(
                albums = state.albums,
                loading = state.albumsLoading,
                error = state.albumsError,
                activeAlbum = state.album,
                imageLoader = imageLoader,
                onClose = viewModel::closeAlbumBrowser,
                onRetry = viewModel::retryAlbums,
                onPlay = viewModel::playAlbum,
                onExitAlbum = viewModel::exitAlbum,
            )
        }
    }
}

@Composable
private fun ChromeIconButton(
    icon: Int,
    contentDescription: String,
    onClick: () -> Unit,
    active: Boolean = false,
) {
    Box(
        modifier = Modifier
            .size(CHROME_BUTTON_SIZE)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = if (active) 0.55f else 0.35f))
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(CHROME_ICON_SIZE),
        )
    }
}

@Composable
private fun ImageStage(
    page: PlayerPage,
    stageSize: IntSize,
    cellSize: IntSize,
    facesById: Map<String, List<FaceBox>>,
    settings: app.atrium.core.model.AppSettings,
    imageLoader: coil3.ImageLoader,
) {
    val asset = page.first
    val partner = page.second
    Box(Modifier.fillMaxSize()) {
        val mode = PlayerLayout.mode(
            windowWidth = stageSize.width,
            windowHeight = stageSize.height,
            assetWidth = asset.width,
            assetHeight = asset.height,
            paired = partner != null,
        )
        when (mode) {
            PlayerLayout.Mode.PORTRAIT_DUO -> {
                // Querformat: zwei Hochkant vollflächig per Crop, getrennt durch eine
                // schmale schwarze Naht. Faces pro Asset fixiert, damit mitten in der
                // Slide-Transition nichts springt.
                Row(modifier = Modifier.fillMaxSize()) {
                    PortraitImage(
                        asset = asset,
                        faces = facesById[asset.id].orEmpty(),
                        imageLoader = imageLoader,
                        requestSize = cellSize,
                        modifier = Modifier.weight(1f),
                        contentScale = ContentScale.Crop,
                    )
                    Spacer(Modifier.width(PAIR_GAP).fillMaxHeight().background(Color.Black))
                    if (partner != null) {
                        PortraitImage(
                            asset = partner,
                            faces = facesById[partner.id].orEmpty(),
                            imageLoader = imageLoader,
                            requestSize = cellSize,
                            modifier = Modifier.weight(1f),
                            contentScale = ContentScale.Crop,
                        )
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }

            PlayerLayout.Mode.FIT_BLUR -> {
                // Hochformat-Fenster oder Hochkant ohne Partner: ganzes Bild, Blur-Fill
                // dahinter statt schwarzer Balken
                BlurredBackground(asset, imageLoader)
                PortraitImage(
                    asset = asset,
                    faces = facesById[asset.id].orEmpty(),
                    imageLoader = imageLoader,
                    requestSize = stageSize,
                    modifier = Modifier.align(Alignment.Center),
                )
            }

            PlayerLayout.Mode.FULL_BLEED -> AssetImage(
                asset = asset,
                faces = facesById[asset.id].orEmpty(),
                kenBurnsEnabled = settings.kenBurnsEnabled,
                intervalSeconds = settings.displayIntervalSeconds,
                imageLoader = imageLoader,
                requestSize = stageSize,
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
    requestSize: IntSize,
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
                    // Feste Zellgröße schon beim ersten Compose anfordern — exakt die
                    // Größe, die auch vorgeladen wurde, sonst dekodiert jeder Slide neu.
                    if (requestSize.width > 0 && requestSize.height > 0) {
                        size(requestSize.width, requestSize.height)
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

private class CoilPreloadSink(
    private val context: Context,
    private val imageLoader: coil3.ImageLoader,
) : PreloadSink {

    override fun enqueue(url: String, width: Int, height: Int): PreloadHandle {
        val disposable = imageLoader.enqueue(
            ImageRequest.Builder(context)
                .data(url)
                .size(width, height)
                .build(),
        )
        return PreloadHandle { disposable.dispose() }
    }
}
