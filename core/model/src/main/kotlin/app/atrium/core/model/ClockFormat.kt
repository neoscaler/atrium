package app.atrium.core.model

/**
 * Uhrzeitformat. [AUTO] folgt der Systemeinstellung "24-Stunden-Format",
 * [H24]/[H12] erzwingen eine Variante.
 */
enum class ClockFormat {
    AUTO,
    H24,
    H12,
}

fun ClockFormat.resolvesTo24Hour(deviceUses24Hour: Boolean): Boolean = when (this) {
    ClockFormat.AUTO -> deviceUses24Hour
    ClockFormat.H24 -> true
    ClockFormat.H12 -> false
}

/** Muster für [java.time.format.DateTimeFormatter]; 12h mit angehängtem AM/PM. */
fun clockTimePattern(use24Hour: Boolean): String = if (use24Hour) "HH:mm" else "h:mm a"
