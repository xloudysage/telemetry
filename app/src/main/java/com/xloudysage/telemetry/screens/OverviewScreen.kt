package com.xloudysage.telemetry.screens

import android.hardware.Sensor
import android.hardware.SensorManager
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.xloudysage.telemetry.collectors.*
import com.xloudysage.telemetry.components.SensorGraph
import kotlinx.coroutines.delay
import java.util.Locale

private data class SensorDefinition(
    val type: Int,
    val name: String,
    val unit: String,
    val labels: List<String>
)

private val sensorDefinitions = listOf(
    SensorDefinition(
        Sensor.TYPE_ACCELEROMETER,
        "Accelerometer",
        "m/s^2",
        listOf("X", "Y", "Z")
    ),
    SensorDefinition(
        Sensor.TYPE_GYROSCOPE,
        "Gyroscope",
        "rad/s",
        listOf("X", "Y", "Z")
    ),
    SensorDefinition(
        Sensor.TYPE_MAGNETIC_FIELD,
        "Magnetometer",
        "uT",
        listOf("X", "Y", "Z")
    ),
    SensorDefinition(
        Sensor.TYPE_LIGHT,
        "Ambient Light",
        "lux",
        listOf("Light")
    ),
    SensorDefinition(
        Sensor.TYPE_PRESSURE,
        "Atmospheric Pressure",
        "hPa",
        listOf("Pressure")
    )
)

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

private fun formatReading(value: Float): String {
    return String.format(Locale.US, "%.3f", value)
}

@Composable
private fun LiveSensorCard(
    definition: SensorDefinition,
    samples: List<SensorSample>,
    available: Boolean,
    registered: Boolean,
    running: Boolean,
    showGraphs: Boolean,
    pressureReference: Float?,
    onResetAltitude: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                definition.name,
                style = MaterialTheme.typography.titleLarge
            )

            val latest = samples.lastOrNull()

            when {
                !available -> Text("Sensor unavailable")
                running && !registered ->
                    Text("Sensor registration failed")
                !running && latest == null ->
                    Text("Monitoring paused")
                latest == null ->
                    Text("Waiting for readings...")
                else -> {
                    if (!running) {
                        Text("Paused - last reading")
                    }

                    for (axis in definition.labels.indices) {
                        Text(
                            "${definition.labels[axis]}: " +
                            "${formatReading(latest.values[axis])} " +
                            definition.unit
                        )
                    }

                    if (definition.type == Sensor.TYPE_PRESSURE) {
                        val pressure = latest.values.first()

                        if (
                            pressureReference != null &&
                            pressureReference > 0f &&
                            pressure > 0f
                        ) {
                            val altitude = SensorManager.getAltitude(
                                pressureReference,
                                pressure
                            )

                            Text(
                                "Relative altitude: " +
                                "${formatReading(altitude)} m"
                            )
                        }

                        OutlinedButton(
                            onClick = onResetAltitude
                        ) {
                            Text("Reset altitude reference")
                        }
                    }

                    if (showGraphs) {
                        Spacer(Modifier.height(8.dp))

                        SensorGraph(
                            samples = samples,
                            labels = definition.labels,
                            unit = definition.unit
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OverviewScreen(
    activity: ComponentActivity,
    modifier: Modifier = Modifier
) {
    val collector = remember(activity) {
        SensorCollector(activity)
    }

    val sensors = remember(collector) {
        collector.enumerate()
    }

    val availableSensors = remember(collector) {
        sensorDefinitions
            .filter { collector.hasSensor(it.type) }
            .map { it.type }
            .toSet()
    }

    var samples by remember {
        mutableStateOf<Map<Int, List<SensorSample>>>(emptyMap())
    }

    var registeredSensors by remember {
        mutableStateOf<Set<Int>>(emptySet())
    }

    var telemetry by remember {
        mutableStateOf(collectTelemetry(activity))
    }

    var samplingHz by rememberSaveable {
        mutableIntStateOf(10)
    }

    var monitoringEnabled by rememberSaveable {
        mutableStateOf(true)
    }

    var running by remember {
        mutableStateOf(false)
    }

    var showSensors by rememberSaveable {
        mutableStateOf(false)
    }

    var showGraphs by rememberSaveable {
        mutableStateOf(true)
    }

    var showFrequencyMenu by remember {
        mutableStateOf(false)
    }

    var pressureReference by remember {
        mutableStateOf<Float?>(null)
    }

    var refreshCount by remember {
        mutableIntStateOf(0)
    }

    DisposableEffect(
        activity,
        collector,
        samplingHz,
        monitoringEnabled
    ) {
        running = false

        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    if (monitoringEnabled) {
                        samples = emptyMap()
                        registeredSensors = collector.start(samplingHz)
                        running = true
                    }
                }

                Lifecycle.Event.ON_PAUSE -> {
                    samples = collector.snapshot()
                    collector.stop()
                    registeredSensors = emptySet()
                    running = false
                }

                else -> Unit
            }
        }

        activity.lifecycle.addObserver(observer)

        onDispose {
            activity.lifecycle.removeObserver(observer)
            collector.stop()
        }
    }

    LaunchedEffect(running, samplingHz) {
        if (running) {
            while (true) {
                samples = collector.snapshot()

                if (pressureReference == null) {
                    val pressure = samples[Sensor.TYPE_PRESSURE]
                        ?.lastOrNull()
                        ?.values
                        ?.firstOrNull()

                    if (pressure != null && pressure > 0f) {
                        pressureReference = pressure
                    }
                }

                delay(200)
            }
        }
    }

    LaunchedEffect(running) {
        if (running) {
            while (true) {
                telemetry = collectTelemetry(activity)
                refreshCount++
                delay(2000)
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                "Telemetry",
                style = MaterialTheme.typography.headlineLarge
            )

            Text(
                if (running) "Live monitoring active"
                else "Monitoring paused"
            )

            Text("Automatic refresh: 2 seconds")
            Text("Refresh count: $refreshCount")
        }

        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        monitoringEnabled = !monitoringEnabled
                    }
                ) {
                    Text(
                        if (monitoringEnabled) "Pause"
                        else "Resume"
                    )
                }

                OutlinedButton(
                    onClick = {
                        telemetry = collectTelemetry(activity)
                        refreshCount++
                    }
                ) {
                    Text("Refresh")
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Monitoring Settings",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Text("Requested sampling: $samplingHz Hz")
                    Text("Graph updates: 5 per second")

                    Box {
                        OutlinedButton(
                            onClick = {
                                showFrequencyMenu = true
                            }
                        ) {
                            Text("Change sampling frequency")
                        }

                        DropdownMenu(
                            expanded = showFrequencyMenu,
                            onDismissRequest = {
                                showFrequencyMenu = false
                            }
                        ) {
                            for (frequency in listOf(1, 5, 10, 25, 50)) {
                                DropdownMenuItem(
                                    text = {
                                        Text("$frequency Hz")
                                    },
                                    onClick = {
                                        samplingHz = frequency
                                        showFrequencyMenu = false
                                    }
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement =
                            Arrangement.SpaceBetween,
                        verticalAlignment =
                            androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        Text("Show live graphs")

                        Switch(
                            checked = showGraphs,
                            onCheckedChange = {
                                showGraphs = it
                            }
                        )
                    }
                }
            }
        }

        item {
            Text(
                "Live Sensors",
                style = MaterialTheme.typography.headlineMedium
            )
        }

        items(
            sensorDefinitions,
            key = { it.type }
        ) { definition ->
            LiveSensorCard(
                definition = definition,
                samples = samples[definition.type].orEmpty(),
                available = definition.type in availableSensors,
                registered = definition.type in registeredSensors,
                running = running,
                showGraphs = showGraphs,
                pressureReference = pressureReference,
                onResetAltitude = {
                    val pressure = samples[Sensor.TYPE_PRESSURE]
                        ?.lastOrNull()
                        ?.values
                        ?.firstOrNull()

                    if (pressure != null && pressure > 0f) {
                        pressureReference = pressure
                    }
                }
            )
        }

        item {
            Text(
                "Sensor Inventory",
                style = MaterialTheme.typography.titleLarge
            )

            Text("Detected sensors: ${sensors.size}")

            OutlinedButton(
                onClick = {
                    showSensors = !showSensors
                }
            ) {
                Text(
                    if (showSensors) "Hide sensors"
                    else "Show sensors"
                )
            }
        }

        if (showSensors) {
            items(sensors) { sensor ->
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {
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
                    }
                }
            }
        }

        for ((section, values) in telemetry) {
            item(key = "telemetry-$section") {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            section,
                            style = MaterialTheme.typography.titleLarge
                        )

                        for ((key, value) in values) {
                            Text("$key: $value")
                        }
                    }
                }
            }
        }
    }
}
