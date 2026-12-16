package com.flipfocus.app.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class FlipDetector(
    context: Context,
    useProximity: Boolean = true
) : SensorEventListener {

    private val sensorManager: SensorManager? = context.getSystemService(SensorManager::class.java)
    private val accelerometer: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val proximity: Sensor? =
        if (useProximity) sensorManager?.getDefaultSensor(Sensor.TYPE_PROXIMITY) else null

    private val classifier = FaceDownClassifier()

    private var orientationDown = false
    private var proximityNear = true
    private var listening = false

    private val _faceDown = MutableStateFlow(false)
    val faceDown: StateFlow<Boolean> = _faceDown.asStateFlow()

    val isAvailable: Boolean get() = accelerometer != null

    fun start() {
        val sm = sensorManager ?: return
        val acc = accelerometer ?: return
        if (listening) return
        classifier.reset()
        orientationDown = false
        proximityNear = true
        _faceDown.value = false
        sm.registerListener(this, acc, SensorManager.SENSOR_DELAY_GAME)
        proximity?.let { sm.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL) }
        listening = true
    }

    fun stop() {
        if (!listening) return
        sensorManager?.unregisterListener(this)
        listening = false
        _faceDown.value = false
    }

    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_ACCELEROMETER ->
                orientationDown = classifier.update(event.values[0], event.values[1], event.values[2])

            Sensor.TYPE_PROXIMITY -> {
                val nearLimit = minOf(event.sensor.maximumRange, 5f)
                proximityNear = event.values[0] < nearLimit
            }
        }
        _faceDown.value = orientationDown && proximityNear
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}