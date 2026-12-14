
package com.xloudysage.telemetry.collectors

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager

object BatteryCollector {

    fun collect(context: Context): Map<String, String> {
        val manager = context.getSystemService(
            Context.BATTERY_SERVICE
        ) as BatteryManager

        val battery = context.registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        ) ?: return mapOf("Battery" to "Unavailable")

        val level = battery.getIntExtra(
            BatteryManager.EXTRA_LEVEL, -1
        )

        val temperature = battery.getIntExtra(
            BatteryManager.EXTRA_TEMPERATURE, 0
        ) / 10.0

        val voltage = battery.getIntExtra(
            BatteryManager.EXTRA_VOLTAGE, 0
        ) / 1000.0

        val current = manager.getIntProperty(
            BatteryManager.BATTERY_PROPERTY_CURRENT_NOW
        )

        val status = when (battery.getIntExtra(
            BatteryManager.EXTRA_STATUS, -1
        )) {
            BatteryManager.BATTERY_STATUS_CHARGING -> "Charging"
            BatteryManager.BATTERY_STATUS_DISCHARGING -> "Discharging"
            BatteryManager.BATTERY_STATUS_FULL -> "Full"
            BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "Not charging"
            else -> "Unknown"
        }

        return linkedMapOf(
            "Level" to "$level%",
            "Status" to status,
            "Temperature" to "$temperature °C",
            "Voltage" to "$voltage V",
            "Current" to if (current == Int.MIN_VALUE)
                "Unavailable" else "${current / 1000.0} mA",
            "Technology" to (
                    battery.getStringExtra(
                        BatteryManager.EXTRA_TECHNOLOGY
                    ) ?: "Unknown"
                    )
        )
    }
}
