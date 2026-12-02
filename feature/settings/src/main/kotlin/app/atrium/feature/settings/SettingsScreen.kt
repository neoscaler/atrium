package app.atrium.feature.settings

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings as AndroidSettings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.atrium.core.designsystem.localizedText
import app.atrium.core.model.Album
import app.atrium.core.model.AppError
import app.atrium.core.model.AppSettings
import app.atrium.core.model.DisplaySource
import app.atrium.core.model.Person
import com.composables.icons.lucide.R as LucideR

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
fun SettingsScreen(
    onClose: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
    showDemoToggle: Boolean = false,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isWide = calculateWindowSizeClass(androidx.compose.ui.platform.LocalContext.current as android.app.Activity)
        .widthSizeClass >= WindowWidthSizeClass.Expanded

    val content: @Composable (Modifier) -> Unit = { modifier ->
        SettingsContent(
            settings = state.settings,
            serverUrl = state.serverUrl,
            config = state.config,
            albums = state.albums,
            people = state.people,
            catalogLoading = state.catalogLoading,
            catalogError = state.catalogError,
            showDemoToggle = showDemoToggle,
            onUpdate = viewModel::update,
            onDisconnect = viewModel::disconnect,
            onReloadCatalog = viewModel::loadCatalog,
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
        )
    }

    if (isWide) {
        // Tablet: Scaffold handles status-bar inset, rail on the left
        Scaffold(
            topBar = {
                TopAppBar(title = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        AtriumLogo(size = 28.dp)
                        Text(stringResource(R.string.settings_title), style = MaterialTheme.typography.headlineSmall)
                    }
                })
            },
        ) { padding ->
            Row(Modifier.fillMaxSize().padding(padding)) {
                NavigationRail {
                    AtriumLogo(modifier = Modifier.padding(vertical = 24.dp))
                    NavigationRailItem(
                        selected = true,
                        onClick = onClose,
                        icon = { Icon(painterResource(LucideR.drawable.lucide_ic_arrow_left), contentDescription = stringResource(R.string.nav_back)) },
                        label = { Text(stringResource(R.string.nav_back)) },
                    )
                }
                content(Modifier.weight(1f))
            }
        }
    } else {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            AtriumLogo(size = 28.dp)
                            Text(stringResource(R.string.settings_title), style = MaterialTheme.typography.headlineSmall)
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onClose) {
                            Icon(painterResource(LucideR.drawable.lucide_ic_arrow_left), contentDescription = stringResource(R.string.nav_back))
                        }
                    },
                )
            },
        ) { padding ->
            content(Modifier.padding(padding))
        }
    }
}

@Composable
private fun SettingsContent(
    settings: AppSettings,
    serverUrl: String?,
    config: app.atrium.core.model.ServerConfig?,
    albums: List<Album>,
    people: List<Person>,
    catalogLoading: Boolean,
    catalogError: AppError?,
    showDemoToggle: Boolean,
    onUpdate: ((AppSettings) -> AppSettings) -> Unit,
    onDisconnect: () -> Unit,
    onReloadCatalog: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showAlbumPicker by remember { mutableStateOf(false) }
    var showPersonPicker by remember { mutableStateOf(false) }
    var showQrShare by remember { mutableStateOf(false) }
    var showDisconnectConfirm by remember { mutableStateOf(false) }
    var showLocationRationale by remember { mutableStateOf(false) }
    var showLocationDenied by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val activity = context as? ComponentActivity
    val versionName = remember {
        runCatching {
            val info = if (android.os.Build.VERSION.SDK_INT >= 33) {
                context.packageManager.getPackageInfo(
                    context.packageName,
                    PackageManager.PackageInfoFlags.of(0L),
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(context.packageName, 0)
            }
            info.versionName
        }.getOrElse { null }
    }
    val locationPermissions = arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION,
    )
    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            onUpdate { s -> s.copy(showWeather = true) }
        } else if (activity != null && !ActivityCompat.shouldShowRequestPermissionRationale(
                activity, Manifest.permission.ACCESS_FINE_LOCATION,
            )
        ) {
            // "Don't ask again" — einziger Weg führt über die App-Systemeinstellungen
            showLocationDenied = true
        } else {
            showLocationDenied = true
        }
    }

    fun locationGranted(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED

    fun enableWeather() {
        when {
            locationGranted() -> onUpdate { s -> s.copy(showWeather = true) }
            activity != null && ActivityCompat.shouldShowRequestPermissionRationale(
                activity, Manifest.permission.ACCESS_FINE_LOCATION,
            ) -> showLocationRationale = true
            else -> locationLauncher.launch(locationPermissions)
        }
    }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionCard(stringResource(R.string.settings_server_section)) {
            Text(
                serverUrl ?: stringResource(R.string.settings_not_connected),
                style = MaterialTheme.typography.bodyLarge,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(onClick = { showDisconnectConfirm = true }) {
                    Text(stringResource(R.string.settings_disconnect))
                }
                OutlinedButton(onClick = { showQrShare = true }) {
                    Text(stringResource(R.string.settings_share_qr))
                }
            }
            Text(
                text = stringResource(R.string.settings_screensaver_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (showDemoToggle) {
                ToggleRow(stringResource(R.string.settings_demo_mode), settings.demoMode) {
                    onUpdate { s -> s.copy(demoMode = it) }
                }
            }
        }

        SectionCard(stringResource(R.string.settings_sources_section)) {
            val allSelected = DisplaySource.ALL in settings.sources
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DisplaySource.entries.forEach { source ->
                    androidx.compose.material3.FilterChip(
                        selected = source in settings.sources,
                        onClick = {
                            onUpdate { s ->
                                // ALL und die Einzeltypen schliessen sich gegenseitig aus
                                val base = when {
                                    source == DisplaySource.ALL && DisplaySource.ALL !in s.sources ->
                                        s.sources - setOf(DisplaySource.ALBUMS, DisplaySource.PEOPLE, DisplaySource.FAVORITES)
                                    source != DisplaySource.ALL -> s.sources - DisplaySource.ALL
                                    else -> s.sources
                                }
                                s.copy(sources = if (source in s.sources) base - source else base + source)
                            }
                        },
                        label = { Text(stringResource(sourceLabelRes(source))) },
                    )
                }
            }
            if (allSelected) {
                Text(
                    text = stringResource(R.string.settings_all_covers_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (DisplaySource.ALBUMS in settings.sources) {
                OutlinedButton(onClick = { showAlbumPicker = true }) {
                    Text(
                        if (settings.albumIds.isEmpty()) {
                            stringResource(R.string.settings_select_albums_all)
                        } else {
                            stringResource(R.string.settings_select_albums_n, settings.albumIds.size)
                        },
                    )
                }
            }
            if (DisplaySource.PEOPLE in settings.sources) {
                OutlinedButton(onClick = { showPersonPicker = true }) {
                    Text(
                        if (settings.personIds.isEmpty()) {
                            stringResource(R.string.settings_select_people_all)
                        } else {
                            stringResource(R.string.settings_select_people_n, settings.personIds.size)
                        },
                    )
                }
            }
            if (catalogLoading) Text(stringResource(R.string.settings_catalog_loading), style = MaterialTheme.typography.bodyMedium)
            catalogError?.let {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(it.localizedText(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                    TextButton(onClick = onReloadCatalog) { Text(stringResource(R.string.settings_retry)) }
                }
            }
        }

        SectionCard(stringResource(R.string.settings_display_section)) {
            Text(
                stringResource(R.string.settings_interval, settings.displayIntervalSeconds),
                style = MaterialTheme.typography.bodyLarge,
            )
            Slider(
                value = settings.displayIntervalSeconds.toFloat(),
                onValueChange = { onUpdate { s -> s.copy(displayIntervalSeconds = it.toInt().coerceIn(5, 120)) } },
                valueRange = 5f..120f,
                steps = 22,
                modifier = Modifier.fillMaxWidth(),
            )
            ToggleRow(stringResource(R.string.settings_shuffle), settings.shuffle) { onUpdate { s -> s.copy(shuffle = it) } }
            ToggleRow(stringResource(R.string.settings_crossfade), settings.crossfadeEnabled) { onUpdate { s -> s.copy(crossfadeEnabled = it) } }
            ToggleRow(stringResource(R.string.settings_ken_burns), settings.kenBurnsEnabled) { onUpdate { s -> s.copy(kenBurnsEnabled = it) } }
            ToggleRow(stringResource(R.string.settings_videos), settings.showVideos) { onUpdate { s -> s.copy(showVideos = it) } }
        }

        SectionCard(stringResource(R.string.settings_overlays_section)) {
            ToggleRow(stringResource(R.string.settings_clock), settings.showClock) { onUpdate { s -> s.copy(showClock = it) } }
            ToggleRow(stringResource(R.string.settings_exif), settings.showExif) { onUpdate { s -> s.copy(showExif = it) } }
            ToggleRow(stringResource(R.string.settings_memory_badge), settings.showMemoryBadge) { onUpdate { s -> s.copy(showMemoryBadge = it) } }
            ToggleRow(stringResource(R.string.settings_weather), settings.showWeather) { checked ->
                if (checked) enableWeather() else onUpdate { s -> s.copy(showWeather = false) }
            }
            if (settings.showWeather) {
                Text(
                    text = stringResource(R.string.settings_weather_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Text(
            text = "atrium ${versionName ?: "debug"}",
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

    if (showQrShare) {
        val cfg = config
        AlertDialog(
            onDismissRequest = { showQrShare = false },
            title = { Text(stringResource(R.string.settings_qr_dialog_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (cfg != null) {
                        QrCodeImage(
                            content = QrPayloadParser.buildLink(cfg.baseUrl, cfg.apiKey),
                        )
                        Text(
                            text = stringResource(R.string.settings_qr_warning),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    } else {
                        Text(stringResource(R.string.settings_not_connected))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showQrShare = false }) { Text(stringResource(R.string.settings_close)) }
            },
        )
    }

    if (showDisconnectConfirm) {
        AlertDialog(
            onDismissRequest = { showDisconnectConfirm = false },
            title = { Text(stringResource(R.string.settings_disconnect)) },
            text = { Text(stringResource(R.string.settings_disconnect_confirm_text)) },
            confirmButton = {
                TextButton(onClick = {
                    showDisconnectConfirm = false
                    onDisconnect()
                }) { Text(stringResource(R.string.settings_disconnect)) }
            },
            dismissButton = {
                TextButton(onClick = { showDisconnectConfirm = false }) { Text(stringResource(R.string.settings_cancel)) }
            },
        )
    }

    if (showLocationRationale) {
        AlertDialog(
            onDismissRequest = { showLocationRationale = false },
            title = { Text(stringResource(R.string.settings_loc_rationale_title)) },
            text = { Text(stringResource(R.string.settings_loc_rationale_text)) },
            confirmButton = {
                TextButton(onClick = {
                    showLocationRationale = false
                    locationLauncher.launch(locationPermissions)
                }) { Text(stringResource(R.string.settings_allow)) }
            },
            dismissButton = {
                TextButton(onClick = { showLocationRationale = false }) { Text(stringResource(R.string.settings_cancel)) }
            },
        )
    }

    if (showLocationDenied) {
        AlertDialog(
            onDismissRequest = { showLocationDenied = false },
            title = { Text(stringResource(R.string.settings_loc_denied_title)) },
            text = { Text(stringResource(R.string.settings_loc_denied_text)) },
            confirmButton = {
                TextButton(onClick = {
                    showLocationDenied = false
                    context.startActivity(
                        Intent(
                            AndroidSettings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.fromParts("package", context.packageName, null),
                        ),
                    )
                }) { Text(stringResource(R.string.settings_open_system_settings)) }
            },
            dismissButton = {
                TextButton(onClick = { showLocationDenied = false }) { Text(stringResource(R.string.settings_cancel)) }
            },
        )
    }

    if (showAlbumPicker) {
        PickerDialog(
            title = stringResource(R.string.picker_albums_title),
            items = albums.map { it.id to it.name },
            selected = settings.albumIds,
            onConfirm = { onUpdate { s -> s.copy(albumIds = it) } },
            onDismiss = { showAlbumPicker = false },
        )
    }
    if (showPersonPicker) {
        PickerDialog(
            title = stringResource(R.string.picker_people_title),
            items = people.map { it.id to (it.name ?: it.id.take(8)) },
            selected = settings.personIds,
            onConfirm = { onUpdate { s -> s.copy(personIds = it) } },
            onDismiss = { showPersonPicker = false },
        )
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            content()
        }
    }
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PickerDialog(
    title: String,
    items: List<Pair<String, String>>,
    selected: Set<String>,
    onConfirm: (Set<String>) -> Unit,
    onDismiss: () -> Unit,
) {
    var selection by remember { mutableStateOf(selected) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (items.isEmpty()) {
                    item { Text(stringResource(R.string.picker_no_entries)) }
                }
                items(items, key = { it.first }) { (id, label) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = id in selection,
                            onCheckedChange = { checked ->
                                selection = if (checked) selection + id else selection - id
                            },
                        )
                        Text(label)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(selection); onDismiss() }) {
                Text(stringResource(R.string.picker_apply))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.settings_cancel)) }
        },
    )
}

private fun sourceLabelRes(source: DisplaySource): Int = when (source) {
    DisplaySource.ALL -> R.string.source_all
    DisplaySource.ALBUMS -> R.string.source_albums
    DisplaySource.PEOPLE -> R.string.source_people
    DisplaySource.FAVORITES -> R.string.source_favorites
    DisplaySource.MEMORIES -> R.string.source_memories
}

@Composable
private fun QrCodeImage(
    content: String,
    sizePx: Int = 512,
    modifier: Modifier = Modifier,
) {
    val matrix = remember(content) {
        com.google.zxing.qrcode.QRCodeWriter().encode(
            content,
            com.google.zxing.BarcodeFormat.QR_CODE,
            sizePx,
            sizePx,
        )
    }
    val bitmap = remember(content) {
        android.graphics.Bitmap.createBitmap(sizePx, sizePx, android.graphics.Bitmap.Config.ARGB_8888).apply {
            for (x in 0 until sizePx) {
                for (y in 0 until sizePx) {
                    setPixel(x, y, if (matrix[x, y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE)
                }
            }
        }
    }
    Image(
        bitmap = bitmap.asImageBitmap(),
        contentDescription = stringResource(R.string.qr_code_content_desc),
        modifier = modifier.size(240.dp),
    )
}
