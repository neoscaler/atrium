package app.atrium.feature.settings

import android.text.format.DateFormat as AndroidDateFormat
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.atrium.core.model.AppSettings
import app.atrium.core.model.LibraryStats
import app.atrium.core.model.MEMORY_BLOCK_SIZE
import app.atrium.core.model.MINUTES_PER_DAY
import app.atrium.core.model.ClockFormat
import app.atrium.core.model.MemoryCadence
import app.atrium.core.model.MemoryKind
import app.atrium.core.model.PoolMix
import app.atrium.core.model.Preset
import app.atrium.core.model.TemperatureUnit
import app.atrium.core.model.ThemeMode
import app.atrium.core.model.VideoMix
import app.atrium.core.model.presetOrNull
import app.atrium.core.model.resetMix
import app.atrium.core.model.resolve
import app.atrium.core.model.sleepWindowDurationMinutes
import app.atrium.core.model.withMemoryKindToggled
import com.composables.icons.lucide.R as LucideR
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun SectionCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
    ) {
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
internal fun ToggleRow(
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
internal fun NavigationRow(
    title: String,
    detail: String,
    onClick: () -> Unit,
) {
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
                text = title,
                style = MaterialTheme.typography.bodyLarge,
            )
            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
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
internal fun WhatPlaysSection(
    settings: AppSettings,
    sourceLabel: String,
    exclusionSummary: String,
    mixSummary: String,
    onOpenSourcePicker: () -> Unit,
    onOpenExclusions: () -> Unit,
    onOpenMix: () -> Unit,
    onApplyPreset: (Preset) -> Unit,
) {
    SectionCard(stringResource(R.string.settings_what_plays)) {
        SectionLabel(stringResource(R.string.settings_preset_label))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val active = settings.presetOrNull()
            Preset.entries.forEach { preset ->
                SelectionChip(
                    selected = active == preset,
                    onClick = { onApplyPreset(preset) },
                    label = { Text(stringResource(preset.labelRes())) },
                )
            }
        }

        HorizontalDivider()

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

        HorizontalDivider()

        NavigationRow(
            title = stringResource(R.string.settings_exclusions_title),
            detail = exclusionSummary,
            onClick = onOpenExclusions,
        )

        HorizontalDivider()

        NavigationRow(
            title = stringResource(R.string.settings_mix),
            detail = mixSummary,
            onClick = onOpenMix,
        )
    }
}

@Composable
internal fun TimingSection(
    settings: AppSettings,
    onUpdate: ((AppSettings) -> AppSettings) -> Unit,
) {
    SectionCard(stringResource(R.string.settings_timing_section)) {
        val intervalChoices = AppSettings.displayIntervalChoices
        val intervalIndex = intervalChoices.indexOf(
            AppSettings.nearestDisplayInterval(settings.displayIntervalSeconds),
        )
        var draftIndex by remember(settings.displayIntervalSeconds) {
            mutableFloatStateOf(intervalIndex.toFloat())
        }
        val shownSeconds = intervalChoices[draftIndex.roundToInt().coerceIn(intervalChoices.indices)]
        Text(
            text = if (shownSeconds >= 60) {
                stringResource(R.string.settings_interval_minutes, shownSeconds / 60)
            } else {
                stringResource(R.string.settings_interval_seconds, shownSeconds)
            },
            style = MaterialTheme.typography.bodyLarge,
        )
        Slider(
            value = draftIndex,
            onValueChange = { draftIndex = it },
            onValueChangeFinished = {
                val seconds = intervalChoices[draftIndex.roundToInt().coerceIn(intervalChoices.indices)]
                onUpdate { s -> s.copy(displayIntervalSeconds = seconds) }
            },
            valueRange = 0f..intervalChoices.lastIndex.toFloat(),
            steps = intervalChoices.size - 2,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = stringResource(R.string.settings_timing_video_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        ToggleRow(stringResource(R.string.settings_crossfade), settings.crossfadeEnabled) { onUpdate { s -> s.copy(crossfadeEnabled = it) } }
        ToggleRow(stringResource(R.string.settings_ken_burns), settings.kenBurnsEnabled) { onUpdate { s -> s.copy(kenBurnsEnabled = it) } }
    }
}

@Composable
internal fun ScreensaverNightSection(
    settings: AppSettings,
    screensaverState: ScreensaverState,
    hasLightSensor: Boolean,
    onUpdate: ((AppSettings) -> AppSettings) -> Unit,
) {
    var editingTime by remember { mutableStateOf<SleepTime?>(null) }
    SectionCard(stringResource(R.string.settings_night_section)) {
        ScreensaverRow(state = screensaverState)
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

        ToggleRow(
            label = stringResource(R.string.settings_sleep_window),
            checked = settings.sleepWindowEnabled,
        ) { onUpdate { s -> s.copy(sleepWindowEnabled = it) } }
        if (settings.sleepWindowEnabled) {
            val duration = settings.sleepWindowDurationMinutes()
            Text(
                text = stringResource(
                    R.string.settings_sleep_window_value,
                    formatMinuteOfDay(settings.sleepStartMinute),
                    formatMinuteOfDay(settings.sleepEndMinute),
                    formatDuration(duration),
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (duration == 0) {
                Text(
                    text = stringResource(R.string.settings_sleep_window_invalid),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
        SleepTimeRow(
            label = stringResource(R.string.settings_sleep_start),
            minute = settings.sleepStartMinute,
            enabled = settings.sleepWindowEnabled,
            onClick = { editingTime = SleepTime.START },
        )
        SleepTimeRow(
            label = stringResource(R.string.settings_sleep_end),
            minute = settings.sleepEndMinute,
            enabled = settings.sleepWindowEnabled,
            onClick = { editingTime = SleepTime.END },
        )
        Text(
            text = stringResource(R.string.settings_sleep_window_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        ToggleRow(
            label = stringResource(R.string.settings_screen_off_dark),
            checked = settings.screenOffWhenDark,
            enabled = hasLightSensor || settings.sleepWindowEnabled,
        ) { onUpdate { s -> s.copy(screenOffWhenDark = it) } }
        Text(
            text = stringResource(R.string.settings_screen_off_dark_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        ToggleRow(
            label = stringResource(R.string.settings_burn_in),
            checked = settings.burnInProtectionEnabled,
        ) { onUpdate { s -> s.copy(burnInProtectionEnabled = it) } }
        Text(
            text = stringResource(R.string.settings_burn_in_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        editingTime?.let { which ->
            SleepTimeDialog(
                initialMinute = if (which == SleepTime.START) settings.sleepStartMinute else settings.sleepEndMinute,
                onDismiss = { editingTime = null },
                onConfirm = { minute ->
                    onUpdate { s ->
                        if (which == SleepTime.START) {
                            s.copy(sleepStartMinute = minute)
                        } else {
                            s.copy(sleepEndMinute = minute)
                        }
                    }
                    editingTime = null
                },
            )
        }
    }
}

private enum class SleepTime { START, END }

@Composable
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
private fun SleepTimeRow(
    label: String,
    minute: Int,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .heightIn(min = 48.dp)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) {}
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = if (enabled) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        )
        Text(
            text = formatMinuteOfDay(minute),
            style = MaterialTheme.typography.bodyLarge,
            color = if (enabled) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        )
    }
}

@Composable
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
private fun SleepTimeDialog(
    initialMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit,
) {
    val context = LocalContext.current
    val state = androidx.compose.material3.rememberTimePickerState(
        initialHour = initialMinute.coerceIn(0, MINUTES_PER_DAY - 1) / 60,
        initialMinute = initialMinute.coerceIn(0, MINUTES_PER_DAY - 1) % 60,
        is24Hour = AndroidDateFormat.is24HourFormat(context),
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.settings_sleep_window)) },
        text = { TimePicker(state = state) },
        confirmButton = {
            TextButton(onClick = { onConfirm(state.hour * 60 + state.minute) }) {
                Text(stringResource(R.string.settings_sleep_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.settings_cancel)) }
        },
    )
}

private fun formatMinuteOfDay(minute: Int): String {
    val safe = minute.coerceIn(0, MINUTES_PER_DAY - 1)
    return String.format(Locale.getDefault(), "%02d:%02d", safe / 60, safe % 60)
}

@Composable
private fun formatDuration(minutes: Int): String {
    val hours = minutes / 60
    val rest = minutes % 60
    return when {
        hours == 0 -> stringResource(R.string.settings_duration_minutes, rest)
        rest == 0 -> stringResource(R.string.settings_duration_hours, hours)
        else -> stringResource(R.string.settings_duration_hours_minutes, hours, rest)
    }
}

@Composable
internal fun ScreensaverRow(state: ScreensaverState) {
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
                    context.startActivity(android.content.Intent(android.provider.Settings.ACTION_DREAM_SETTINGS))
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
internal fun OverlaysSection(
    settings: AppSettings,
    deviceCountry: String,
    onUpdate: ((AppSettings) -> AppSettings) -> Unit,
    onWeatherChecked: (Boolean) -> Unit,
    calendarSummary: String,
    onOpenCalendar: () -> Unit,
) {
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
        SectionLabel(stringResource(R.string.settings_overlay_details))
        ToggleRow(stringResource(R.string.settings_photo_place_date), settings.photoInfo.placeDate) {
            onUpdate { s -> s.copy(photoInfo = s.photoInfo.copy(placeDate = it)) }
        }
        ToggleRow(stringResource(R.string.settings_photo_people), settings.photoInfo.people) {
            onUpdate { s -> s.copy(photoInfo = s.photoInfo.copy(people = it)) }
        }
        ToggleRow(stringResource(R.string.settings_photo_camera), settings.photoInfo.camera) {
            onUpdate { s -> s.copy(photoInfo = s.photoInfo.copy(camera = it)) }
        }
        ToggleRow(stringResource(R.string.settings_photo_description), settings.photoInfo.description) {
            onUpdate { s -> s.copy(photoInfo = s.photoInfo.copy(description = it)) }
        }

        SectionLabel(stringResource(R.string.settings_overlay_badges))
        ToggleRow(stringResource(R.string.settings_memory_badge), settings.showMemoryBadge) { onUpdate { s -> s.copy(showMemoryBadge = it) } }
        ToggleRow(stringResource(R.string.settings_recent_badge), settings.showRecentBadge) { onUpdate { s -> s.copy(showRecentBadge = it) } }

        SectionLabel(stringResource(R.string.settings_overlay_weather))
        ToggleRow(stringResource(R.string.settings_weather), settings.showWeather, onCheckedChange = onWeatherChecked)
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

        HorizontalDivider()

        SectionLabel(stringResource(R.string.settings_calendar_title))
        NavigationRow(
            title = stringResource(R.string.settings_calendar_enable),
            detail = calendarSummary,
            onClick = onOpenCalendar,
        )
    }
}

@Composable
internal fun AppearanceSection(
    settings: AppSettings,
    onUpdate: ((AppSettings) -> AppSettings) -> Unit,
) {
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
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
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

@Composable
internal fun ServerSection(
    serverUrl: String?,
    libraryStats: LibraryStats?,
    inventoryReady: Boolean,
    albumCount: Int,
    personCount: Int,
    tagCount: Int,
    settings: AppSettings,
    showDemoToggle: Boolean,
    onUpdate: ((AppSettings) -> AppSettings) -> Unit,
    onDisconnect: () -> Unit,
    onShareQr: () -> Unit,
) {
    SectionCard(stringResource(R.string.settings_server_section)) {
        Text(
            serverUrl ?: stringResource(R.string.settings_not_connected),
            style = MaterialTheme.typography.bodyLarge,
        )
        if (libraryStats != null) {
            val numberFormat = remember { NumberFormat.getIntegerInstance() }
            Text(
                text = stringResource(
                    R.string.settings_stats_media,
                    numberFormat.format(libraryStats.images),
                    numberFormat.format(libraryStats.videos),
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (settings.filter.isActive) {
                Text(
                    text = stringResource(
                        R.string.settings_stats_pool,
                        numberFormat.format(libraryStats.poolTotal),
                        numberFormat.format(libraryStats.total),
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (inventoryReady) {
            Text(
                text = buildList {
                    add(pluralStringResource(R.plurals.settings_stats_albums, albumCount, albumCount))
                    add(pluralStringResource(R.plurals.settings_stats_people, personCount, personCount))
                    add(pluralStringResource(R.plurals.settings_stats_tags, tagCount, tagCount))
                }.joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = onDisconnect,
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
                onClick = onShareQr,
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

@Composable
internal fun MixPage(
    settings: AppSettings,
    onUpdate: ((AppSettings) -> AppSettings) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SectionLabel(stringResource(R.string.settings_also_included))
        VideosBlock(settings, onUpdate)
        MemoriesBlock(settings, onUpdate)

        HorizontalDivider()

        SectionLabel(stringResource(R.string.settings_mix_order))
        PreferRecentRow(settings, onUpdate)

        TextButton(
            onClick = { onUpdate { s -> s.resetMix() } },
            contentPadding = PaddingValues(horizontal = 0.dp),
        ) {
            Text(stringResource(R.string.settings_mix_reset))
        }
    }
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
    val mode = when (settings.videoMix) {
        VideoMix.OFF -> VideoMode.OFF
        VideoMix.ONLY -> VideoMode.ONLY
        else -> VideoMode.SOMETIMES
    }
    Text(
        text = stringResource(R.string.settings_videos_title),
        style = MaterialTheme.typography.bodyLarge,
    )
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        VideoMode.entries.forEachIndexed { index, entry ->
            SegmentedButton(
                selected = mode == entry,
                onClick = {
                    onUpdate { s ->
                        s.copy(
                            videoMix = when (entry) {
                                VideoMode.OFF -> VideoMix.OFF
                                VideoMode.ONLY -> VideoMix.ONLY
                                VideoMode.SOMETIMES -> when (s.videoMix) {
                                    VideoMix.OFF, VideoMix.ONLY -> VideoMix.ONE_IN_50
                                    else -> s.videoMix
                                }
                            },
                        )
                    }
                },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = VideoMode.entries.size),
                colors = selectedSegmentedButtonColors(),
            ) {
                Text(stringResource(entry.labelRes()))
            }
        }
    }
    when (mode) {
        VideoMode.SOMETIMES -> {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                VIDEO_RATE_CHOICES.forEach { mix ->
                    SelectionChip(
                        selected = settings.videoMix == mix,
                        onClick = { onUpdate { s -> s.copy(videoMix = mix) } },
                        label = { Text(stringResource(R.string.settings_video_one_in, mix.oneIn)) },
                    )
                }
            }
            Text(
                text = videoCadenceText(settings.videoMix, settings.displayIntervalSeconds),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        VideoMode.OFF -> Unit
        VideoMode.ONLY -> Text(
            text = stringResource(R.string.settings_video_only_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
internal fun videoCadenceText(videoMix: VideoMix, intervalSeconds: Int): String {
    val seconds = videoMix.oneIn * intervalSeconds
    return if (seconds < 60) {
        stringResource(R.string.settings_summary_video_every_seconds, seconds)
    } else {
        stringResource(R.string.settings_summary_video_every_minutes, (seconds / 60f).roundToInt().coerceAtLeast(1))
    }
}

@Composable
private fun MemoriesBlock(
    settings: AppSettings,
    onUpdate: ((AppSettings) -> AppSettings) -> Unit,
) {
    val paused = settings.videoMix.videoOnly
    Text(
        text = stringResource(R.string.settings_memories_cadence_title),
        style = MaterialTheme.typography.bodyLarge,
    )
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        MemoryCadence.entries.forEach { cadence ->
            SelectionChip(
                selected = settings.memoryCadence == cadence,
                enabled = !paused,
                onClick = {
                    onUpdate { s ->
                        if (cadence == MemoryCadence.OFF) {
                            s.copy(memoryCadence = MemoryCadence.OFF)
                        } else {
                            s.copy(
                                memoryCadence = cadence,
                                memoryTypes = s.memoryTypes.ifEmpty { setOf(MemoryKind.ON_THIS_DAY) },
                            )
                        }
                    }
                },
                label = { Text(stringResource(cadence.labelRes())) },
            )
        }
    }
    if (paused) {
        Text(
            text = stringResource(R.string.settings_memories_paused),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    } else if (settings.memoryCadence != MemoryCadence.OFF) {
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
            text = stringResource(R.string.settings_memories_block_hint, MEMORY_BLOCK_SIZE),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private enum class VideoMode {
    OFF,
    SOMETIMES,
    ONLY,
}

private val VIDEO_RATE_CHOICES = listOf(
    VideoMix.ONE_IN_100,
    VideoMix.ONE_IN_50,
    VideoMix.ONE_IN_20,
    VideoMix.ONE_IN_10,
    VideoMix.ONE_IN_4,
)

internal fun ThemeMode.labelRes(): Int = when (this) {
    ThemeMode.SYSTEM -> R.string.settings_theme_system
    ThemeMode.DARK -> R.string.settings_theme_dark
    ThemeMode.LIGHT -> R.string.settings_theme_light
}

private fun VideoMode.labelRes(): Int = when (this) {
    VideoMode.OFF -> R.string.settings_video_mode_off
    VideoMode.SOMETIMES -> R.string.settings_video_mode_sometimes
    VideoMode.ONLY -> R.string.settings_video_mode_only
}

internal fun MemoryCadence.labelRes(): Int = when (this) {
    MemoryCadence.OFF -> R.string.settings_memory_cadence_off
    MemoryCadence.EVERY_30 -> R.string.settings_memory_cadence_30
    MemoryCadence.EVERY_60 -> R.string.settings_memory_cadence_60
    MemoryCadence.EVERY_120 -> R.string.settings_memory_cadence_120
    MemoryCadence.EVERY_240 -> R.string.settings_memory_cadence_240
}

internal fun Preset.labelRes(): Int = when (this) {
    Preset.CALM -> R.string.settings_preset_calm
    Preset.BALANCED -> R.string.settings_preset_balanced
    Preset.LIVELY -> R.string.settings_preset_lively
}

internal fun TemperatureUnit.labelRes(): Int = when (this) {
    TemperatureUnit.AUTO -> R.string.settings_temperature_auto
    TemperatureUnit.CELSIUS -> R.string.settings_temperature_celsius
    TemperatureUnit.FAHRENHEIT -> R.string.settings_temperature_fahrenheit
}

internal fun ClockFormat.labelRes(): Int = when (this) {
    ClockFormat.AUTO -> R.string.settings_clock_format_auto
    ClockFormat.H24 -> R.string.settings_clock_format_24h
    ClockFormat.H12 -> R.string.settings_clock_format_12h
}

internal fun memoryKindLabelRes(kind: MemoryKind): Int = when (kind) {
    MemoryKind.ON_THIS_DAY -> R.string.memory_on_this_day
    MemoryKind.BIRTHDAY -> R.string.memory_birthday
}
