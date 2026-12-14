
package com.xloudysage.telemetry.collectors

import android.os.Build
import android.os.SystemClock

object DeviceCollector {

    fun collect(): Map<String, String> {
        val uptime = SystemClock.elapsedRealtime() / 1000

        return linkedMapOf(
            "Manufacturer" to Build.MANUFACTURER,
            "Brand" to Build.BRAND,
            "Model" to Build.MODEL,
            "Device" to Build.DEVICE,
            "Product" to Build.PRODUCT,
            "Hardware" to Build.HARDWARE,
            "Board" to Build.BOARD,
            "Chipset" to if (Build.VERSION.SDK_INT >= 31)
                Build.SOC_MODEL else "Unavailable",
            "Android" to Build.VERSION.RELEASE,
            "SDK" to Build.VERSION.SDK_INT.toString(),
            "Security patch" to Build.VERSION.SECURITY_PATCH,
            "Architecture" to Build.SUPPORTED_ABIS.joinToString(", "),
            "CPU cores" to Runtime.getRuntime().availableProcessors().toString(),
            "Uptime" to "${uptime / 3600}h ${(uptime % 3600) / 60}m"
        )
    }
}
