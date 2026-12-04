package app.atrium.feature.settings

import android.content.ActivityNotFoundException
import android.content.Intent
import android.provider.Settings as AndroidSettings
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.clip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.atrium.core.designsystem.LocalWindowWidthSizeClass
import app.atrium.core.model.DiscoveredServer
import com.composables.icons.lucide.R as LucideR

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SetupScreen(
    viewModel: SetupViewModel = hiltViewModel(),
    onFinished: () -> Unit,
    onStartDemo: (() -> Unit)? = null,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showQrScanner by remember { mutableStateOf(false) }
    BackHandler(enabled = state.step != SetupStep.SERVER) { viewModel.back() }

    val isWide = LocalWindowWidthSizeClass.current >= WindowWidthSizeClass.Expanded

    Scaffold { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            if (isWide) {
                // Tablet: two-pane — brand + step overview left, form right
                Row(Modifier.fillMaxSize()) {
                    SetupIntroPanel(
                        step = state.step,
                        modifier = Modifier.width(380.dp).fillMaxHeight(),
                    )
                    Box(Modifier.weight(1f).fillMaxHeight()) {
                        SetupBody(
                            state = state,
                            viewModel = viewModel,
                            onFinished = onFinished,
                            onScanQr = { showQrScanner = true },
                            onStartDemo = onStartDemo,
                            showHeadline = false,
                            modifier = Modifier
                                .widthIn(max = 520.dp)
                                .align(Alignment.TopCenter)
                                .padding(horizontal = 48.dp, vertical = 48.dp)
                                .verticalScroll(rememberScrollState()),
                        )
                    }
                }
            } else {
                SetupBody(
                    state = state,
                    viewModel = viewModel,
                    onFinished = onFinished,
                    onScanQr = { showQrScanner = true },
                    onStartDemo = onStartDemo,
                    showHeadline = true,
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxHeight()
                        .align(Alignment.TopCenter)
                        .padding(horizontal = 24.dp, vertical = 16.dp)
                        .verticalScroll(rememberScrollState()),
                )
            }
        }
    }

    if (showQrScanner) {
        ModalBottomSheet(onDismissRequest = { showQrScanner = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    text = stringResource(R.string.setup_qr_dialog_title),
                    style = MaterialTheme.typography.headlineSmallEmphasized,
                )
                Box(Modifier.fillMaxWidth().aspectRatio(1f).clip(MaterialTheme.shapes.large)) {
                    QrScanner(
                        onResult = { raw ->
                            viewModel.onQrScanned(raw)
                            showQrScanner = false
                        },
                        onDismiss = { showQrScanner = false },
                    )
                }
            }
        }
    }
}

@Composable
private fun SetupBody(
    state: SetupViewModel.UiState,
    viewModel: SetupViewModel,
    onFinished: () -> Unit,
    onScanQr: () -> Unit,
    onStartDemo: (() -> Unit)?,
    showHeadline: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        StepHeader(step = state.step, showHeadline = showHeadline)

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

        when (state.step) {
            SetupStep.SERVER -> ServerStep(
                state = state,
                viewModel = viewModel,
                onScanQr = onScanQr,
            )
            SetupStep.API_KEY -> ApiKeyStep(state = state, viewModel = viewModel)
            SetupStep.CONNECT -> ConnectStep(state = state, viewModel = viewModel)
            SetupStep.SCREENSAVER -> ScreensaverStep(
                connectedInfo = state.connectedInfo,
                onFinished = onFinished,
            )
        }

        onStartDemo?.let { startDemo ->
            if (state.step == SetupStep.SERVER) {
                TextButton(onClick = startDemo, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.setup_demo_start))
                }
            }
        }
    }
}

@Composable
private fun SetupIntroPanel(
    step: SetupStep,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(horizontal = 40.dp, vertical = 48.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AtriumLogo(size = 32.dp)
            Text(
                "atrium",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Text(
            text = stringResource(R.string.setup_intro_tagline),
            style = MaterialTheme.typography.displaySmall,
        )
        Text(
            text = stringResource(R.string.setup_intro_body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.weight(1f))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SetupStep.entries.forEachIndexed { index, s ->
                StepListItem(step = s, current = s == step, done = index < step.ordinal)
            }
        }
    }
}

@Composable
private fun StepListItem(step: SetupStep, current: Boolean, done: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        when {
            done -> Icon(
                painterResource(LucideR.drawable.lucide_ic_circle_check),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            current -> Box(
                modifier = Modifier
                    .size(24.dp)
                    .background(MaterialTheme.colorScheme.primary, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "${step.ordinal + 1}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            }
            else -> Icon(
                painterResource(LucideR.drawable.lucide_ic_circle),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline,
            )
        }
        Text(
            text = stringResource(step.titleRes),
            style = if (current) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge,
            color = if (current) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun StepHeader(step: SetupStep, showHeadline: Boolean = true) {
    val steps = SetupStep.entries
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (showHeadline) {
            Text(stringResource(R.string.setup_headline), style = MaterialTheme.typography.headlineMedium)
        }
        Text(
            text = stringResource(R.string.setup_step_label, step.ordinal + 1, steps.size, stringResource(step.titleRes)),
            style = if (showHeadline) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        LinearWavyProgressIndicator(
            progress = { (step.ordinal + 1).toFloat() / steps.size },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun ServerStep(
    state: SetupViewModel.UiState,
    viewModel: SetupViewModel,
    onScanQr: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = stringResource(R.string.setup_server_intro),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
            value = state.serverUrl,
            onValueChange = viewModel::onServerUrlChange,
            label = { Text(stringResource(R.string.setup_server_url_label)) },
            placeholder = { Text("https://immich.example.com") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            isError = state.serverUrlError != null,
            supportingText = {
                state.serverUrlError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                }
            },
            leadingIcon = {
                Icon(painterResource(LucideR.drawable.lucide_ic_server), contentDescription = null)
            },
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedButton(
            onClick = viewModel::scanNetwork,
            enabled = !state.scanning,
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (state.scanning) {
                CircularProgressIndicator(
                    modifier = Modifier.size(ButtonDefaults.IconSize),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.primary,
                )
            } else {
                Icon(painterResource(LucideR.drawable.lucide_ic_wifi), contentDescription = null)
                Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                Text(stringResource(R.string.setup_search_network))
            }
        }
        if (state.discovered.isNotEmpty()) {
            Text(stringResource(R.string.setup_discovered_servers), style = MaterialTheme.typography.titleSmall)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                state.discovered.forEach { server ->
                    DiscoveredServerRow(server = server, onClick = { viewModel.selectDiscovered(server) })
                }
            }
        }
        TextButton(onClick = onScanQr, modifier = Modifier.fillMaxWidth()) {
            Icon(painterResource(LucideR.drawable.lucide_ic_qr_code), contentDescription = null)
            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
            Text(stringResource(R.string.setup_scan_qr))
        }
        Button(onClick = viewModel::nextFromServer, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.setup_continue))
            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
            Icon(painterResource(LucideR.drawable.lucide_ic_arrow_right), contentDescription = null)
        }
    }
}

@Composable
private fun ApiKeyStep(
    state: SetupViewModel.UiState,
    viewModel: SetupViewModel,
) {
    var visible by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = stringResource(R.string.setup_api_key_intro),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = stringResource(R.string.setup_scopes_required),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        OutlinedTextField(
            value = state.apiKey,
            onValueChange = viewModel::onApiKeyChange,
            label = { Text(stringResource(R.string.setup_api_key_label)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { visible = !visible }) {
                    Icon(
                        painterResource(if (visible) LucideR.drawable.lucide_ic_eye_off else LucideR.drawable.lucide_ic_eye),
                        contentDescription = stringResource(
                            if (visible) R.string.setup_hide_key else R.string.setup_show_key,
                        ),
                    )
                }
            },
            leadingIcon = {
                Icon(painterResource(LucideR.drawable.lucide_ic_key), contentDescription = null)
            },
            isError = state.apiKeyError != null,
            supportingText = {
                state.apiKeyError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = viewModel::back) { Text(stringResource(R.string.setup_back)) }
            Button(onClick = viewModel::nextFromApiKey, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.setup_continue))
                Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                Icon(painterResource(LucideR.drawable.lucide_ic_arrow_right), contentDescription = null)
            }
        }
    }
}

@Composable
private fun ConnectStep(
    state: SetupViewModel.UiState,
    viewModel: SetupViewModel,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.setup_review_connect), style = MaterialTheme.typography.titleMedium)
        Text(stringResource(R.string.setup_server_line, state.serverUrl), style = MaterialTheme.typography.bodyLarge)
        Text(stringResource(R.string.setup_api_key_line, viewModel.maskedApiKey()), style = MaterialTheme.typography.bodyLarge)
        Button(
            onClick = viewModel::validateAndSave,
            enabled = !state.validating,
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (state.validating) {
                CircularProgressIndicator(
                    modifier = Modifier.size(ButtonDefaults.IconSize),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            } else {
                Text(stringResource(R.string.setup_connect))
                Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                Icon(painterResource(LucideR.drawable.lucide_ic_arrow_right), contentDescription = null)
            }
        }
        OutlinedButton(onClick = viewModel::back, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.setup_back))
        }
    }
}

@Composable
private fun ScreensaverStep(
    connectedInfo: String?,
    onFinished: () -> Unit,
) {
    val context = LocalContext.current
    var openFailed by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Icon(
            painterResource(LucideR.drawable.lucide_ic_tv),
            contentDescription = null,
            modifier = Modifier.size(48.dp),
            tint = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = stringResource(R.string.setup_connected, connectedInfo?.let { " — $it" } ?: ""),
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            text = stringResource(R.string.setup_screensaver_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Button(
            onClick = {
                openFailed = runCatching {
                    context.startActivity(Intent(AndroidSettings.ACTION_DREAM_SETTINGS))
                }.isFailure
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.setup_open_screensaver_settings))
        }
        if (openFailed) {
            Text(
                text = stringResource(R.string.setup_screensaver_open_failed),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        Text(
            text = stringResource(R.string.setup_menu_path_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Button(onClick = onFinished, modifier = Modifier.fillMaxWidth()) {
            Icon(painterResource(LucideR.drawable.lucide_ic_play), contentDescription = null)
            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
            Text(stringResource(R.string.setup_start_player))
        }
        TextButton(onClick = onFinished, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.setup_skip))
        }
    }
}

@Composable
private fun DiscoveredServerRow(
    server: DiscoveredServer,
    onClick: () -> Unit,
) {
    OutlinedButton(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth()) {
            Text(server.url, style = MaterialTheme.typography.bodyLarge)
            Text(
                "${server.host} · Immich ${server.version}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
