
package com.xloudysage.telemetry.collectors

import android.app.ActivityManager
import android.content.Context
import android.text.format.Formatter

object MemoryCollector {

    fun collect(context: Context): Map<String, String> {
        val manager = context.getSystemService(
            Context.ACTIVITY_SERVICE
        ) as ActivityManager

        val memory = ActivityManager.MemoryInfo()

        manager.getMemoryInfo(memory)

        val total = memory.totalMem
        val available = memory.availMem
        val used = total - available
        val usage = used * 100.0 / total

        return linkedMapOf(
            "Total RAM" to Formatter.formatFileSize(context, total),
            "Used RAM" to Formatter.formatFileSize(context, used),
            "Available RAM" to Formatter.formatFileSize(context, available),
            "Usage" to "%.2f%%".format(usage),
            "Low memory threshold" to Formatter.formatFileSize(
                context, memory.threshold
            ),
            "Low memory" to if (memory.lowMemory) "Yes" else "No"
        )
    }
}
