package com.xloudysage.telemetry.screens

import android.app.Activity
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.xloudysage.telemetry.collectors.*

private fun collectTelemetry(
    activity: Activity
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
fun OverviewScreen(
    activity: Activity,
    modifier: Modifier = Modifier
) {
    var telemetry by remember {
        mutableStateOf(collectTelemetry(activity))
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

        Button(onClick = {
            telemetry = collectTelemetry(activity)
        }) {
            Text("Refresh")
        }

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
