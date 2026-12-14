package com.xloudysage.telemetry

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.xloudysage.telemetry.collectors.*

class MainActivity : ComponentActivity() {

    private fun collectTelemetry(): Map<String, Map<String, String>> {
        return linkedMapOf(
            "Device" to DeviceCollector.collect(),
            "Battery" to BatteryCollector.collect(this),
            "Memory" to MemoryCollector.collect(this),
            "Storage" to StorageCollector.collect(this),
            "Display" to DisplayCollector.collect(this)
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            MaterialTheme {
                Scaffold { innerPadding ->

                    var telemetry by remember {
                        mutableStateOf(collectTelemetry())
                    }

                    Column(
                        modifier = Modifier
                            .padding(innerPadding)
                            .padding(16.dp)
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            "Telemetry",
                            style = MaterialTheme.typography.headlineLarge
                        )

                        Button(onClick = {
                            telemetry = collectTelemetry()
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
            }
        }
    }
}
