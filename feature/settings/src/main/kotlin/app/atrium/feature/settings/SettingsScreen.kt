package app.atrium.feature.settings

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorManager
import android.net.Uri
import android.provider.Settings as AndroidSettings
import androidx.activity.ComponentActivity
import androidx.activity.compose.PredictiveBackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.atrium.core.designsystem.LocalWindowWidthSizeClass
import app.atrium.core.model.Album
import app.atrium.core.model.AppSettings
import app.atrium.core.model.LibraryStats
import app.atrium.core.model.MemoryCadence
import app.atrium.core.model.Person
import app.atrium.core.model.Tag
import app.atrium.core.model.withPreset
import com.composables.icons.lucide.R as LucideR

@OptIn(ExperimentalMaterial3Api::class)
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
            Surface(color = MaterialTheme.colorScheme.surface) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                    TopAppBar(
                        modifier = Modifier.widthIn(
                            max = if (step == null && isWide) 1200.dp else 840.dp,
                        ),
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
                }
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            val pageModifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 16.dp)
            when (step) {
                SettingsStep.SOURCE -> SourcePickerPage(
                    settings = state.settings,
                    albums = state.albums,
                    people = state.people,
                    tags = state.tags,
                    catalogs = state.catalogs(),
                    onUpdate = viewModel::update,
                    onRetry = viewModel::reloadCatalog,
                    modifier = pageModifier,
                )

                SettingsStep.EXCLUSIONS -> ExclusionsPage(
                    settings = state.settings,
                    albums = state.albums,
                    people = state.people,
                    tags = state.tags,
                    catalogs = state.catalogs(),
                    onUpdate = viewModel::update,
                    onRetry = viewModel::reloadCatalog,
                    modifier = pageModifier,
                )

                SettingsStep.MIX -> MixPage(
                    settings = state.settings,
                    onUpdate = viewModel::update,
                    modifier = pageModifier,
                )

                SettingsStep.CALENDAR -> CalendarPage(
                    settings = state.settings,
                    calendars = state.calendars,
                    loading = state.calendarsLoading,
                    error = state.calendarsError,
                    onUpdate = viewModel::update,
                    onLoadCalendars = viewModel::loadCalendars,
                    modifier = pageModifier,
                )

                null -> SettingsContent(
                    settings = state.settings,
                    serverUrl = state.serverUrl,
                    libraryStats = state.libraryStats,
                    inventoryReady = CatalogKind.entries.all { kind ->
                        state.catalogs[kind]?.let { !it.loading && it.error == null } == true
                    },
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

private fun SettingsViewModel.UiState.catalogs(): Map<CatalogKind, SettingsViewModel.CatalogState> = mapOf(
    CatalogKind.ALBUMS to catalog(CatalogKind.ALBUMS),
    CatalogKind.PEOPLE to catalog(CatalogKind.PEOPLE),
    CatalogKind.TAGS to catalog(CatalogKind.TAGS),
)

private const val BACK_PREVIEW_SCALE = 0.06f

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SettingsContent(
    settings: AppSettings,
    serverUrl: String?,
    libraryStats: LibraryStats?,
    inventoryReady: Boolean,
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
    val hasLightSensor = remember {
        context.getSystemService(SensorManager::class.java)
            ?.getDefaultSensor(Sensor.TYPE_LIGHT) != null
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
            // "Don't ask again" — der einzige Weg führt über die App-Systemeinstellungen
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

    fun onWeatherChecked(checked: Boolean) {
        if (checked) enableWeather() else onUpdate { s -> s.copy(showWeather = false) }
    }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        val serverSection: @Composable () -> Unit = {
            ServerSection(
                serverUrl = serverUrl,
                libraryStats = libraryStats,
                inventoryReady = inventoryReady,
                albumCount = albums.size,
                personCount = people.size,
                tagCount = tags.size,
                settings = settings,
                showDemoToggle = showDemoToggle,
                onUpdate = onUpdate,
                onDisconnect = { showDisconnectConfirm = true },
                onShareQr = { showQrShare = true },
            )
        }
        val nightSection: @Composable () -> Unit = {
            ScreensaverNightSection(
                settings = settings,
                screensaverState = screensaverState,
                hasLightSensor = hasLightSensor,
                onUpdate = onUpdate,
            )
        }
        val whatPlaysSection: @Composable () -> Unit = {
            WhatPlaysSection(
                settings = settings,
                sourceLabel = sourceLabel(settings, albums, people, tags),
                exclusionSummary = exclusionSummaryText(settings),
                mixSummary = mixSummaryText(settings),
                onOpenSourcePicker = { onOpenStep(SettingsStep.SOURCE) },
                onOpenExclusions = { onOpenStep(SettingsStep.EXCLUSIONS) },
                onOpenMix = { onOpenStep(SettingsStep.MIX) },
                onApplyPreset = { preset -> onUpdate { s -> s.withPreset(preset) } },
            )
        }
        val timingSection: @Composable () -> Unit = {
            TimingSection(settings = settings, onUpdate = onUpdate)
        }
        val overlaysSection: @Composable () -> Unit = {
            OverlaysSection(
                settings = settings,
                deviceCountry = deviceCountry,
                onUpdate = onUpdate,
                onWeatherChecked = ::onWeatherChecked,
                calendarSummary = calendarSummary(settings),
                onOpenCalendar = { onOpenStep(SettingsStep.CALENDAR) },
            )
        }
        val appearanceSection: @Composable () -> Unit = {
            AppearanceSection(settings = settings, onUpdate = onUpdate)
        }

        if (twoColumns) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    whatPlaysSection()
                    timingSection()
                    nightSection()
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    overlaysSection()
                    appearanceSection()
                    serverSection()
                }
            }
        } else {
            whatPlaysSection()
            timingSection()
            nightSection()
            overlaysSection()
            appearanceSection()
            serverSection()
        }

        Column(
            modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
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

private enum class SettingsStep(val titleRes: Int) {
    SOURCE(R.string.picker_source_title),
    EXCLUSIONS(R.string.settings_exclusions_title),
    MIX(R.string.settings_mix),
    CALENDAR(R.string.settings_calendar_title),
}

/** Kurzfassung für die Overlays-Karte: aus, alle oder die Anzahl der gewählten Kalender. */
@Composable
private fun calendarSummary(settings: AppSettings): String = when {
    !settings.showCalendar -> stringResource(R.string.settings_calendar_off)
    settings.calendarIds.isEmpty() -> stringResource(R.string.settings_calendar_all)
    else -> stringResource(R.string.settings_calendar_count, settings.calendarIds.size)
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
private fun exclusionSummaryText(settings: AppSettings): String {
    val exclusions = settings.exclusions
    if (!exclusions.isActive) return stringResource(R.string.settings_exclusions_empty)
    return buildList {
        exclusions.beforeYear?.let { add(stringResource(R.string.settings_exclusions_summary_year, it)) }
        exclusions.minRating?.let { add(stringResource(R.string.settings_exclusions_summary_rating, it)) }
        if (exclusions.albumIds.isNotEmpty()) {
            add(stringResource(R.string.settings_exclusions_summary_albums, exclusions.albumIds.size))
        }
        if (exclusions.personIds.isNotEmpty()) {
            add(stringResource(R.string.settings_exclusions_summary_people, exclusions.personIds.size))
        }
        if (exclusions.tagIds.isNotEmpty()) {
            add(stringResource(R.string.settings_exclusions_summary_tags, exclusions.tagIds.size))
        }
    }.joinToString(" · ")
}

@Composable
private fun mixSummaryText(settings: AppSettings): String {
    val summary = settings.poolSummary()
    return buildList {
        when (summary.content) {
            PoolContent.PHOTOS -> add(photosIntervalText(settings.displayIntervalSeconds))
            PoolContent.PHOTOS_AND_VIDEOS -> {
                add(photosIntervalText(settings.displayIntervalSeconds))
                add(videoCadenceText(summary.videos, settings.displayIntervalSeconds))
            }
            PoolContent.VIDEOS_ONLY -> add(stringResource(R.string.settings_summary_videos))
        }
        when (summary.memories) {
            MemoryCadence.OFF -> Unit
            MemoryCadence.EVERY_30 -> add(stringResource(R.string.settings_summary_memories_30))
            MemoryCadence.EVERY_60 -> add(stringResource(R.string.settings_summary_memories_60))
            MemoryCadence.EVERY_120 -> add(stringResource(R.string.settings_summary_memories_120))
            MemoryCadence.EVERY_240 -> add(stringResource(R.string.settings_summary_memories_240))
        }
        add(
            stringResource(
                if (summary.preferRecent) {
                    R.string.settings_summary_recent_first
                } else {
                    R.string.settings_summary_random_mix
                },
            ),
        )
    }.joinToString(" · ")
}

@Composable
private fun photosIntervalText(seconds: Int): String =
    if (seconds >= 60) {
        stringResource(R.string.settings_summary_photos_minutes, seconds / 60)
    } else {
        stringResource(R.string.settings_summary_photos_seconds, seconds)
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
