package app.atrium

import android.content.Intent
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.exoplayer.ExoPlayer
import app.atrium.core.common.DeepLinkBus
import app.atrium.core.designsystem.AtriumTheme
import app.atrium.core.designsystem.AtriumWindowBackground
import app.atrium.core.designsystem.isDarkTheme
import app.atrium.core.designsystem.widthSizeClassOf
import app.atrium.core.designsystem.LocalWindowWidthSizeClass
import app.atrium.core.designsystem.isDark
import app.atrium.core.media.ImmichMediaFactory
import app.atrium.core.model.AppSettings
import app.atrium.core.model.PhotoInfo
import app.atrium.domain.AppSettingsRepository
import app.atrium.core.datastore.AppearanceHint
import app.atrium.domain.SecureConfigRepository
import app.atrium.feature.player.PlayerScreen
import app.atrium.feature.settings.QrPayloadParser
import app.atrium.feature.settings.SettingsScreen
import app.atrium.feature.settings.SetupScreen
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var configRepository: SecureConfigRepository

    @Inject
    lateinit var deepLinkBus: DeepLinkBus

    @Inject
    lateinit var mediaFactory: ImmichMediaFactory

    @Inject
    lateinit var exoPlayer: ExoPlayer

    @Inject
    lateinit var settingsRepository: AppSettingsRepository

    @Inject
    lateinit var appearanceHint: AppearanceHint

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    // Activity-Level, damit handleDeepLink (vor/nach setContent) das Setup erzwingen kann
    private var showSetup by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleDeepLink(intent)
        enableEdgeToEdge()
        // App mode keeps the panel awake while foreground; the dream is managed by the system.
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val initialThemeMode = appearanceHint.themeMode
        val initialDark = initialThemeMode.isDark(resources.configuration.isDarkTheme())
        window.setBackgroundDrawable(ColorDrawable(AtriumWindowBackground.of(initialDark)))
        setContent {
            val config by configRepository.serverConfig.collectAsStateWithLifecycle()
            val settings by settingsRepository.settings.collectAsStateWithLifecycle(
                AppSettings(themeMode = initialThemeMode),
            )
            val widthSizeClass = widthSizeClassOf(LocalConfiguration.current)
            AtriumTheme(
                darkTheme = settings.themeMode.isDark(isSystemInDarkTheme()),
                dynamicColor = settings.dynamicColor,
            ) {
                CompositionLocalProvider(
                    LocalWindowWidthSizeClass provides widthSizeClass,
                ) {
                    var showSettings by remember { mutableStateOf(false) }
                    // Kiosk: Systembars immer voll immersiv verstecken (edge to edge),
                    // auch in Setup/Settings — per Swipe transient einblendbar
                    val view = LocalView.current
                    LaunchedEffect(Unit) {
                        val controller = WindowInsetsControllerCompat(window, view)
                        controller.systemBarsBehavior =
                            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                        controller.hide(WindowInsetsCompat.Type.systemBars())
                    }
                    LaunchedEffect(config, settings.demoMode) {
                        when {
                            // Demo-Modus (nur Debug) umgeht das Onboarding ohne Immich
                            BuildConfig.DEBUG && settings.demoMode -> showSetup = false
                            config == null -> showSetup = true
                        }
                    }
                    val demoMode = BuildConfig.DEBUG && settings.demoMode
                    // Player erst mit gespeicherter Konfiguration composieren: sonst läuft sein
                    // ViewModel einmal gegen "nicht konfiguriert" und behält den Fehler.
                    val playerVisible = !showSetup && (config != null || demoMode)
                    Surface(modifier = Modifier.fillMaxSize()) {
                        when {
                            !playerVisible -> SetupScreen(
                                onFinished = { showSetup = false },
                                onStartDemo = if (BuildConfig.DEBUG) ::startDemo else null,
                            )
                            showSettings -> SettingsScreen(
                                onClose = { showSettings = false },
                                showDemoToggle = BuildConfig.DEBUG,
                            )
                            else -> PlayerScreen(
                                onOpenSettings = { showSettings = true },
                                imageLoader = mediaFactory.imageLoader,
                                exoPlayer = exoPlayer,
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleDeepLink(intent)
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private fun startDemo() {
        scope.launch { settingsRepository.update { it.copy(demoMode = true) } }
    }

    private fun handleDeepLink(intent: Intent?) {
        val data = intent?.data ?: return
        if (data.scheme == "atrium" && data.host == "setup") {
            val parsed = QrPayloadParser.parse(data.toString())
            if (parsed != null) {
                // Auch auf bereits konfigurierten Geräten öffnen: QR-Sharing = Setup neu ausfüllen
                showSetup = true
                scope.launch { deepLinkBus.emit(parsed) }
            }
        }
        // atrium://demo?interval=3&weather=1&exif=1 — debug only, for screenshot scripts
        if (data.scheme == "atrium" && data.host == "demo" && BuildConfig.DEBUG) {
            val exif = truthy(data.getQueryParameter("exif"))
            scope.launch {
                settingsRepository.update { s ->
                    s.copy(
                        demoMode = true,
                        displayIntervalSeconds = data.getQueryParameter("interval")?.toIntOrNull()
                            ?: s.displayIntervalSeconds,
                        showWeather = truthy(data.getQueryParameter("weather")) ?: s.showWeather,
                        photoInfo = when (exif) {
                            true -> PhotoInfo.MINIMAL
                            false -> PhotoInfo.OFF
                            null -> s.photoInfo
                        },
                    )
                }
            }
        }
    }

    private fun truthy(value: String?): Boolean? = when (value) {
        "1", "true" -> true
        "0", "false" -> false
        else -> null
    }
}
