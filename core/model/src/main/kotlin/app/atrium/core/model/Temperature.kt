package app.atrium.core.model

import kotlin.math.roundToInt

/**
 * [AUTO] folgt der Geräteregion: Länder, die Fahrenheit sprechen, sehen Fahrenheit.
 * Alles andere Celsius. Die Auswahl ist ein Override für Besuch und Abweichler.
 */
enum class TemperatureUnit {
    AUTO,
    CELSIUS,
    FAHRENHEIT,
}

private val FAHRENHEIT_COUNTRIES = setOf(
    "US", "LR", "MM", "BS", "BZ", "KY", "PW", "FM", "MH",
    "GU", "VI", "MP", "AS",
)

fun TemperatureUnit.resolve(countryCode: String): TemperatureUnit = when (this) {
    TemperatureUnit.AUTO ->
        if (countryCode.uppercase() in FAHRENHEIT_COUNTRIES) TemperatureUnit.FAHRENHEIT
        else TemperatureUnit.CELSIUS
    else -> this
}

/** Erwartet eine bereits aufgelöste Einheit; [TemperatureUnit.AUTO] gilt als Celsius. */
fun formatTemperature(celsius: Double, unit: TemperatureUnit): String {
    val shown = when (unit) {
        TemperatureUnit.FAHRENHEIT -> celsius * 9.0 / 5.0 + 32.0
        TemperatureUnit.AUTO, TemperatureUnit.CELSIUS -> celsius
    }
    return "${shown.roundToInt()}°"
}
