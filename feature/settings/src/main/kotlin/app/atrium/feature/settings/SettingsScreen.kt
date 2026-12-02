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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.atrium.core.model.Album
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
                TopAppBar(title = { Text("Settings", style = MaterialTheme.typography.headlineSmall) })
            },
        ) { padding ->
            Row(Modifier.fillMaxSize().padding(padding)) {
                NavigationRail {
                    NavigationRailItem(
                        selected = true,
                        onClick = onClose,
                        icon = { Icon(painterResource(LucideR.drawable.lucide_ic_arrow_left), contentDescription = "Back") },
                        label = { Text("Back") },
                    )
                }
                content(Modifier.weight(1f))
            }
        }
    } else {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Settings", style = MaterialTheme.typography.headlineSmall) },
                    navigationIcon = {
                        IconButton(onClick = onClose) {
                            Icon(painterResource(LucideR.drawable.lucide_ic_arrow_left), contentDescription = "Back")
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
    catalogError: String?,
    showDemoToggle: Boolean,
    onUpdate: ((AppSettings) -> AppSettings) -> Unit,
    onDisconnect: () -> Unit,
    onReloadCatalog: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showAlbumPicker by remember { mutableStateOf(false) }
    var showPersonPicker by remember { mutableStateOf(false) }
    var showQrShare by remember { mutableStateOf(false) }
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
        SectionCard("Server") {
            Text(serverUrl ?: "not connected", style = MaterialTheme.typography.bodyLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(onClick = onDisconnect) {
                    Text("Disconnect")
                }
                OutlinedButton(onClick = { showQrShare = true }) {
                    Text("Share via QR")
                }
            }
            Text(
                text = "As screensaver (dock/charging): Android Settings → " +
                    "Display → Screensaver → select atrium.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (showDemoToggle) {
                ToggleRow("Demo-Modus (lokale Beispieldaten, ohne Immich)", settings.demoMode) {
                    onUpdate { s -> s.copy(demoMode = it) }
                }
            }
        }

        SectionCard("Sources") {
            val allSelected = DisplaySource.ALL in settings.sources
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DisplaySource.entries.forEach { source ->
                    val coveredByAll = allSelected && source != DisplaySource.ALL && source != DisplaySource.MEMORIES
                    androidx.compose.material3.FilterChip(
                        selected = source in settings.sources,
                        enabled = !coveredByAll,
                        onClick = {
                            onUpdate { s ->
                                if (source == DisplaySource.ALL && DisplaySource.ALL !in s.sources) {
                                    // ALL schliesst Alben/Personen/Favoriten aus
                                    s.copy(
                                        sources = s.sources - setOf(
                                            DisplaySource.ALBUMS,
                                            DisplaySource.PEOPLE,
                                            DisplaySource.FAVORITES,
                                        ) + DisplaySource.ALL,
                                    )
                                } else {
                                    s.copy(sources = if (source in s.sources) s.sources - source else s.sources + source)
                                }
                            }
                        },
                        label = { Text(sourceLabel(source)) },
                    )
                }
            }
            if (allSelected) {
                Text(
                    text = "All covers albums, people and favorites. Memories can be added on top.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (DisplaySource.ALBUMS in settings.sources) {
                OutlinedButton(onClick = { showAlbumPicker = true }) {
                    Text(if (settings.albumIds.isEmpty()) "Select albums (all)" else "Select albums (${settings.albumIds.size})")
                }
            }
            if (DisplaySource.PEOPLE in settings.sources) {
                OutlinedButton(onClick = { showPersonPicker = true }) {
                    Text(if (settings.personIds.isEmpty()) "Select people (all)" else "Select people (${settings.personIds.size})")
                }
            }
            if (catalogLoading) Text("Loading albums/people …", style = MaterialTheme.typography.bodyMedium)
            catalogError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium) }
        }

        SectionCard("Display") {
            Text("Interval: ${settings.displayIntervalSeconds} s", style = MaterialTheme.typography.bodyLarge)
            Slider(
                value = settings.displayIntervalSeconds.toFloat(),
                onValueChange = { onUpdate { s -> s.copy(displayIntervalSeconds = it.toInt().coerceIn(5, 120)) } },
                valueRange = 5f..120f,
                steps = 22,
                modifier = Modifier.fillMaxWidth(),
            )
            ToggleRow("Shuffle", settings.shuffle) { onUpdate { s -> s.copy(shuffle = it) } }
            ToggleRow("Crossfade", settings.crossfadeEnabled) { onUpdate { s -> s.copy(crossfadeEnabled = it) } }
            ToggleRow("Ken Burns effect", settings.kenBurnsEnabled) { onUpdate { s -> s.copy(kenBurnsEnabled = it) } }
        }

        SectionCard("Overlays") {
            ToggleRow("Clock & date", settings.showClock) { onUpdate { s -> s.copy(showClock = it) } }
            ToggleRow("Location & EXIF", settings.showExif) { onUpdate { s -> s.copy(showExif = it) } }
            ToggleRow("Memory badge", settings.showMemoryBadge) { onUpdate { s -> s.copy(showMemoryBadge = it) } }
            ToggleRow("Weather", settings.showWeather) { checked ->
                if (checked) enableWeather() else onUpdate { s -> s.copy(showWeather = false) }
            }
            if (settings.showWeather) {
                Text(
                    text = "Uses the tablet's current location (location permission required).",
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
            title = { Text("Config via QR") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (cfg != null) {
                        QrCodeImage(
                            content = "atrium://setup?server=" +
                                java.net.URLEncoder.encode(cfg.baseUrl, "UTF-8") +
                                "&key=" + java.net.URLEncoder.encode(cfg.apiKey, "UTF-8"),
                        )
                        Text(
                            text = "Contains server URL AND API key in plain text. Scan only on your own devices.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    } else {
                        Text("Not connected.")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showQrShare = false }) { Text("Close") }
            },
        )
    }

    if (showLocationRationale) {
        AlertDialog(
            onDismissRequest = { showLocationRationale = false },
            title = { Text("Location for weather") },
            text = { Text("Weather is shown for the tablet's current location. Allow location access?") },
            confirmButton = {
                TextButton(onClick = {
                    showLocationRationale = false
                    locationLauncher.launch(locationPermissions)
                }) { Text("Allow") }
            },
            dismissButton = {
                TextButton(onClick = { showLocationRationale = false }) { Text("Cancel") }
            },
        )
    }

    if (showLocationDenied) {
        AlertDialog(
            onDismissRequest = { showLocationDenied = false },
            title = { Text("Location permission denied") },
            text = { Text("Weather needs the location permission and stays off. Grant it in the system settings if you change your mind.") },
            confirmButton = {
                TextButton(onClick = {
                    showLocationDenied = false
                    context.startActivity(
                        Intent(
                            AndroidSettings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.fromParts("package", context.packageName, null),
                        ),
                    )
                }) { Text("Open settings") }
            },
            dismissButton = {
                TextButton(onClick = { showLocationDenied = false }) { Text("Cancel") }
            },
        )
    }

    if (showAlbumPicker) {
        PickerDialog(
            title = "Select albums",
            items = albums.map { it.id to it.name },
            selected = settings.albumIds,
            onConfirm = { onUpdate { s -> s.copy(albumIds = it) } },
            onDismiss = { showAlbumPicker = false },
        )
    }
    if (showPersonPicker) {
        PickerDialog(
            title = "Select people",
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
                    item { Text("No entries found.") }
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
                Text("Apply")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

private fun sourceLabel(source: DisplaySource): String = when (source) {
    DisplaySource.ALL -> "All"
    DisplaySource.ALBUMS -> "Albums"
    DisplaySource.PEOPLE -> "People"
    DisplaySource.FAVORITES -> "Favorites"
    DisplaySource.MEMORIES -> "Memories"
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
        contentDescription = "QR code",
        modifier = modifier.size(240.dp),
    )
}
