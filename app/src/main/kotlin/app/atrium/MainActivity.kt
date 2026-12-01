package app.atrium

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.exoplayer.ExoPlayer
import app.atrium.core.common.DeepLinkBus
import app.atrium.core.designsystem.AtriumTheme
import app.atrium.core.media.ImmichMediaFactory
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

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleDeepLink(intent)
        enableEdgeToEdge()
        setContent {
            AtriumTheme {
                val config by configRepository.serverConfig.collectAsStateWithLifecycle()
                var showSettings by remember { mutableStateOf(false) }
                Surface(modifier = Modifier.fillMaxSize()) {
                    when {
                        config == null -> SetupScreen()
                        showSettings -> SettingsScreen(onClose = { showSettings = false })
                        else -> PlayerScreen(
                            onOpenSettings = { showSettings = true },
                            mediaFactory = mediaFactory,
                            exoPlayer = exoPlayer,
                        )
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
        exoPlayer.release()
        scope.cancel()
        super.onDestroy()
    }

    private fun handleDeepLink(intent: Intent?) {
        val data = intent?.data ?: return
        if (data.scheme == "atrium" && data.host == "setup") {
            val parsed = QrPayloadParser.parse(data.toString())
            if (parsed != null) {
                scope.launch { deepLinkBus.emit(parsed) }
            }
        }
    }
}
