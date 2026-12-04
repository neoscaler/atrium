package app.atrium.feature.settings

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings as AndroidSettings
import androidx.activity.ComponentActivity
import androidx.activity.compose.PredictiveBackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.atrium.core.designsystem.LocalWindowWidthSizeClass
import app.atrium.core.designsystem.localizedText
import app.atrium.core.model.Album
import app.atrium.core.model.AppSettings
import app.atrium.core.model.MIN_YEAR
import app.atrium.core.model.MemoryKind
import app.atrium.core.model.Person
import app.atrium.core.model.PoolMix
import app.atrium.core.model.TemperatureUnit
import app.atrium.core.model.ThemeMode
import app.atrium.core.model.Tag
import app.atrium.core.model.resolve
import app.atrium.core.model.withMemoryKindToggled
import com.composables.icons.lucide.R as LucideR
import java.time.LocalDate
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsScreen(
    onClose: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
    showDemoToggle: Boolean = false,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isWide = LocalWindowWidthSizeClass.current >= WindowWidthSizeClass.Expanded
    var picker by remember { mutableStateOf<PickerTarget?>(null) }
    var backProgress by remember { mutableFloatStateOf(0f) }

    val goBack = { if (picker != null) picker = null else onClose() }

    PredictiveBackHandler { progress ->
        try {
            progress.collect { backProgress = it.progress }
        } finally {
            backProgress = 0f
        }
        goBack()
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                scaleX = 1f - backProgress * BACK_PREVIEW_SCALE
                scaleY = 1f - backProgress * BACK_PREVIEW_SCALE
            },
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        AtriumLogo(size = 28.dp)
                        Text(
                            text = picker?.let { stringResource(it.titleRes) } ?: stringResource(R.string.settings_title),
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = goBack) {
                        Icon(
                            painterResource(LucideR.drawable.lucide_ic_arrow_left),
                            contentDescription = stringResource(R.string.nav_back),
                        )
                    }
                },
            )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            when (val target = picker) {
                null -> SettingsContent(
                    settings = state.settings,
                    serverUrl = state.serverUrl,
                    config = state.config,
                    albums = state.albums,
                    people = state.people,
                    tags = state.tags,
                    showDemoToggle = showDemoToggle,
                    twoColumns = isWide,
                    onUpdate = viewModel::update,
                    onDisconnect = viewModel::disconnect,
                    onOpenPicker = { picker = it },
                    modifier = Modifier
                        .widthIn(max = if (isWide) 1200.dp else 840.dp)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp),
                )

                else -> PickerPage(
                    target = target,
                    settings = state.settings,
                    albums = state.albums,
                    people = state.people,
                    tags = state.tags,
                    catalog = target.catalogKind?.let(state::catalog) ?: SettingsViewModel.CatalogState(),
                    onUpdate = viewModel::update,
                    onRetry = { target.catalogKind?.let(viewModel::reloadCatalog) },
                    modifier = Modifier
                        .widthIn(max = 840.dp)
                        .fillMaxSize()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                )
            }
        }
    }
}

private const val BACK_PREVIEW_SCALE = 0.06f

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SettingsContent(
    settings: AppSettings,
    serverUrl: String?,
    config: app.atrium.core.model.ServerConfig?,
    albums: List<Album>,
    people: List<Person>,
    tags: List<Tag>,
    showDemoToggle: Boolean,
    twoColumns: Boolean,
    onUpdate: ((AppSettings) -> AppSettings) -> Unit,
    onDisconnect: () -> Unit,
    onOpenPicker: (PickerTarget) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showQrShare by remember { mutableStateOf(false) }
    var showDisconnectConfirm by remember { mutableStateOf(false) }
    var showLocationRationale by remember { mutableStateOf(false) }
    var showLocationDenied by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val deviceCountry = LocalConfiguration.current.locales[0].country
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
        val serverSection: @Composable () -> Unit = {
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
        }
        val mediaSection: @Composable () -> Unit = {
            MediaSourcesSection(
                settings = settings,
                albums = albums,
                people = people,
                tags = tags,
                onUpdate = onUpdate,
                onOpenPicker = onOpenPicker,
            )
        }
        val displaySection: @Composable () -> Unit = {
            SectionCard(stringResource(R.string.settings_display_section)) {
                val intervalChoices = AppSettings.displayIntervalChoices
                val intervalIndex = intervalChoices.indexOf(
                    AppSettings.nearestDisplayInterval(settings.displayIntervalSeconds),
                )
                Text(
                    text = if (settings.displayIntervalSeconds >= 60) {
                        stringResource(R.string.settings_interval_minutes, settings.displayIntervalSeconds / 60)
                    } else {
                        stringResource(R.string.settings_interval_seconds, settings.displayIntervalSeconds)
                    },
                    style = MaterialTheme.typography.bodyLarge,
                )
                Slider(
                    value = intervalIndex.toFloat(),
                    onValueChange = { index ->
                        val seconds = intervalChoices[index.toInt().coerceIn(intervalChoices.indices)]
                        onUpdate { s -> s.copy(displayIntervalSeconds = seconds) }
                    },
                    valueRange = 0f..intervalChoices.lastIndex.toFloat(),
                    steps = intervalChoices.size - 2,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    stringResource(R.string.settings_pool_mix_title),
                    style = MaterialTheme.typography.bodyLarge,
                )
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    PoolMix.entries.forEachIndexed { index, mix ->
                        SegmentedButton(
                            selected = settings.poolMix == mix,
                            onClick = { onUpdate { s -> s.copy(poolMix = mix) } },
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = PoolMix.entries.size),
                            colors = selectedSegmentedButtonColors(),
                        ) {
                            Text(stringResource(mix.labelRes()))
                        }
                    }
                }
                Text(
                    text = stringResource(R.string.settings_pool_mix_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                ToggleRow(stringResource(R.string.settings_shuffle), settings.shuffle) { onUpdate { s -> s.copy(shuffle = it) } }
                ToggleRow(stringResource(R.string.settings_crossfade), settings.crossfadeEnabled) { onUpdate { s -> s.copy(crossfadeEnabled = it) } }
                ToggleRow(stringResource(R.string.settings_ken_burns), settings.kenBurnsEnabled) { onUpdate { s -> s.copy(kenBurnsEnabled = it) } }
            }
        }
        val videosSection: @Composable () -> Unit = {
            SectionCard(stringResource(R.string.settings_videos_section)) {
                ToggleRow(stringResource(R.string.settings_videos_toggle), settings.showVideos) { onUpdate { s -> s.copy(showVideos = it) } }
                if (settings.showVideos) {
                    Text(
                        stringResource(R.string.settings_video_share, settings.videoSharePercent),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Slider(
                        value = settings.videoSharePercent.toFloat(),
                        onValueChange = { onUpdate { s -> s.copy(videoSharePercent = it.toInt().coerceIn(0, 100)) } },
                        valueRange = 0f..100f,
                        steps = 19,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (settings.videoSharePercent == 100) {
                        Text(
                            text = stringResource(R.string.settings_video_only_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
        val overlaysSection: @Composable () -> Unit = {
            SectionCard(stringResource(R.string.settings_overlays_section)) {
                ToggleRow(stringResource(R.string.settings_clock), settings.showClock) { onUpdate { s -> s.copy(showClock = it) } }
                ToggleRow(stringResource(R.string.settings_exif), settings.showExif) { onUpdate { s -> s.copy(showExif = it) } }
                ToggleRow(stringResource(R.string.settings_memory_badge), settings.showMemoryBadge) { onUpdate { s -> s.copy(showMemoryBadge = it) } }
                ToggleRow(stringResource(R.string.settings_recent_badge), settings.showRecentBadge) { onUpdate { s -> s.copy(showRecentBadge = it) } }
                ToggleRow(stringResource(R.string.settings_weather), settings.showWeather) { checked ->
                    if (checked) enableWeather() else onUpdate { s -> s.copy(showWeather = false) }
                }
                if (settings.showWeather) {
                    Text(
                        text = stringResource(R.string.settings_weather_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        stringResource(R.string.settings_temperature_title),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                        TemperatureUnit.entries.forEachIndexed { index, unit ->
                            SegmentedButton(
                                selected = settings.temperatureUnit == unit,
                                onClick = { onUpdate { s -> s.copy(temperatureUnit = unit) } },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = TemperatureUnit.entries.size,
                                ),
                                colors = selectedSegmentedButtonColors(),
                            ) {
                                Text(stringResource(unit.labelRes()))
                            }
                        }
                    }
                    if (settings.temperatureUnit == TemperatureUnit.AUTO) {
                        val resolved = settings.temperatureUnit.resolve(deviceCountry)
                        Text(
                            text = stringResource(
                                R.string.settings_temperature_auto_hint,
                                stringResource(resolved.labelRes()),
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        val appearanceSection: @Composable () -> Unit = {
            SectionCard(stringResource(R.string.settings_appearance_section)) {
                Text(
                    stringResource(R.string.settings_theme_title),
                    style = MaterialTheme.typography.bodyLarge,
                )
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    ThemeMode.entries.forEachIndexed { index, mode ->
                        SegmentedButton(
                            selected = settings.themeMode == mode,
                            onClick = { onUpdate { s -> s.copy(themeMode = mode) } },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = ThemeMode.entries.size,
                            ),
                            colors = selectedSegmentedButtonColors(),
                        ) {
                            Text(stringResource(mode.labelRes()))
                        }
                    }
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    ToggleRow(stringResource(R.string.settings_dynamic_color), settings.dynamicColor) {
                        onUpdate { s -> s.copy(dynamicColor = it) }
                    }
                    Text(
                        text = stringResource(R.string.settings_dynamic_color_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        if (twoColumns) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    serverSection()
                    mediaSection()
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    displaySection()
                    appearanceSection()
                    videosSection()
                    overlaysSection()
                }
            }
        } else {
            serverSection()
            mediaSection()
            displaySection()
            appearanceSection()
            videosSection()
            overlaysSection()
        }

        Column(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AtriumLogo(size = 20.dp)
                Text(
                    text = "atrium",
                    style = MaterialTheme.typography.titleSmall,
                )
            }
            Text(
                text = stringResource(R.string.settings_version, versionName ?: "debug"),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = stringResource(R.string.settings_made_in),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

    if (showQrShare) {
        val cfg = config
        ModalBottomSheet(onDismissRequest = { showQrShare = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(R.string.settings_qr_dialog_title),
                    style = MaterialTheme.typography.headlineSmallEmphasized,
                )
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
                TextButton(
                    onClick = { showQrShare = false },
                    modifier = Modifier.align(Alignment.End),
                ) {
                    Text(stringResource(R.string.settings_close))
                }
            }
        }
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
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SectionCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMediumEmphasized,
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
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            )
            .semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = null, enabled = enabled)
    }
}

@Composable
private fun SelectionChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: @Composable () -> Unit,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = label,
        colors = selectedChipColors(),
        leadingIcon = if (selected) {
            {
                Icon(
                    painter = painterResource(LucideR.drawable.lucide_ic_check),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
            }
        } else {
            null
        },
    )
}

@Composable
private fun selectedChipColors() = FilterChipDefaults.filterChipColors(
    selectedContainerColor = MaterialTheme.colorScheme.primary,
    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
    selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
)

@Composable
private fun selectedSegmentedButtonColors() = SegmentedButtonDefaults.colors(
    activeContainerColor = MaterialTheme.colorScheme.primary,
    activeContentColor = MaterialTheme.colorScheme.onPrimary,
    inactiveContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
    inactiveContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
)

private fun ThemeMode.labelRes(): Int = when (this) {
    ThemeMode.SYSTEM -> R.string.settings_theme_system
    ThemeMode.DARK -> R.string.settings_theme_dark
    ThemeMode.LIGHT -> R.string.settings_theme_light
}

private fun PoolMix.labelRes(): Int = when (this) {
    PoolMix.RECENT -> R.string.settings_pool_mix_recent
    PoolMix.BALANCED -> R.string.settings_pool_mix_balanced
    PoolMix.RANDOM -> R.string.settings_pool_mix_random
}

private fun TemperatureUnit.labelRes(): Int = when (this) {
    TemperatureUnit.AUTO -> R.string.settings_temperature_auto
    TemperatureUnit.CELSIUS -> R.string.settings_temperature_celsius
    TemperatureUnit.FAHRENHEIT -> R.string.settings_temperature_fahrenheit
}

private enum class PickerTarget(val titleRes: Int, val catalogKind: CatalogKind?) {
    ALBUMS(R.string.picker_albums_title, CatalogKind.ALBUMS),
    PEOPLE(R.string.picker_people_title, CatalogKind.PEOPLE),
    TAGS(R.string.picker_tags_title, CatalogKind.TAGS),
    MEMORY_KINDS(R.string.picker_memory_kinds_title, null),
}

@Composable
private fun MediaSourcesSection(
    settings: AppSettings,
    albums: List<Album>,
    people: List<Person>,
    tags: List<Tag>,
    onUpdate: ((AppSettings) -> AppSettings) -> Unit,
    onOpenPicker: (PickerTarget) -> Unit,
) {
    val filter = settings.filter
    SectionCard(stringResource(R.string.settings_sources_section)) {
        Text(
            text = stringResource(
                if (filter.isActive) R.string.settings_sources_filtered else R.string.settings_sources_all,
            ),
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            text = if (filter.isActive) {
                val count = activeFilterCount(settings)
                pluralStringResource(R.plurals.settings_sources_active, count, count)
            } else {
                stringResource(R.string.settings_sources_all_hint)
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SelectionChip(
                selected = settings.albumIds.isNotEmpty(),
                onClick = { onOpenPicker(PickerTarget.ALBUMS) },
                label = { Text(chipLabel(stringResource(R.string.source_albums), settings.albumIds.size)) },
            )
            SelectionChip(
                selected = settings.personIds.isNotEmpty(),
                onClick = { onOpenPicker(PickerTarget.PEOPLE) },
                label = { Text(chipLabel(stringResource(R.string.source_people), settings.personIds.size)) },
            )
            SelectionChip(
                selected = settings.tagIds.isNotEmpty(),
                onClick = { onOpenPicker(PickerTarget.TAGS) },
                label = { Text(chipLabel(stringResource(R.string.source_tags), settings.tagIds.size)) },
            )
            SelectionChip(
                selected = settings.favoritesOnly,
                onClick = { onUpdate { s -> s.copy(favoritesOnly = !s.favoritesOnly) } },
                label = { Text(stringResource(R.string.source_favorites)) },
            )
        }
        YearCutoffRow(
            year = settings.takenFromYear,
            onYearChange = { year -> onUpdate { s -> s.copy(takenFromYear = year) } },
        )
        if (filter.isActive) {
            TextButton(
                onClick = {
                    onUpdate { s ->
                        s.copy(
                            albumIds = emptySet(),
                            personIds = emptySet(),
                            tagIds = emptySet(),
                            favoritesOnly = false,
                            takenFromYear = null,
                        )
                    }
                },
            ) {
                Text(stringResource(R.string.settings_sources_reset))
            }
        }

        HorizontalDivider()

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.source_memories),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f),
            )
            Switch(
                checked = settings.memoryTypes.isNotEmpty(),
                onCheckedChange = { checked ->
                    onUpdate { s ->
                        s.copy(
                            memoryTypes = if (checked) setOf(MemoryKind.ON_THIS_DAY) else emptySet(),
                        )
                    }
                },
            )
        }
        if (settings.memoryTypes.isNotEmpty()) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MemoryKind.entries.forEach { kind ->
                    SelectionChip(
                        selected = kind in settings.memoryTypes,
                        onClick = { onUpdate { s -> s.withMemoryKindToggled(kind, kind !in s.memoryTypes) } },
                        label = { Text(stringResource(memoryKindLabelRes(kind))) },
                    )
                }
            }
            Text(
                text = stringResource(R.string.settings_memory_share, settings.memorySharePercent),
                style = MaterialTheme.typography.bodyLarge,
            )
            Slider(
                value = settings.memorySharePercent.toFloat(),
                onValueChange = { onUpdate { s -> s.copy(memorySharePercent = it.toInt().coerceIn(0, 100)) } },
                valueRange = 0f..100f,
                steps = 9,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

private fun chipLabel(base: String, selected: Int): String = if (selected > 0) "$base · $selected" else base

@Composable
private fun YearCutoffRow(year: Int?, onYearChange: (Int?) -> Unit) {
    val currentYear = LocalDate.now().year
    var draft by remember(year) { mutableFloatStateOf((year ?: currentYear - DEFAULT_YEAR_SPAN).toFloat()) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .heightIn(min = 48.dp)
            .toggleable(
                value = year != null,
                role = Role.Switch,
                onValueChange = { checked ->
                    onYearChange(if (checked) (currentYear - DEFAULT_YEAR_SPAN).coerceAtLeast(MIN_YEAR) else null)
                },
            )
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.settings_year_from),
                style = MaterialTheme.typography.bodyLarge,
            )
            Text(
                text = if (year != null) {
                    stringResource(R.string.settings_year_from_value, draft.roundToInt())
                } else {
                    stringResource(R.string.settings_year_from_hint)
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = year != null, onCheckedChange = null)
    }
    if (year != null) {
        Slider(
            value = draft,
            onValueChange = { draft = it },
            onValueChangeFinished = { onYearChange(draft.roundToInt()) },
            valueRange = MIN_YEAR.toFloat()..currentYear.toFloat(),
            steps = (currentYear - MIN_YEAR - 1).coerceAtLeast(0),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

private const val DEFAULT_YEAR_SPAN = 10

private fun activeFilterCount(settings: AppSettings): Int =
    listOf(
        settings.albumIds.isNotEmpty(),
        settings.personIds.isNotEmpty(),
        settings.tagIds.isNotEmpty(),
        settings.favoritesOnly,
        settings.takenFromYear != null,
    ).count { it }

@Composable
private fun CheckboxRow(
    label: String,
    checked: Boolean,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(
                if (checked) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
            )
            .heightIn(min = 48.dp)
            .toggleable(value = checked, enabled = enabled, role = Role.Checkbox, onValueChange = onCheckedChange)
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, onCheckedChange = null, enabled = enabled)
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun PickerPage(
    target: PickerTarget,
    settings: AppSettings,
    albums: List<Album>,
    people: List<Person>,
    tags: List<Tag>,
    catalog: SettingsViewModel.CatalogState,
    onUpdate: ((AppSettings) -> AppSettings) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val unnamedPerson = stringResource(R.string.picker_unnamed_person)
    when (target) {
        PickerTarget.MEMORY_KINDS -> MemoryKindPicker(settings, onUpdate, modifier)

        PickerTarget.ALBUMS -> CatalogPicker(
            allLabel = stringResource(R.string.picker_all_albums),
            searchLabel = stringResource(R.string.picker_search_albums),
            entries = albums.map { PickerEntry(it.id, it.name, it.assetCount.toInt()) },
            selected = settings.albumIds,
            catalog = catalog,
            onSelectAll = { onUpdate { s -> s.copy(albumIds = emptySet()) } },
            onToggle = { id, checked ->
                onUpdate { s -> s.copy(albumIds = if (checked) s.albumIds + id else s.albumIds - id) }
            },
            onRetry = onRetry,
            modifier = modifier,
        )

        PickerTarget.PEOPLE -> CatalogPicker(
            allLabel = stringResource(R.string.picker_all_people),
            searchLabel = stringResource(R.string.picker_search_people),
            entries = people.map {
                PickerEntry(it.id, it.name ?: unnamedPerson, null)
            },
            selected = settings.personIds,
            catalog = catalog,
            onSelectAll = { onUpdate { s -> s.copy(personIds = emptySet()) } },
            onToggle = { id, checked ->
                onUpdate { s -> s.copy(personIds = if (checked) s.personIds + id else s.personIds - id) }
            },
            onRetry = onRetry,
            modifier = modifier,
        )

        PickerTarget.TAGS -> CatalogPicker(
            allLabel = stringResource(R.string.picker_all_tags),
            searchLabel = stringResource(R.string.picker_search_tags),
            entries = tags.map { PickerEntry(it.id, it.name, null) },
            selected = settings.tagIds,
            catalog = catalog,
            onSelectAll = { onUpdate { s -> s.copy(tagIds = emptySet()) } },
            onToggle = { id, checked ->
                onUpdate { s -> s.copy(tagIds = if (checked) s.tagIds + id else s.tagIds - id) }
            },
            onRetry = onRetry,
            modifier = modifier,
        )
    }
}

private data class PickerEntry(val id: String, val label: String, val assetCount: Int?)

@Composable
private fun CatalogPicker(
    allLabel: String,
    searchLabel: String,
    entries: List<PickerEntry>,
    selected: Set<String>,
    catalog: SettingsViewModel.CatalogState,
    onSelectAll: () -> Unit,
    onToggle: (String, Boolean) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by rememberSaveable { mutableStateOf("") }
    val visible = if (query.isBlank()) {
        entries
    } else {
        entries.filter { it.label.contains(query, ignoreCase = true) }
    }

    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(searchLabel) },
            leadingIcon = {
                Icon(painterResource(LucideR.drawable.lucide_ic_search), contentDescription = null)
            },
            singleLine = true,
        )
        CheckboxRow(label = allLabel, checked = selected.isEmpty()) { checked ->
            if (checked) onSelectAll()
        }
        HorizontalDivider()
        when {
            catalog.loading -> Text(
                text = stringResource(R.string.settings_catalog_loading),
                style = MaterialTheme.typography.bodyMedium,
            )

            catalog.error != null -> Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = catalog.error.localizedText(),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                )
                TextButton(onClick = onRetry) { Text(stringResource(R.string.settings_retry)) }
            }

            visible.isEmpty() -> Text(
                text = stringResource(R.string.picker_no_entries),
                style = MaterialTheme.typography.bodyMedium,
            )

            else -> LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                items(visible, key = { it.id }) { entry ->
                    CatalogEntryRow(
                        entry = entry,
                        checked = entry.id in selected,
                        onCheckedChange = { checked -> onToggle(entry.id, checked) },
                    )
                }
            }
        }
    }
}

@Composable
private fun CatalogEntryRow(
    entry: PickerEntry,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(
                if (checked) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
            )
            .heightIn(min = 48.dp)
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = onCheckedChange)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, onCheckedChange = null)
        Text(
            text = entry.label,
            modifier = Modifier.weight(1f).padding(start = 4.dp),
            style = MaterialTheme.typography.bodyLarge,
        )
        entry.assetCount?.let { count ->
            Text(
                text = pluralStringResource(R.plurals.picker_asset_count, count, count),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun MemoryKindPicker(
    settings: AppSettings,
    onUpdate: ((AppSettings) -> AppSettings) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        MemoryKind.entries.forEach { kind ->
            CheckboxRow(
                label = stringResource(memoryKindLabelRes(kind)),
                checked = kind in settings.memoryTypes,
            ) { checked ->
                onUpdate { it.withMemoryKindToggled(kind, checked) }
            }
        }
    }
}

private fun memoryKindLabelRes(kind: MemoryKind): Int = when (kind) {
    MemoryKind.ON_THIS_DAY -> R.string.memory_on_this_day
    MemoryKind.BIRTHDAY -> R.string.memory_birthday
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
