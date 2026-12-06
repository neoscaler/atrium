package app.atrium.feature.dream

import kotlin.math.ln

/**
 * Hysterese um die Entscheidung "dunkel genug". Rein unter [enterLux] für
 * [enterHoldMs], zurück erst über [exitLux] für [exitHoldMs]. Einzelne
 * Ausreißer (Taschenlampe, vorbeifahrendes Auto) kippen den Modus nicht.
 */
class NightDimPolicy(
    private val enterLux: Float = 5f,
    private val exitLux: Float = 10f,
    private val enterHoldMs: Long = 30_000L,
    private val exitHoldMs: Long = 10_000L,
) {
    private var darkSince: Long? = null
    private var brightSince: Long? = null

    var isDim: Boolean = false
        private set

    /** Verarbeitet eine Messung und liefert den Zustand danach. */
    fun onLux(lux: Float, nowMs: Long): Boolean {
        if (!isDim) {
            darkSince = if (lux <= enterLux) darkSince ?: nowMs else null
            if (darkSince?.let { nowMs - it >= enterHoldMs } == true) {
                isDim = true
                darkSince = null
                brightSince = null
            }
        }
        if (isDim) {
            brightSince = if (lux >= exitLux) brightSince ?: nowMs else null
            if (brightSince?.let { nowMs - it >= exitHoldMs } == true) {
                isDim = false
                darkSince = null
                brightSince = null
            }
        }
        return isDim
    }

    fun reset() {
        darkSince = null
        brightSince = null
        isDim = false
    }
}

/**
 * Nachtmodus des Dreams: das Schlafffenster hat Vorrang und zeigt immer die Uhr.
 * Licht regelt nur noch die Helligkeit ([nightBrightness]); außerhalb des Fensters
 * braucht der Nacht-Dim weiterhin bestätigte Dunkelheit. Ohne Sensor bleibt es
 * zeitgesteuert. Bei Unsicherheit bleibt der Tag sichtbar, nie umgekehrt.
 */
internal fun dreamNightMode(
    nightDimEnabled: Boolean,
    dark: Boolean,
    sleeping: Boolean,
    hasLightSensor: Boolean,
    forceAwake: Boolean,
): Boolean {
    if (forceAwake) return false
    if (sleeping) return true
    return nightDimEnabled && hasLightSensor && dark
}

internal const val NIGHT_BRIGHTNESS_FLOOR = 0.02f
internal const val NIGHT_BRIGHTNESS_CEILING = 0.25f
private const val NIGHT_BRIGHTNESS_DIM_LUX = 2f
private const val NIGHT_BRIGHTNESS_LIT_LUX = 200f
private val LUX_RANGE = ln(NIGHT_BRIGHTNESS_LIT_LUX / NIGHT_BRIGHTNESS_DIM_LUX)

/**
 * Fensterhelligkeit der Nachtuhr aus dem Umgebungslicht. Logarithmisch, weil das
 * Auge so empfindet: ein Nachtlicht bleibt fast am Boden, ein beleuchteter Raum
 * hebt die Uhr an — gedimmt bleibt sie in beiden Fällen.
 */
internal fun nightBrightness(lux: Float?): Float {
    if (lux == null) return NIGHT_BRIGHTNESS_FLOOR
    val clamped = lux.coerceIn(NIGHT_BRIGHTNESS_DIM_LUX, NIGHT_BRIGHTNESS_LIT_LUX)
    val share = ln(clamped / NIGHT_BRIGHTNESS_DIM_LUX) / LUX_RANGE
    return NIGHT_BRIGHTNESS_FLOOR + share * (NIGHT_BRIGHTNESS_CEILING - NIGHT_BRIGHTNESS_FLOOR)
}
