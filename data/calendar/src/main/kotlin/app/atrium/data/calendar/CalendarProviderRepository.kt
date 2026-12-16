package app.atrium.data.calendar

import android.content.ContentResolver
import android.content.Context
import android.provider.CalendarContract
import app.atrium.core.common.AppDispatchers
import app.atrium.core.model.CalendarEvent
import app.atrium.core.model.CalendarRef
import app.atrium.domain.CalendarRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.withContext

private val CALENDAR_PROJECTION = arrayOf(
    CalendarContract.Calendars._ID,
    CalendarContract.Calendars.CALENDAR_DISPLAY_NAME,
    CalendarContract.Calendars.ACCOUNT_NAME,
)

private val INSTANCE_PROJECTION = arrayOf(
    CalendarContract.Instances._ID,
    CalendarContract.Instances.TITLE,
    CalendarContract.Instances.BEGIN,
    CalendarContract.Instances.END,
    CalendarContract.Instances.ALL_DAY,
)

/**
 * Liest über den Android-Kalender-Provider. Google, lokale Kalender und CalDAV
 * (via Sync-Adapter wie DAVx5) landen alle dort, und der Provider faltet
 * Wiederholungen selbst auf — deshalb kein RRULE-Code und keine Zugangsdaten.
 */
@Singleton
class CalendarProviderRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val dispatchers: AppDispatchers,
) : CalendarRepository {

    override suspend fun calendars(): List<CalendarRef> = withContext(dispatchers.io) {
        runCatching { queryCalendars(context.contentResolver) }
            .getOrElse { e -> if (e is SecurityException) emptyList() else throw e }
    }

    override suspend fun upcoming(
        from: Instant,
        to: Instant,
        calendarIds: Set<Long>,
    ): Result<List<CalendarEvent>> = withContext(dispatchers.io) {
        runCatching { queryInstances(context.contentResolver, from, to, calendarIds) }
    }
}

internal fun queryCalendars(resolver: ContentResolver): List<CalendarRef> =
    resolver.query(
        CalendarContract.Calendars.CONTENT_URI,
        CALENDAR_PROJECTION,
        "${CalendarContract.Calendars.VISIBLE} = 1",
        null,
        "${CalendarContract.Calendars.CALENDAR_DISPLAY_NAME} COLLATE NOCASE",
    )?.use { cursor ->
        buildList {
            while (cursor.moveToNext()) {
                add(
                    CalendarRef(
                        id = cursor.getLong(0),
                        displayName = cursor.getString(1).orEmpty(),
                        accountName = cursor.getString(2).orEmpty(),
                    ),
                )
            }
        }
    } ?: emptyList()

internal fun queryInstances(
    resolver: ContentResolver,
    from: Instant,
    to: Instant,
    calendarIds: Set<Long>,
): List<CalendarEvent> {
    val uri = CalendarContract.Instances.CONTENT_URI.buildUpon()
        .appendPath(from.toEpochMilli().toString())
        .appendPath(to.toEpochMilli().toString())
        .build()
    return resolver.query(
        uri,
        INSTANCE_PROJECTION,
        instanceSelection(calendarIds),
        null,
        null,
    )?.use { cursor ->
        buildList {
            while (cursor.moveToNext()) {
                add(
                    CalendarEvent(
                        id = cursor.getLong(0),
                        title = cursor.getString(1).orEmpty(),
                        start = Instant.ofEpochMilli(cursor.getLong(2)),
                        end = Instant.ofEpochMilli(cursor.getLong(3)),
                        allDay = cursor.getInt(4) != 0,
                    ),
                )
            }
        }
    } ?: emptyList()
}

/** Abgesagte und selbst abgelehnte Einträge gehören nicht auf die Bühne. */
internal fun instanceSelection(calendarIds: Set<Long>): String {
    val conditions = mutableListOf(
        "${CalendarContract.Instances.STATUS} != ${CalendarContract.Instances.STATUS_CANCELED}",
        "${CalendarContract.Instances.SELF_ATTENDEE_STATUS} != " +
            CalendarContract.Attendees.ATTENDEE_STATUS_DECLINED,
    )
    if (calendarIds.isNotEmpty()) {
        val ids = calendarIds.joinToString(",")
        conditions += "${CalendarContract.Instances.CALENDAR_ID} IN ($ids)"
    }
    return conditions.joinToString(" AND ")
}
