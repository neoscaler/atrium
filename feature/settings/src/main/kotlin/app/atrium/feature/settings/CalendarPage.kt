package app.atrium.feature.settings

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings as AndroidSettings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import app.atrium.core.designsystem.localizedText
import app.atrium.core.model.AppError
import app.atrium.core.model.AppSettings
import app.atrium.core.model.CalendarRef

/**
 * Terminkarte: Leserecht, Kalenderauswahl und Form der Karte. Der Provider liefert
 * Google-, lokale und CalDAV-Kalender unter demselben Recht.
 */
@Composable
internal fun CalendarPage(
    settings: AppSettings,
    calendars: List<CalendarRef>,
    loading: Boolean,
    error: AppError?,
    onUpdate: ((AppSettings) -> AppSettings) -> Unit,
    onLoadCalendars: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(Unit) { onLoadCalendars() }

    val context = LocalContext.current
    val activity = context as? ComponentActivity
    var showRationale by remember { mutableStateOf(false) }
    var showDenied by remember { mutableStateOf(false) }

    fun granted(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALENDAR) ==
            PackageManager.PERMISSION_GRANTED

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { allowed ->
        if (allowed) {
            onUpdate { s -> s.copy(showCalendar = true) }
            onLoadCalendars()
        } else {
            showDenied = true
        }
    }

    fun enableCalendar() {
        when {
            granted() -> {
                onUpdate { s -> s.copy(showCalendar = true) }
                onLoadCalendars()
            }
            activity != null && ActivityCompat.shouldShowRequestPermissionRationale(
                activity,
                Manifest.permission.READ_CALENDAR,
            ) -> showRationale = true
            else -> launcher.launch(Manifest.permission.READ_CALENDAR)
        }
    }

    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ToggleRow(
            label = stringResource(R.string.settings_calendar_enable),
            checked = settings.showCalendar,
        ) { checked ->
            if (checked) enableCalendar() else onUpdate { s -> s.copy(showCalendar = false) }
        }
        Text(
            text = stringResource(R.string.settings_calendar_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (settings.showCalendar) {
            SectionLabel(stringResource(R.string.settings_calendar_rows))
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                val choices = AppSettings.calendarMaxEventsChoices
                choices.forEachIndexed { index, count ->
                    SegmentedButton(
                        selected = settings.calendarMaxEvents == count,
                        onClick = { onUpdate { s -> s.copy(calendarMaxEvents = count) } },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = choices.size),
                        colors = selectedSegmentedButtonColors(),
                    ) {
                        Text(count.toString())
                    }
                }
            }

            ToggleRow(
                label = stringResource(R.string.settings_calendar_hide_titles),
                checked = settings.calendarHideTitles,
            ) { onUpdate { s -> s.copy(calendarHideTitles = it) } }

            SectionLabel(stringResource(R.string.settings_calendar_sources))
            when {
                calendars.isNotEmpty() -> {
                    calendars.forEach { calendar ->
                        SourcePickerRow(
                            label = calendar.displayName.ifBlank { calendar.accountName },
                            checked = calendar.id in settings.calendarIds,
                            onCheckedChange = { checked ->
                                onUpdate { s ->
                                    s.copy(
                                        calendarIds = if (checked) {
                                            s.calendarIds + calendar.id
                                        } else {
                                            s.calendarIds - calendar.id
                                        },
                                    )
                                }
                            },
                        )
                    }
                    if (settings.calendarIds.isEmpty()) {
                        Text(
                            text = stringResource(R.string.settings_calendar_all),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                loading -> SourceStatusText(stringResource(R.string.settings_catalog_loading))

                error != null -> Row(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = error.localizedText(),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = onLoadCalendars) {
                        Text(stringResource(R.string.settings_retry))
                    }
                }

                else -> SourceStatusText(stringResource(R.string.settings_calendar_none))
            }
        }
    }

    if (showRationale) {
        AlertDialog(
            onDismissRequest = { showRationale = false },
            title = { Text(stringResource(R.string.settings_calendar_rationale_title)) },
            text = { Text(stringResource(R.string.settings_calendar_rationale_text)) },
            confirmButton = {
                TextButton(onClick = {
                    showRationale = false
                    launcher.launch(Manifest.permission.READ_CALENDAR)
                }) { Text(stringResource(R.string.settings_allow)) }
            },
            dismissButton = {
                TextButton(onClick = { showRationale = false }) {
                    Text(stringResource(R.string.settings_cancel))
                }
            },
        )
    }

    if (showDenied) {
        AlertDialog(
            onDismissRequest = { showDenied = false },
            title = { Text(stringResource(R.string.settings_calendar_denied_title)) },
            text = { Text(stringResource(R.string.settings_calendar_denied_text)) },
            confirmButton = {
                TextButton(onClick = {
                    showDenied = false
                    context.startActivity(
                        Intent(
                            AndroidSettings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.fromParts("package", context.packageName, null),
                        ),
                    )
                }) { Text(stringResource(R.string.settings_open_system_settings)) }
            },
            dismissButton = {
                TextButton(onClick = { showDenied = false }) {
                    Text(stringResource(R.string.settings_cancel))
                }
            },
        )
    }
}
