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

/** Muster für die Uhrzeit ohne AM/PM; die Tageshälfte wird separat gesetzt. */
fun clockTimePattern(use24Hour: Boolean): String = if (use24Hour) "HH:mm" else "h:mm"

/** Muster für die Tageshälfte; im 24h-Format gibt es keinen Suffix. */
fun clockSuffixPattern(use24Hour: Boolean): String? = if (use24Hour) null else "a"
