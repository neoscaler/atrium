package app.atrium.feature.dream

/**
 * Hysterese um die Entscheidung "dunkel genug". Rein unter [enterLux] für
 * [enterHoldMs], zurück erst über [exitLux] für [exitHoldMs]. Einzelne
 * Ausreißer (Taschenlampe, vorbeifahrendes Auto) kippen den Modus nicht.
 */
class NightDimPolicy(
    private val enterLux: Float = 5f,
    private val exitLux: Float = 20f,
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
 * Nachtmodus des Dreams: Licht hat Vorrang. Mit Sensor dimmt auch das
 * Schlafffenster nur bei bestätigter Dunkelheit; ohne Sensor bleibt es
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
    if (!hasLightSensor) return sleeping
    return (nightDimEnabled || sleeping) && dark
}
