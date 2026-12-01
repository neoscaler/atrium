package app.atrium.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import app.atrium.core.model.Album
import app.atrium.core.model.AppSettings
import app.atrium.core.model.DisplaySource
import app.atrium.core.model.Person

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
fun SettingsScreen(
    onClose: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val settings = state.settings
    val isWide = calculateWindowSizeClass(androidx.compose.ui.platform.LocalContext.current as android.app.Activity)
        .widthSizeClass >= WindowWidthSizeClass.Expanded

    val content: @Composable () -> Unit = {
        SettingsContent(
            settings = settings,
            serverUrl = state.serverUrl,
            config = state.config,
            albums = state.albums,
            people = state.people,
            catalogLoading = state.catalogLoading,
            catalogError = state.catalogError,
            onUpdate = viewModel::update,
            onDisconnect = viewModel::disconnect,
            onReloadCatalog = viewModel::loadCatalog,
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
        )
    }

    if (isWide) {
        // Tablet: Navigation Rail + Content (Zwei-Spalten-Feeling)
        Row(Modifier.fillMaxSize()) {
            NavigationRail {
                NavigationRailItem(
                    selected = true,
                    onClick = onClose,
                    icon = { Icon(Icons.Default.ArrowBack, contentDescription = "Zurück") },
                    label = { Text("Player") },
                )
            }
            Column(Modifier.weight(1f)) {
                TopAppBar(title = { Text("Atrium Einstellungen", style = MaterialTheme.typography.headlineSmall) })
                content()
            }
        }
    } else {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Einstellungen", style = MaterialTheme.typography.headlineSmall) },
                    navigationIcon = {
                        IconButton(onClick = onClose) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Zurück")
                        }
                    },
                )
            },
        ) { padding ->
            Column(Modifier.padding(padding)) { content() }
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
    onUpdate: ((AppSettings) -> AppSettings) -> Unit,
    onDisconnect: () -> Unit,
    onReloadCatalog: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showAlbumPicker by remember { mutableStateOf(false) }
    var showPersonPicker by remember { mutableStateOf(false) }
    var showQrShare by remember { mutableStateOf(false) }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(24.dp)) {
        // Server
        SectionTitle("Server")
        Text(serverUrl ?: "nicht verbunden", style = MaterialTheme.typography.bodyLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            androidx.compose.material3.FilledTonalButton(onClick = onDisconnect) {
                Text("Verbindung trennen")
            }
            androidx.compose.material3.OutlinedButton(onClick = { showQrShare = true }) {
                Text("Per QR teilen")
            }
        }
        Text(
            text = "Als Bildschirmschoner (Dock/Laden): Android-Einstellungen → " +
                "Display → Bildschirmschoner → Atrium wählen.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        // Quellen
        SectionTitle("Quellen")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DisplaySource.entries.forEach { source ->
                FilterChip(
                    selected = source in settings.sources,
                    onClick = {
                        onUpdate { s ->
                            s.copy(sources = if (source in s.sources) s.sources - source else s.sources + source)
                        }
                    },
                    label = { Text(sourceLabel(source)) },
                )
            }
        }
        if (DisplaySource.ALBUMS in settings.sources) {
            androidx.compose.material3.OutlinedButton(onClick = { showAlbumPicker = true }) {
                Text(if (settings.albumIds.isEmpty()) "Alben wählen (alle)" else "Alben wählen (${settings.albumIds.size})")
            }
        }
        if (DisplaySource.PEOPLE in settings.sources) {
            androidx.compose.material3.OutlinedButton(onClick = { showPersonPicker = true }) {
                Text(if (settings.personIds.isEmpty()) "Personen wählen (alle)" else "Personen wählen (${settings.personIds.size})")
            }
        }
        if (catalogLoading) Text("Lade Alben/Personen …", style = MaterialTheme.typography.bodyMedium)
        catalogError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium) }

        // Anzeige
        SectionTitle("Anzeige")
        Text("Intervall: ${settings.displayIntervalSeconds} s", style = MaterialTheme.typography.bodyLarge)
        Slider(
            value = settings.displayIntervalSeconds.toFloat(),
            onValueChange = { onUpdate { s -> s.copy(displayIntervalSeconds = it.toInt().coerceIn(5, 120)) } },
            valueRange = 5f..120f,
            steps = 22,
            modifier = Modifier.fillMaxWidth(),
        )
        ToggleRow("Zufällige Reihenfolge", settings.shuffle) { onUpdate { s -> s.copy(shuffle = it) } }
        ToggleRow("Crossfade", settings.crossfadeEnabled) { onUpdate { s -> s.copy(crossfadeEnabled = it) } }
        ToggleRow("Ken-Burns-Effekt", settings.kenBurnsEnabled) { onUpdate { s -> s.copy(kenBurnsEnabled = it) } }

        // Overlays
        SectionTitle("Overlays")
        ToggleRow("Uhr & Datum", settings.showClock) { onUpdate { s -> s.copy(showClock = it) } }
        ToggleRow("Aufnahmeort & EXIF", settings.showExif) { onUpdate { s -> s.copy(showExif = it) } }
        ToggleRow("Erinnerungs-Badge", settings.showMemoryBadge) { onUpdate { s -> s.copy(showMemoryBadge = it) } }
        ToggleRow("Wetter", settings.showWeather) {
            onUpdate { s -> s.copy(showWeather = it) }
        }
        if (settings.showWeather) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                androidx.compose.material3.OutlinedTextField(
                    value = settings.weatherLatitude?.toString() ?: "",
                    onValueChange = { v -> onUpdate { s -> s.copy(weatherLatitude = v.toDoubleOrNull()) } },
                    label = { Text("Breitengrad") },
                    singleLine = true,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal,
                    ),
                    modifier = Modifier.weight(1f),
                    supportingText = { Text("leer = Ort des Fotos") },
                )
                androidx.compose.material3.OutlinedTextField(
                    value = settings.weatherLongitude?.toString() ?: "",
                    onValueChange = { v -> onUpdate { s -> s.copy(weatherLongitude = v.toDoubleOrNull()) } },
                    label = { Text("Längengrad") },
                    singleLine = true,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal,
                    ),
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }

    if (showQrShare) {
        val cfg = config
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showQrShare = false },
            title = { Text("Config per QR") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (cfg != null) {
                        QrCodeImage(
                            content = "atrium://setup?server=" +
                                java.net.URLEncoder.encode(cfg.baseUrl, "UTF-8") +
                                "&key=" + java.net.URLEncoder.encode(cfg.apiKey, "UTF-8"),
                        )
                        Text(
                            text = "Enthält Server-URL UND API-Key im Klartext. Nur auf eigene Geräte scannen.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    } else {
                        Text("Nicht verbunden.")
                    }
                }
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = { showQrShare = false }) { Text("Schließen") }
            },
        )
    }

    if (showAlbumPicker) {
        PickerDialog(
            title = "Alben wählen",
            items = albums.map { it.id to it.name },
            selected = settings.albumIds,
            onConfirm = { onUpdate { s -> s.copy(albumIds = it) } },
            onDismiss = { showAlbumPicker = false },
        )
    }
    if (showPersonPicker) {
        PickerDialog(
            title = "Personen wählen",
            items = people.map { it.id to (it.name ?: it.id.take(8)) },
            selected = settings.personIds,
            onConfirm = { onUpdate { s -> s.copy(personIds = it) } },
            onDismiss = { showPersonPicker = false },
        )
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(title, style = MaterialTheme.typography.titleLarge)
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
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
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
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (items.isEmpty()) Text("Keine Einträge gefunden.")
                items.forEach { (id, label) ->
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        androidx.compose.material3.Checkbox(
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
            androidx.compose.material3.TextButton(onClick = { onConfirm(selection); onDismiss() }) {
                Text("Übernehmen")
            }
        },
        dismissButton = {
            androidx.compose.material3.TextButton(onClick = onDismiss) { Text("Abbrechen") }
        },
    )
}

private fun sourceLabel(source: DisplaySource): String = when (source) {
    DisplaySource.ALL -> "Alle"
    DisplaySource.ALBUMS -> "Alben"
    DisplaySource.PEOPLE -> "Personen"
    DisplaySource.FAVORITES -> "Favoriten"
    DisplaySource.MEMORIES -> "Erinnerungen"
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
    androidx.compose.foundation.Image(
        bitmap = bitmap.asImageBitmap(),
        contentDescription = "QR-Code",
        modifier = modifier.size(240.dp),
    )
}
