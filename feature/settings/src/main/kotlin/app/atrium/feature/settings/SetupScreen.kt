package app.atrium.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.atrium.core.model.DiscoveredServer
import com.composables.icons.lucide.R as LucideR

@Composable
fun SetupScreen(
    viewModel: SetupViewModel = hiltViewModel(),
    onStartDemo: (() -> Unit)? = null,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showQrScanner by remember { mutableStateOf(false) }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Set up atrium", style = MaterialTheme.typography.headlineMedium)
            Text(
                text = "Find the server URL and API key in Immich under " +
                    "Account settings → API keys. The key is stored only locally, " +
                    "encrypted.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            OutlinedTextField(
                value = state.serverUrl,
                onValueChange = viewModel::onServerUrlChange,
                label = { Text("Server-URL") },
                placeholder = { Text("https://immich.example.com") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                   ,
            )

            OutlinedTextField(
                value = state.apiKey,
                onValueChange = viewModel::onApiKeyChange,
                label = { Text("API-Key") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier
                    .fillMaxWidth()
                   ,
            )

            OutlinedButton(
                onClick = viewModel::scanNetwork,
                enabled = !state.scanning,
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (state.scanning) {
                    CircularProgressIndicator(strokeWidth = 2.dp)
                } else {
                    Text("Search for Immich on the network")
                }
            }

            if (state.discovered.isNotEmpty()) {
                Text("Discovered servers:", style = MaterialTheme.typography.titleSmall)
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    items(state.discovered, key = { it.url }) { server ->
                        DiscoveredServerRow(server = server, onClick = { viewModel.selectDiscovered(server) })
                    }
                }
            }

            Button(
                onClick = viewModel::validateAndSave,
                enabled = !state.validating,
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (state.validating) {
                    CircularProgressIndicator(strokeWidth = 2.dp)
                } else {
                    Text("Connect & save")
                }
            }

            TextButton(onClick = { showQrScanner = true }, modifier = Modifier.fillMaxWidth()) {
                Icon(painterResource(LucideR.drawable.lucide_ic_qr_code), contentDescription = null)
                Text("Scan QR code")
            }

            onStartDemo?.let { startDemo ->
                TextButton(onClick = startDemo, modifier = Modifier.fillMaxWidth()) {
                    Text("Demo-Modus mit Beispieldaten starten (nur Debug)")
                }
            }

            state.message?.let { message ->
                Text(
                    text = message,
                    color = if (state.isError) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }

    if (showQrScanner) {
        AlertDialog(
            onDismissRequest = { showQrScanner = false },
            title = { Text("Scan QR code") },
            text = {
                QrScanner(
                    onResult = { raw ->
                        viewModel.onQrScanned(raw)
                        showQrScanner = false
                    },
                    onDismiss = { showQrScanner = false },
                )
            },
            confirmButton = {},
        )
    }
}

@Composable
private fun DiscoveredServerRow(
    server: DiscoveredServer,
    onClick: () -> Unit,
) {
    OutlinedButton(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column {
            Text(server.url, style = MaterialTheme.typography.bodyLarge)
            Text(
                "${server.host} · Immich ${server.version}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
