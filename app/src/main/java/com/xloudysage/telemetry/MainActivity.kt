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
import com.xloudysage.telemetry.collectors.DeviceCollector
import com.xloudysage.telemetry.collectors.BatteryCollector

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            MaterialTheme {
                Scaffold { innerPadding ->

                    var device by remember {
                        mutableStateOf(DeviceCollector.collect())
                    }

                    var battery by remember {
                        mutableStateOf(BatteryCollector.collect(this@MainActivity))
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
                            device = DeviceCollector.collect()
                            battery = BatteryCollector.collect(this@MainActivity)
                        }) {
                            Text("Refresh")
                        }

                        Spacer(Modifier.height(16.dp))

                        Text(
                            "Device",
                            style = MaterialTheme.typography.titleLarge
                        )

                        for ((key, value) in device) {
                            Text("$key: $value")
                        }

                        Spacer(Modifier.height(16.dp))
                        HorizontalDivider()
                        Spacer(Modifier.height(16.dp))

                        Text(
                            "Battery",
                            style = MaterialTheme.typography.titleLarge
                        )

                        for ((key, value) in battery) {
                            Text("$key: $value")
                        }
                    }
                }
            }
        }
    }
}
