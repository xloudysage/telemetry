package com.xloudysage.telemetry.screens

import android.hardware.Sensor
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.xloudysage.telemetry.collectors.*
import kotlinx.coroutines.delay
import java.util.Locale

private fun collectTelemetry(
    activity: ComponentActivity
): Map<String, Map<String, String>> {

    return linkedMapOf(
        "Device" to DeviceCollector.collect(),
        "Battery" to BatteryCollector.collect(activity),
        "Memory" to MemoryCollector.collect(activity),
        "Storage" to StorageCollector.collect(activity),
        "Display" to DisplayCollector.collect(activity)
    )
}

@Composable
private fun SensorSection(
    name: String,
    unit: String,
    values: List<Float>?,
    available: Boolean,
    registered: Boolean,
    active: Boolean
) {
    Text(
        name,
        style = MaterialTheme.typography.titleLarge
    )

    Spacer(Modifier.height(8.dp))

    when {
        !available -> Text("Sensor unavailable")
        !active -> Text("Monitoring paused")
        !registered -> Text("Sensor registration failed")
        values == null -> Text("Waiting for readings...")
        else -> {
            val axes = listOf("X", "Y", "Z")

            for (index in axes.indices) {
                val value = String.format(
                    Locale.US,
                    "%.3f",
                    values[index]
                )

                Text("${axes[index]}: $value $unit")
            }
        }
    }

    Spacer(Modifier.height(16.dp))
    HorizontalDivider()
    Spacer(Modifier.height(16.dp))
}

@Composable
fun OverviewScreen(
    activity: ComponentActivity,
    modifier: Modifier = Modifier
) {
    val sensorCollector = remember(activity) {
        SensorCollector(activity)
    }

    val sensors = remember(sensorCollector) {
        sensorCollector.enumerate()
    }

    val readings = remember {
        mutableStateMapOf<Int, List<Float>>()
    }

    var registeredSensors by remember {
        mutableStateOf<Set<Int>>(emptySet())
    }

    var telemetry by remember {
        mutableStateOf(collectTelemetry(activity))
    }

    var active by remember {
        mutableStateOf(false)
    }

    var showSensors by remember {
        mutableStateOf(false)
    }

    var refreshCount by remember {
        mutableIntStateOf(0)
    }

    DisposableEffect(activity, sensorCollector) {

        val observer = LifecycleEventObserver { _, event ->

            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    readings.clear()

                    registeredSensors = sensorCollector.start {
                        type, values ->

                        readings[type] = values
                    }

                    active = true
                }

                Lifecycle.Event.ON_PAUSE -> {
                    active = false
                    sensorCollector.stop()
                    registeredSensors = emptySet()
                    readings.clear()
                }

                else -> Unit
            }
        }

        activity.lifecycle.addObserver(observer)

        onDispose {
            activity.lifecycle.removeObserver(observer)
            sensorCollector.stop()
        }
    }

    LaunchedEffect(active) {
        if (active) {
            while (true) {
                telemetry = collectTelemetry(activity)
                refreshCount++
                delay(2000)
            }
        }
    }

    Column(
        modifier = modifier
            .padding(16.dp)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            "Telemetry",
            style = MaterialTheme.typography.headlineLarge
        )

        Spacer(Modifier.height(8.dp))

        Text(
            if (active) "Live monitoring active"
            else "Monitoring paused"
        )

        Text("Automatic refresh: 2 seconds")
        Text("Refresh count: $refreshCount")

        Button(onClick = {
            telemetry = collectTelemetry(activity)
            refreshCount++
        }) {
            Text("Refresh")
        }

        Spacer(Modifier.height(16.dp))
        HorizontalDivider()
        Spacer(Modifier.height(16.dp))

        Text(
            "Live Sensors",
            style = MaterialTheme.typography.headlineMedium
        )

        Text("Requested sampling rate: 10 Hz")

        Spacer(Modifier.height(16.dp))

        SensorSection(
            name = "Accelerometer",
            unit = "m/s2",
            values = readings[Sensor.TYPE_ACCELEROMETER],
            available = sensorCollector.hasSensor(
                Sensor.TYPE_ACCELEROMETER
            ),
            registered = Sensor.TYPE_ACCELEROMETER in registeredSensors,
            active = active
        )

        SensorSection(
            name = "Gyroscope",
            unit = "rad/s",
            values = readings[Sensor.TYPE_GYROSCOPE],
            available = sensorCollector.hasSensor(
                Sensor.TYPE_GYROSCOPE
            ),
            registered = Sensor.TYPE_GYROSCOPE in registeredSensors,
            active = active
        )

        SensorSection(
            name = "Magnetometer",
            unit = "uT",
            values = readings[Sensor.TYPE_MAGNETIC_FIELD],
            available = sensorCollector.hasSensor(
                Sensor.TYPE_MAGNETIC_FIELD
            ),
            registered = Sensor.TYPE_MAGNETIC_FIELD in registeredSensors,
            active = active
        )

        Text(
            "Sensor Inventory",
            style = MaterialTheme.typography.titleLarge
        )

        Text("Detected sensors: ${sensors.size}")

        OutlinedButton(onClick = {
            showSensors = !showSensors
        }) {
            Text(
                if (showSensors) "Hide sensors"
                else "Show sensors"
            )
        }

        if (showSensors) {
            for (sensor in sensors) {
                Spacer(Modifier.height(8.dp))

                Text(
                    sensor.name,
                    style = MaterialTheme.typography.titleMedium
                )

                Text("Vendor: ${sensor.vendor}")
                Text("Type: ${sensor.type}")
                Text("Identifier: ${sensor.stringType}")
                Text("Version: ${sensor.version}")
                Text("Maximum range: ${sensor.maximumRange}")
                Text("Resolution: ${sensor.resolution}")
                Text("Power: ${sensor.power} mA")
                Text("Minimum delay: ${sensor.minDelay} us")
                Text("Wake-up sensor: ${sensor.isWakeUpSensor}")

                Spacer(Modifier.height(8.dp))
                HorizontalDivider()
            }
        }

        Spacer(Modifier.height(16.dp))
        HorizontalDivider()

        for ((section, values) in telemetry) {
            Spacer(Modifier.height(16.dp))

            Text(
                section,
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(Modifier.height(8.dp))

            for ((key, value) in values) {
                Text("$key: $value")
            }

            Spacer(Modifier.height(16.dp))
            HorizontalDivider()
        }
    }
}
