package com.xloudysage.telemetry.collectors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager

class SensorCollector(context: Context) : SensorEventListener {

    private val manager = context.getSystemService(
        Context.SENSOR_SERVICE
    ) as SensorManager

    private val sensorTypes = listOf(
        Sensor.TYPE_ACCELEROMETER,
        Sensor.TYPE_GYROSCOPE,
        Sensor.TYPE_MAGNETIC_FIELD
    )

    private var onReading: ((Int, List<Float>) -> Unit)? = null

    fun enumerate(): List<Sensor> {
        return manager.getSensorList(Sensor.TYPE_ALL)
            .sortedBy { it.name }
    }

    fun hasSensor(type: Int): Boolean {
        return manager.getDefaultSensor(type) != null
    }

    fun start(callback: (Int, List<Float>) -> Unit): Set<Int> {
        stop()

        onReading = callback

        val registered = mutableSetOf<Int>()

        for (type in sensorTypes) {
            val sensor = manager.getDefaultSensor(type)

            if (sensor != null) {
                try {
                    if (manager.registerListener(this, sensor, 100000)) {
                        registered.add(type)
                    }
                } catch (_: SecurityException) {
                    continue
                }
            }
        }

        return registered
    }

    fun stop() {
        manager.unregisterListener(this)
        onReading = null
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.values.size >= 3) {
            onReading?.invoke(
                event.sensor.type,
                event.values.take(3)
            )
        }
    }

    override fun onAccuracyChanged(
        sensor: Sensor?,
        accuracy: Int
    ) {
    }
}
