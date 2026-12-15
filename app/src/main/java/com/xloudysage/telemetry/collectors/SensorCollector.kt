package com.xloudysage.telemetry.collectors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import java.util.ArrayDeque

data class SensorSample(
    val timestampNanos: Long,
    val values: List<Float>
)

class SensorCollector(context: Context) : SensorEventListener {

    private val manager = context.getSystemService(
        Context.SENSOR_SERVICE
    ) as SensorManager

    private val sensorTypes = listOf(
        Sensor.TYPE_ACCELEROMETER,
        Sensor.TYPE_GYROSCOPE,
        Sensor.TYPE_MAGNETIC_FIELD,
        Sensor.TYPE_LIGHT,
        Sensor.TYPE_PRESSURE
    )

    private val histories =
        mutableMapOf<Int, ArrayDeque<SensorSample>>()

    private val registeredTypes = mutableSetOf<Int>()

    fun enumerate(): List<Sensor> {
        return manager.getSensorList(Sensor.TYPE_ALL)
            .sortedBy { it.name }
    }

    fun hasSensor(type: Int): Boolean {
        return manager.getDefaultSensor(type) != null
    }

    fun start(frequency: Int): Set<Int> {
        stop()
        histories.clear()

        val samplingPeriod = 1000000 / frequency.coerceIn(1, 50)

        for (type in sensorTypes) {
            val sensor = manager.getDefaultSensor(type) ?: continue

            try {
                if (manager.registerListener(
                    this,
                    sensor,
                    samplingPeriod
                )) {
                    registeredTypes.add(type)
                }
            } catch (_: SecurityException) {
                continue
            }
        }

        return registeredTypes.toSet()
    }

    fun stop() {
        manager.unregisterListener(this)
        registeredTypes.clear()
    }

    fun snapshot(): Map<Int, List<SensorSample>> {
        return histories.mapValues { it.value.toList() }
    }

    override fun onSensorChanged(event: SensorEvent) {
        val type = event.sensor.type

        if (type !in registeredTypes) return

        val axisCount = when (type) {
            Sensor.TYPE_LIGHT,
            Sensor.TYPE_PRESSURE -> 1
            else -> 3
        }

        if (event.values.size < axisCount) return

        val values = event.values.take(axisCount)

        if (values.any { !it.isFinite() }) return

        val sample = SensorSample(
            event.timestamp,
            values
        )

        val history = histories.getOrPut(type) {
            ArrayDeque<SensorSample>()
        }

        history.addLast(sample)

        val cutoff = sample.timestampNanos - 10000000000L

        while (history.size > 600) {
            history.removeFirst()
        }

        while (
            history.isNotEmpty() &&
            history.peekFirst().timestampNanos < cutoff
        ) {
            history.removeFirst()
        }
    }

    override fun onAccuracyChanged(
        sensor: Sensor?,
        accuracy: Int
    ) {
    }
}
