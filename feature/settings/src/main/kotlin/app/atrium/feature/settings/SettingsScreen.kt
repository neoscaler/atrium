package app.atrium.feature.settings

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorManager
import android.net.Uri
import android.os.Build
import android.provider.Settings as AndroidSettings
import androidx.activity.ComponentActivity
import androidx.activity.compose.PredictiveBackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.atrium.core.designsystem.LocalWindowWidthSizeClass
import app.atrium.core.designsystem.localizedText
import app.atrium.core.model.Album
import app.atrium.core.model.AppSettings
import app.atrium.core.model.ClockFormat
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
    var step by remember { mutableStateOf<SettingsStep?>(null) }
    var backProgress by remember { mutableFloatStateOf(0f) }

    val goBack = { if (step != null) step = null else onClose() }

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
                            text = step?.let { stringResource(it.titleRes) } ?: stringResource(R.string.settings_title),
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
            when (step) {
                SettingsStep.SOURCE -> SourcePickerPage(
                    settings = state.settings,
                    albums = state.albums,
                    people = state.people,
                    tags = state.tags,
                    catalogs = mapOf(
                        CatalogKind.ALBUMS to state.catalog(CatalogKind.ALBUMS),
                        CatalogKind.PEOPLE to state.catalog(CatalogKind.PEOPLE),
                        CatalogKind.TAGS to state.catalog(CatalogKind.TAGS),
                    ),
                    onUpdate = viewModel::update,
                    onRetry = viewModel::reloadCatalog,
                    modifier = Modifier
                        .widthIn(max = 840.dp)
                        .fillMaxSize()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                )

                SettingsStep.FINE_TUNING -> FineTuningPage(
                    settings = state.settings,
                    onUpdate = viewModel::update,
                    modifier = Modifier
                        .widthIn(max = 840.dp)
                        .fillMaxSize()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                )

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
                    onOpenStep = { step = it },
                    modifier = Modifier
                        .widthIn(max = if (isWide) 1200.dp else 840.dp)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp),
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
    onOpenStep: (SettingsStep) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showQrShare by remember { mutableStateOf(false) }
    var showDisconnectConfirm by remember { mutableStateOf(false) }
    var showLocationRationale by remember { mutableStateOf(false) }
    var showLocationDenied by remember { mutableStateOf(false) }

    val context = LocalContext.current
    var screensaverState by remember { mutableStateOf(readScreensaverState(context)) }
    LifecycleResumeEffect(Unit) {
        screensaverState = readScreensaverState(context)
        onPauseOrDispose { }
    }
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
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { showDisconnectConfirm = true },
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error,
                        ),
                        contentPadding = ButtonDefaults.ButtonWithIconContentPadding,
                    ) {
                        Icon(painterResource(LucideR.drawable.lucide_ic_unplug), contentDescription = null)
                        Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                        Text(stringResource(R.string.settings_disconnect))
                    }
                    OutlinedButton(
                        onClick = { showQrShare = true },
                        contentPadding = ButtonDefaults.ButtonWithIconContentPadding,
                    ) {
                        Icon(painterResource(LucideR.drawable.lucide_ic_qr_code), contentDescription = null)
                        Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                        Text(stringResource(R.string.settings_share_qr))
                    }
                }
                if (showDemoToggle) {
                    ToggleRow(stringResource(R.string.settings_demo_mode), settings.demoMode) {
                        onUpdate { s -> s.copy(demoMode = it) }
                    }
                }
            }
        }
        val screensaverSection: @Composable () -> Unit = {
            SectionCard(stringResource(R.string.settings_screensaver_section)) {
                ScreensaverRow(state = screensaverState)
            }
        }
        val whatPlaysSection: @Composable () -> Unit = {
            WhatPlaysSection(
                settings = settings,
                sourceLabel = sourceLabel(settings, albums, people, tags),
                onUpdate = onUpdate,
                onOpenSourcePicker = { onOpenStep(SettingsStep.SOURCE) },
                onOpenFineTuning = { onOpenStep(SettingsStep.FINE_TUNING) },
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
                ToggleRow(stringResource(R.string.settings_crossfade), settings.crossfadeEnabled) { onUpdate { s -> s.copy(crossfadeEnabled = it) } }
                ToggleRow(stringResource(R.string.settings_ken_burns), settings.kenBurnsEnabled) { onUpdate { s -> s.copy(kenBurnsEnabled = it) } }
                val hasLightSensor = remember {
                    context.getSystemService(SensorManager::class.java)
                        ?.getDefaultSensor(Sensor.TYPE_LIGHT) != null
                }
                ToggleRow(
                    label = stringResource(R.string.settings_night_dim),
                    checked = settings.nightDimEnabled,
                    enabled = hasLightSensor,
                ) { onUpdate { s -> s.copy(nightDimEnabled = it) } }
                Text(
                    text = stringResource(
                        if (hasLightSensor) {
                            R.string.settings_night_dim_hint
                        } else {
                            R.string.settings_night_dim_no_sensor
                        },
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        val overlaysSection: @Composable () -> Unit = {
            SectionCard(stringResource(R.string.settings_overlays_section)) {
                ToggleRow(stringResource(R.string.settings_clock), settings.showClock) { onUpdate { s -> s.copy(showClock = it) } }
                if (settings.showClock) {
                    Text(
                        stringResource(R.string.settings_clock_format_title),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                        ClockFormat.entries.forEachIndexed { index, format ->
                            SegmentedButton(
                                selected = settings.clockFormat == format,
                                onClick = { onUpdate { s -> s.copy(clockFormat = format) } },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = ClockFormat.entries.size,
                                ),
                                colors = selectedSegmentedButtonColors(),
                            ) {
                                Text(stringResource(format.labelRes()))
                            }
                        }
                    }
                    if (settings.clockFormat == ClockFormat.AUTO) {
                        Text(
                            text = stringResource(R.string.settings_clock_format_auto_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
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
                    whatPlaysSection()
                    displaySection()
                    screensaverSection()
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    overlaysSection()
                    appearanceSection()
                    serverSection()
                }
            }
        } else {
            whatPlaysSection()
            displaySection()
            overlaysSection()
            appearanceSection()
            screensaverSection()
            serverSection()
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
private fun ScreensaverRow(state: ScreensaverState) {
    val context = LocalContext.current
    var openFailed by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = stringResource(
                when (state) {
                    ScreensaverState.ACTIVE -> R.string.settings_screensaver_active
                    ScreensaverState.DISABLED -> R.string.settings_screensaver_disabled
                    ScreensaverState.NOT_SELECTED -> R.string.settings_screensaver_not_selected
                },
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        TextButton(
            onClick = {
                openFailed = runCatching {
                    context.startActivity(Intent(AndroidSettings.ACTION_DREAM_SETTINGS))
                }.isFailure
            },
            contentPadding = PaddingValues(horizontal = 0.dp),
        ) {
            Text(stringResource(R.string.settings_screensaver_open))
        }
        if (openFailed) {
            Text(
                text = stringResource(R.string.setup_screensaver_open_failed),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
            )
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

private fun TemperatureUnit.labelRes(): Int = when (this) {
    TemperatureUnit.AUTO -> R.string.settings_temperature_auto
    TemperatureUnit.CELSIUS -> R.string.settings_temperature_celsius
    TemperatureUnit.FAHRENHEIT -> R.string.settings_temperature_fahrenheit
}

private fun ClockFormat.labelRes(): Int = when (this) {
    ClockFormat.AUTO -> R.string.settings_clock_format_auto
    ClockFormat.H24 -> R.string.settings_clock_format_24h
    ClockFormat.H12 -> R.string.settings_clock_format_12h
}

private enum class SettingsStep(val titleRes: Int) {
    SOURCE(R.string.picker_source_title),
    FINE_TUNING(R.string.settings_fine_tuning),
}

@Composable
private fun WhatPlaysSection(
    settings: AppSettings,
    sourceLabel: String,
    onUpdate: ((AppSettings) -> AppSettings) -> Unit,
    onOpenSourcePicker: () -> Unit,
    onOpenFineTuning: () -> Unit,
) {
    SectionCard(stringResource(R.string.settings_what_plays)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.medium)
                .heightIn(min = 48.dp)
                .clickable(role = Role.Button, onClick = onOpenSourcePicker)
                .semantics(mergeDescendants = true) {},
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = sourceLabel,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = stringResource(R.string.settings_source_change),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Text(
            text = poolSummaryText(settings),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        HorizontalDivider()

        FineTuningRow(onClick = onOpenFineTuning)
    }
}

@Composable
private fun FineTuningRow(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .heightIn(min = 48.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = stringResource(R.string.settings_fine_tuning),
                style = MaterialTheme.typography.bodyLarge,
            )
            Text(
                text = stringResource(R.string.settings_fine_tuning_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Icon(
            painter = painterResource(LucideR.drawable.lucide_ic_chevron_right),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun FineTuningPage(
    settings: AppSettings,
    onUpdate: ((AppSettings) -> AppSettings) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SectionLabel(stringResource(R.string.settings_fine_tuning_scope))
        YearCutoffRow(
            year = settings.takenFromYear,
            onYearChange = { year -> onUpdate { s -> s.copy(takenFromYear = year) } },
        )
        PreferRecentRow(settings, onUpdate)

        HorizontalDivider()

        SectionLabel(stringResource(R.string.settings_also_included))
        VideosBlock(settings, onUpdate)
        MemoriesBlock(settings, onUpdate)

        if (settings.filter.isActive) {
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
                contentPadding = PaddingValues(horizontal = 0.dp),
            ) {
                Text(stringResource(R.string.settings_sources_reset))
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun PreferRecentRow(
    settings: AppSettings,
    onUpdate: ((AppSettings) -> AppSettings) -> Unit,
) {
    ToggleRow(
        label = stringResource(R.string.settings_prefer_recent),
        checked = settings.poolMix != PoolMix.RANDOM,
    ) { preferRecent ->
        onUpdate { s -> s.copy(poolMix = if (preferRecent) PoolMix.BALANCED else PoolMix.RANDOM) }
    }
    Text(
        text = stringResource(
            if (settings.poolMix == PoolMix.RANDOM) {
                R.string.settings_prefer_recent_off
            } else {
                R.string.settings_prefer_recent_on
            },
        ),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun VideosBlock(
    settings: AppSettings,
    onUpdate: ((AppSettings) -> AppSettings) -> Unit,
) {
    val videoOnly = settings.showVideos && settings.videoSharePercent >= VIDEO_ONLY_PERCENT
    ToggleRow(stringResource(R.string.settings_videos_toggle), settings.showVideos) { onUpdate { s -> s.copy(showVideos = it) } }
    if (settings.showVideos) {
        Text(
            text = stringResource(R.string.settings_video_share, settings.videoSharePercent),
            style = MaterialTheme.typography.bodyLarge,
        )
        Slider(
            value = settings.videoSharePercent.toFloat(),
            onValueChange = { onUpdate { s -> s.copy(videoSharePercent = it.toInt().coerceIn(0, 100)) } },
            valueRange = 0f..100f,
            steps = 19,
            modifier = Modifier.fillMaxWidth(),
        )
        if (videoOnly) {
            Text(
                text = stringResource(R.string.settings_video_only_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun MemoriesBlock(
    settings: AppSettings,
    onUpdate: ((AppSettings) -> AppSettings) -> Unit,
) {
    val videoOnly = settings.showVideos && settings.videoSharePercent >= VIDEO_ONLY_PERCENT
    ToggleRow(
        label = stringResource(R.string.source_memories),
        checked = settings.memoryTypes.isNotEmpty(),
        enabled = !videoOnly,
    ) { checked ->
        onUpdate { s -> s.copy(memoryTypes = if (checked) setOf(MemoryKind.ON_THIS_DAY) else emptySet()) }
    }
    if (videoOnly) {
        Text(
            text = stringResource(R.string.settings_memories_paused),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    } else if (settings.memoryTypes.isNotEmpty()) {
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

@Composable
private fun sourceLabel(
    settings: AppSettings,
    albums: List<Album>,
    people: List<Person>,
    tags: List<Tag>,
): String {
    if (settings.albumIds.size > 1) {
        return stringResource(R.string.settings_source_albums_count, settings.albumIds.size)
    }
    settings.albumIds.singleOrNull()?.let { id ->
        val name = albums.firstOrNull { it.id == id }?.name ?: return stringResource(R.string.source_albums)
        return stringResource(R.string.settings_source_album, name)
    }
    if (settings.personIds.size > 1) {
        return stringResource(R.string.settings_source_people_count, settings.personIds.size)
    }
    settings.personIds.singleOrNull()?.let { id ->
        val name = people.firstOrNull { it.id == id }?.name ?: return stringResource(R.string.source_people)
        return stringResource(R.string.settings_source_person, name)
    }
    if (settings.tagIds.size > 1) {
        return stringResource(R.string.settings_source_tags_count, settings.tagIds.size)
    }
    settings.tagIds.singleOrNull()?.let { id ->
        val name = tags.firstOrNull { it.id == id }?.name ?: return stringResource(R.string.source_tags)
        return stringResource(R.string.settings_source_tag, name)
    }
    if (settings.favoritesOnly) return stringResource(R.string.source_favorites)
    return stringResource(R.string.settings_source_library)
}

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

@Composable
private fun SourcePickerPage(
    settings: AppSettings,
    albums: List<Album>,
    people: List<Person>,
    tags: List<Tag>,
    catalogs: Map<CatalogKind, SettingsViewModel.CatalogState>,
    onUpdate: ((AppSettings) -> AppSettings) -> Unit,
    onRetry: (CatalogKind) -> Unit,
    modifier: Modifier = Modifier,
) {
    var type by rememberSaveable { mutableStateOf(settings.sourceType()) }
    var query by rememberSaveable(type) { mutableStateOf("") }
    val unnamedPerson = stringResource(R.string.picker_unnamed_person)
    fun matches(label: String): Boolean = query.isBlank() || label.contains(query, ignoreCase = true)

    val visibleAlbums = albums.filter { matches(it.name) }
    val visiblePeople = people.filter { matches(it.name ?: unnamedPerson) }
    val visibleTags = tags.filter { matches(it.name) }
    val albumsTitle = stringResource(R.string.source_albums)
    val peopleTitle = stringResource(R.string.source_people)
    val tagsTitle = stringResource(R.string.source_tags)

    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            items(SourceType.entries, key = { "type-${it.name}" }) { sourceType ->
                SourceTypeRow(
                    label = stringResource(sourceType.labelRes()),
                    count = settings.countFor(sourceType),
                    selected = type == sourceType,
                    onClick = {
                        type = sourceType
                        when (sourceType) {
                            SourceType.LIBRARY -> onUpdate { s -> s.selectWholeLibrary() }
                            SourceType.FAVORITES -> onUpdate { s -> s.selectFavorites(true) }
                            // Entries apply on first check; switching groups alone changes nothing.
                            SourceType.ALBUMS, SourceType.PEOPLE, SourceType.TAGS -> Unit
                        }
                    },
                )
            }

            item(key = "divider") { HorizontalDivider(Modifier.padding(vertical = 8.dp)) }

            type.searchLabelRes()?.let { searchLabel ->
                item(key = "search") {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        label = { Text(stringResource(searchLabel)) },
                        leadingIcon = {
                            Icon(painterResource(LucideR.drawable.lucide_ic_search), contentDescription = null)
                        },
                        singleLine = true,
                    )
                }
            }

            when (type) {
                SourceType.LIBRARY, SourceType.FAVORITES -> Unit

                SourceType.ALBUMS -> if (visibleAlbums.isNotEmpty() || query.isBlank()) {
                    sourceGroup(
                        title = albumsTitle,
                        state = catalogs[CatalogKind.ALBUMS] ?: SettingsViewModel.CatalogState(),
                        entries = visibleAlbums.map { SourceEntry(it.id, it.name, it.assetCount.toInt()) },
                        isSelected = { id -> id in settings.albumIds },
                        onToggle = { id, checked -> onUpdate { s -> s.toggleAlbum(id, checked) } },
                        onRetry = { onRetry(CatalogKind.ALBUMS) },
                    )
                }

                SourceType.PEOPLE -> if (visiblePeople.isNotEmpty() || query.isBlank()) {
                    sourceGroup(
                        title = peopleTitle,
                        state = catalogs[CatalogKind.PEOPLE] ?: SettingsViewModel.CatalogState(),
                        entries = visiblePeople.map { SourceEntry(it.id, it.name ?: unnamedPerson, null) },
                        isSelected = { id -> id in settings.personIds },
                        onToggle = { id, checked -> onUpdate { s -> s.togglePerson(id, checked) } },
                        onRetry = { onRetry(CatalogKind.PEOPLE) },
                    )
                }

                SourceType.TAGS -> if (visibleTags.isNotEmpty() || query.isBlank()) {
                    sourceGroup(
                        title = tagsTitle,
                        state = catalogs[CatalogKind.TAGS] ?: SettingsViewModel.CatalogState(),
                        entries = visibleTags.map { SourceEntry(it.id, it.name, null) },
                        isSelected = { id -> id in settings.tagIds },
                        onToggle = { id, checked -> onUpdate { s -> s.toggleTag(id, checked) } },
                        onRetry = { onRetry(CatalogKind.TAGS) },
                    )
                }
            }
        }
    }
}

private fun SourceType.labelRes(): Int = when (this) {
    SourceType.LIBRARY -> R.string.settings_source_library
    SourceType.FAVORITES -> R.string.source_favorites
    SourceType.ALBUMS -> R.string.source_albums
    SourceType.PEOPLE -> R.string.source_people
    SourceType.TAGS -> R.string.source_tags
}

private fun SourceType.searchLabelRes(): Int? = when (this) {
    SourceType.ALBUMS -> R.string.picker_search_albums
    SourceType.PEOPLE -> R.string.picker_search_people
    SourceType.TAGS -> R.string.picker_search_tags
    SourceType.LIBRARY, SourceType.FAVORITES -> null
}

@Composable
private fun SourceTypeRow(
    label: String,
    count: Int?,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .heightIn(min = 48.dp)
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.RadioButton,
            )
            .padding(horizontal = 12.dp)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f).padding(start = 12.dp),
        )
        count?.let {
            Text(
                text = it.toString(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private data class SourceEntry(val id: String, val label: String, val assetCount: Int?)

private fun LazyListScope.sourceGroup(
    title: String,
    state: SettingsViewModel.CatalogState,
    entries: List<SourceEntry>,
    isSelected: (String) -> Boolean,
    onToggle: (String, Boolean) -> Unit,
    onRetry: () -> Unit,
) {
    when {
        entries.isNotEmpty() -> items(entries, key = { entry -> "$title-${entry.id}" }) { entry ->
            SourcePickerRow(
                label = entry.label,
                checked = isSelected(entry.id),
                trailing = entry.assetCount?.let { count ->
                    pluralStringResource(R.plurals.picker_asset_count, count, count)
                },
                onCheckedChange = { checked -> onToggle(entry.id, checked) },
            )
        }

        state.loading -> item(key = "$title-loading") {
            SourceStatusText(stringResource(R.string.settings_catalog_loading))
        }

        state.error != null -> item(key = "$title-error") {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = state.error.localizedText(),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onRetry) { Text(stringResource(R.string.settings_retry)) }
            }
        }

        else -> item(key = "$title-empty") {
            SourceStatusText(stringResource(R.string.picker_no_entries))
        }
    }
}

@Composable
private fun SourceStatusText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(vertical = 4.dp),
    )
}

@Composable
private fun SourcePickerRow(
    label: String,
    checked: Boolean,
    trailing: String? = null,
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
            .toggleable(
                value = checked,
                role = Role.Checkbox,
                onValueChange = onCheckedChange,
            )
            .padding(horizontal = 12.dp)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, onCheckedChange = null)
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(start = 12.dp),
        )
        trailing?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun poolSummaryText(settings: AppSettings): String {
    val summary = settings.poolSummary()
    val content = stringResource(
        when (summary.content) {
            PoolContent.PHOTOS -> R.string.settings_summary_photos
            PoolContent.PHOTOS_AND_VIDEOS -> R.string.settings_summary_photos_videos
            PoolContent.VIDEOS_ONLY -> R.string.settings_summary_videos
        },
    )
    return buildList {
        add(content)
        if (summary.memories) add(stringResource(R.string.settings_summary_memories))
        summary.fromYear?.let { add(stringResource(R.string.settings_summary_from_year, it)) }
    }.joinToString(" · ")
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
