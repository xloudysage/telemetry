package com.xloudysage.telemetry.collectors

import android.content.Context
import android.os.StatFs
import android.text.format.Formatter

object StorageCollector {

    fun collect(context: Context): Map<String, String> {
        val storage = StatFs(context.filesDir.path)

        val total = storage.totalBytes
        val free = storage.freeBytes
        val available = storage.availableBytes
        val used = total - free
        val usage = used * 100.0 / total

        return linkedMapOf(
            "Total storage" to Formatter.formatFileSize(context, total),
            "Used storage" to Formatter.formatFileSize(context, used),
            "Free storage" to Formatter.formatFileSize(context, free),
            "Available storage" to Formatter.formatFileSize(context, available),
            "Usage" to "%.2f%%".format(usage)
        )
    }
}
