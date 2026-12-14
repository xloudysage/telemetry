package com.xloudysage.telemetry

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.xloudysage.telemetry.ui.theme.TelemetryTheme

import android.os.Build
import android.os.BatteryManager
import android.content.Context
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.Column

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TelemetryTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
                        name = "Android",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current

    val batteryManager = context.getSystemService(
        Context.BATTERY_SERVICE
    ) as BatteryManager

    val batteryLevel = batteryManager.getIntProperty(
        BatteryManager.BATTERY_PROPERTY_CAPACITY
    )

    Column(modifier = modifier) {
        Text("Manufacturer: ${Build.MANUFACTURER}")
        Text("Model: ${Build.MODEL}")
        Text("Android: ${Build.VERSION.RELEASE}")
        Text("SDK: ${Build.VERSION.SDK_INT}")
        Text("Battery: $batteryLevel%")
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    TelemetryTheme {
        Greeting("Android")
    }
}