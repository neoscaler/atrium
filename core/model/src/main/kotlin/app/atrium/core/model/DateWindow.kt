package app.atrium.core.model

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId

/** Frühestes wählbares Jahr für den Pool-Zeitschnitt. */
const val MIN_YEAR = 1900

/**
 * Beginn von [year] in der Gerätezeitzone als ISO-8601-Zeitstempel für Immich.
 * UTC-Mitternacht würde Fotos verwerfen, die am 1. Januar kurz nach 0 Uhr
 * lokal entstanden sind.
 */
fun yearStartIso(year: Int, zone: ZoneId = ZoneId.systemDefault()): String =
    yearStartInstant(year, zone).toString()

fun yearStartInstant(year: Int, zone: ZoneId = ZoneId.systemDefault()): Instant =
    LocalDate.of(year, 1, 1).atStartOfDay(zone).toInstant()

/** Aufnahmezeit eines Assets als [Instant]; null wenn fehlend oder unlesbar. */
fun captureInstant(raw: String?, zone: ZoneId = ZoneId.systemDefault()): Instant? {
    if (raw == null) return null
    return runCatching { OffsetDateTime.parse(raw).toInstant() }
        .recoverCatching { LocalDateTime.parse(raw).atZone(zone).toInstant() }
        .getOrNull()
}
