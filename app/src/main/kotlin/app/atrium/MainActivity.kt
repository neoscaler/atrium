package app.atrium

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.atrium.core.common.DeepLinkBus
import app.atrium.core.designsystem.AtriumTheme
import app.atrium.core.model.ServerConfig
import app.atrium.domain.SecureConfigRepository
import app.atrium.feature.settings.QrPayloadParser
import app.atrium.feature.settings.SetupScreen
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var configRepository: SecureConfigRepository

    @Inject
    lateinit var deepLinkBus: DeepLinkBus

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleDeepLink(intent)
        enableEdgeToEdge()
        setContent {
            AtriumTheme {
                val config by configRepository.serverConfig.collectAsStateWithLifecycle()
                Surface(modifier = Modifier.fillMaxSize()) {
                    if (config == null) {
                        SetupScreen()
                    } else {
                        HomeScreen(
                            config = config!!,
                            onLogout = { scope.launch { configRepository.clear() } },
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

@Composable
private fun HomeScreen(
    config: ServerConfig,
    onLogout: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Atrium", style = MaterialTheme.typography.headlineMedium)
        Text("Verbunden mit ${config.baseUrl}", style = MaterialTheme.typography.bodyLarge)
        Text(
            "Player folgt in Phase 3.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Button(onClick = onLogout) { Text("Verbindung trennen") }
    }
}
