package com.xloudysage.telemetry.collectors

import android.app.Activity
import android.os.Build

object DisplayCollector {

    @Suppress("DEPRECATION")
    fun collect(activity: Activity): Map<String, String> {
        val display = if (Build.VERSION.SDK_INT >= 30) {
            activity.display
        } else {
            activity.windowManager.defaultDisplay
        } ?: return mapOf("Display" to "Unavailable")

        val metrics = activity.resources.displayMetrics
        val mode = display.mode

        return linkedMapOf(
            "Width" to "${mode.physicalWidth} px",
            "Height" to "${mode.physicalHeight} px",
            "Resolution" to "${mode.physicalWidth} x ${mode.physicalHeight}",
            "Refresh rate" to "${display.refreshRate} Hz",
            "Density" to "${metrics.densityDpi} dpi",
            "Density scale" to metrics.density.toString(),
            "Supported refresh rates" to display.supportedModes
                .map { it.refreshRate }
                .distinct()
                .sorted()
                .joinToString(", ") { "$it Hz" }
        )
    }
}
