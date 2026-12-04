package app.atrium.feature.dream

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.SystemClock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Ambient-Lichtsensor → [NightDimPolicy]. Ohne Sensor bleibt [isDim] dauerhaft
 * false; die Einstellung meldet das Fehlen dann in der Oberfläche.
 */
class NightWatcher(context: Context) : SensorEventListener {

    private val sensorManager = context.getSystemService(SensorManager::class.java)
    private val sensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_LIGHT)
    private val policy = NightDimPolicy()

    private val _isDim = MutableStateFlow(false)
    val isDim: StateFlow<Boolean> = _isDim.asStateFlow()

    fun start() {
        val light = sensor ?: return
        sensorManager?.registerListener(this, light, SensorManager.SENSOR_DELAY_NORMAL)
    }

    fun stop() {
        sensorManager?.unregisterListener(this)
        _isDim.value = false
    }

    override fun onSensorChanged(event: SensorEvent) {
        _isDim.value = policy.onLux(event.values[0], SystemClock.elapsedRealtime())
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
