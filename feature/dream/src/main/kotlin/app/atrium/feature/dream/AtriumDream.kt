package app.atrium.feature.dream

import android.content.Intent
import android.graphics.drawable.ColorDrawable
import android.service.dreams.DreamService
import android.view.WindowManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.media3.exoplayer.ExoPlayer
import app.atrium.core.common.AppDispatchers
import app.atrium.core.designsystem.AtriumTheme
import app.atrium.core.designsystem.AtriumWindowBackground
import app.atrium.core.designsystem.LocalWindowWidthSizeClass
import app.atrium.core.designsystem.widthSizeClassOf
import app.atrium.core.media.ImmichMediaFactory
import app.atrium.core.model.ClockFormat
import app.atrium.domain.AppSettingsRepository
import app.atrium.domain.CalendarRepository
import app.atrium.domain.ImmichRepository
import app.atrium.domain.LocationRepository
import app.atrium.domain.WeatherRepository
import app.atrium.feature.player.AssetFeed
import app.atrium.feature.player.NightClock
import app.atrium.feature.player.PlayerScreen
import app.atrium.feature.player.burnInDrift
import app.atrium.feature.player.PlayerViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.delay

/**
 * Nativer Android-Bildschirmschoner (DreamService). Hostet denselben Player
 * wie der App-Modus. Compose bekommt eigene Lifecycle/ViewModel/SavedState-Owner
 * via CompositionLocalProvider (Service hat keine Activity-ViewTree-Owner).
 * Aktivierung: Android-Einstellungen → Display → Bildschirmschoner → Atrium.
 */
@AndroidEntryPoint
class AtriumDream : DreamService() {

    @Inject
    lateinit var mediaFactory: ImmichMediaFactory

    @Inject
    lateinit var exoPlayer: ExoPlayer

    @Inject
    lateinit var feed: AssetFeed

    @Inject
    lateinit var repository: ImmichRepository

    @Inject
    lateinit var settingsRepository: AppSettingsRepository

    @Inject
    lateinit var weatherRepository: WeatherRepository

    @Inject
    lateinit var locationRepository: LocationRepository

    @Inject
    lateinit var calendarRepository: CalendarRepository

    @Inject
    lateinit var dispatchers: AppDispatchers

    // Hilt verbietet ViewModel-Injection; manuell aus @Inject-Constructor bauen.
    private val playerViewModel: PlayerViewModel by lazy {
        PlayerViewModel(
            feed,
            repository,
            settingsRepository,
            weatherRepository,
            locationRepository,
            calendarRepository,
            dispatchers,
        )
    }

    private lateinit var owner: DreamOwner

    private val nightWatcher by lazy { NightWatcher(this) }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        // Interaktiv, sonst beendet das System den Dream beim ersten Touch
        // (dispatchTouchEvent → wakeUp) und der Player sieht keine Wischgeste.
        setInteractive(true)
        setFullscreen(true)
        window?.setBackgroundDrawable(ColorDrawable(AtriumWindowBackground.DARK))

        owner = DreamOwner()
        owner.onCreate()

        val composeView = ComposeView(this).apply {
            owner.attachTo(this)
        }
        composeView.setContent {
            CompositionLocalProvider(
                LocalWindowWidthSizeClass provides widthSizeClassOf(resources.configuration),
            ) {
                AtriumTheme(darkTheme = true) {
                    val settings by settingsRepository.settings.collectAsState(initial = null)
                    val dark by nightWatcher.isDim.collectAsState()
                    val lux by nightWatcher.lux.collectAsState()
                    val hasLightSensor = remember { nightWatcher.hasLightSensor }
                    val playerState by playerViewModel.state.collectAsState()
                    val screenOffWhenDark = settings?.screenOffWhenDark == true
                    // Antippen weckt für 30 s: hell, Fotos laufen weiter, dann zurück in die Nacht.
                    var forceAwake by remember { mutableStateOf(false) }
                    val sleeping = playerState.sleeping
                    val nightMode = dreamNightMode(
                        nightDimEnabled = settings?.nightDimEnabled == true,
                        dark = dark,
                        sleeping = sleeping,
                        hasLightSensor = hasLightSensor,
                        forceAwake = forceAwake,
                    )

                    LaunchedEffect(dark) { if (!dark) forceAwake = false }
                    LaunchedEffect(forceAwake) {
                        if (forceAwake) {
                            delay(NIGHT_WAKE_MS)
                            forceAwake = false
                        }
                    }
                    LaunchedEffect(nightMode, sleeping, lux) {
                        playerViewModel.setNightDim(nightMode)
                        playerViewModel.setSleepOverridden(sleeping && !nightMode)
                        setNightBrightness(nightMode, lux)
                    }
                    // Display abschalten statt Uhr: der Dream beendet sich, danach darf das
                    // System schlafen. Den nächsten Start macht das Inaktivitäts-Timeout.
                    LaunchedEffect(nightMode, screenOffWhenDark) {
                        if (!nightMode || !screenOffWhenDark) return@LaunchedEffect
                        delay(NIGHT_SCREEN_OFF_DELAY_MS)
                        finish()
                    }

                    Box(Modifier.fillMaxSize()) {
                        PlayerScreen(
                            onOpenSettings = {
                                startActivity(
                                    Intent(Intent.ACTION_MAIN)
                                        .addCategory(Intent.CATEGORY_LAUNCHER)
                                        .setPackage(packageName)
                                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                                )
                            },
                            imageLoader = mediaFactory.imageLoader,
                            exoPlayer = exoPlayer,
                            viewModel = playerViewModel,
                            // Der Dream zeichnet seine eigene Uhr über schwarzem Grund.
                            sleepOverlay = false,
                            // Keep the calendar stack clear of the system top gesture zone
                            // (swiping there otherwise pulls down quick settings in the dream).
                            calendarTopInset = 32.dp,
                        )
                        AnimatedVisibility(
                            visible = nightMode,
                            enter = fadeIn(tween(if (screenOffWhenDark) 0 else NIGHT_FADE_IN_MS)),
                            exit = fadeOut(tween(NIGHT_FADE_OUT_MS)),
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black)
                                    .pointerInput(Unit) {
                                        detectTapGestures { forceAwake = true }
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                NightClock(
                                    clockFormat = settings?.clockFormat ?: ClockFormat.AUTO,
                                    modifier = Modifier.burnInDrift(
                                        settings?.burnInProtectionEnabled == true,
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        }
        setContentView(composeView)
    }

    override fun onDreamingStarted() {
        super.onDreamingStarted()
        owner.onStartResume()
        nightWatcher.start()
    }

    override fun onDreamingStopped() {
        nightWatcher.stop()
        setNightBrightness(false, null)
        playerViewModel.setNightDim(false)
        owner.onPauseStop()
        super.onDreamingStopped()
    }

    override fun onDetachedFromWindow() {
        owner.onDestroy()
        super.onDetachedFromWindow()
    }

    /**
     * Window-Helligkeit statt Systemeinstellung: braucht kein Permission, gilt nur
     * für dieses Fenster und fällt beim Abmelden des Dreams automatisch zurück.
     * Das Umgebungslicht hebt die Uhr im beleuchteten Raum leicht an; im Dunkeln
     * bleibt sie am Boden.
     */
    private fun setNightBrightness(night: Boolean, lux: Float?) {
        val attributes = window?.attributes ?: return
        attributes.screenBrightness = if (night) {
            nightBrightness(lux)
        } else {
            WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
        }
        window?.attributes = attributes
    }

    private companion object {
        const val NIGHT_WAKE_MS = 30_000L
        const val NIGHT_FADE_IN_MS = 2_000
        const val NIGHT_FADE_OUT_MS = 1_200
        const val NIGHT_SCREEN_OFF_DELAY_MS = 2_000L
    }
}
