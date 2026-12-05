package app.atrium.feature.dream

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Ambient-Lichtsensor → [NightDimPolicy]. Viele Sensoren melden nur bei
 * Wertänderung; der Takt rechnet die Haltezeiten deshalb auch ohne neues
 * Event weiter. Ohne Sensor bleibt [isDim] dauerhaft false; die Einstellung
 * meldet das Fehlen dann in der Oberfläche.
 */
class NightWatcher(context: Context) : SensorEventListener {

    private val sensorManager = context.getSystemService(SensorManager::class.java)
    private val sensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_LIGHT)
    private val policy = NightDimPolicy()
    private val handler = Handler(Looper.getMainLooper())
    private var lastLux: Float? = null

    private val tick = object : Runnable {
        override fun run() {
            evaluate()
            handler.postDelayed(this, TICK_MS)
        }
    }

    private val _isDim = MutableStateFlow(false)
    val isDim: StateFlow<Boolean> = _isDim.asStateFlow()

    private val _isBright = MutableStateFlow(false)
    val isBright: StateFlow<Boolean> = _isBright.asStateFlow()

    /** Ohne Sensor kann Licht den Nachtmodus nicht wecken. */
    val hasLightSensor: Boolean get() = sensor != null

    fun start() {
        val light = sensor ?: return
        sensorManager?.registerListener(this, light, SensorManager.SENSOR_DELAY_NORMAL)
        handler.post(tick)
    }

    fun stop() {
        handler.removeCallbacks(tick)
        sensorManager?.unregisterListener(this)
        lastLux = null
        policy.reset()
        _isDim.value = false
        _isBright.value = false
    }

    override fun onSensorChanged(event: SensorEvent) {
        lastLux = event.values[0]
        evaluate()
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    private fun evaluate() {
        val lux = lastLux ?: return
        val now = SystemClock.elapsedRealtime()
        _isDim.value = policy.onLux(lux, now)
        _isBright.value = policy.isBright
    }

    private companion object {
        const val TICK_MS = 1_000L
    }
}
