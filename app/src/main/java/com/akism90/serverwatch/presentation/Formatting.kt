package com.akism90.serverwatch.presentation

import java.util.Locale

fun formatSpeed(bytesPerSecond: Long): String {
    val kilobytesPerSecond = bytesPerSecond / 1024.0
    val megabytesPerSecond = kilobytesPerSecond / 1024.0

    return when {
        bytesPerSecond <= 0L ->
            "0 KB/s"

        megabytesPerSecond >= 1.0 ->
            String.format(
                Locale.UK,
                "%.1f MB/s",
                megabytesPerSecond
            )

        else ->
            String.format(
                Locale.UK,
                "%.0f KB/s",
                kilobytesPerSecond
            )
    }
}

fun formatEta(seconds: Long): String {
    if (seconds <= 0L) {
        return "Calculating"
    }

    if (seconds < 60L) {
        return "<1m left"
    }

    val totalMinutes = seconds / 60L

    if (totalMinutes < 60L) {
        return "${totalMinutes}m left"
    }

    val hours = totalMinutes / 60L
    val minutes = totalMinutes % 60L

    return if (minutes == 0L) {
        "${hours}h left"
    } else {
        "${hours}h ${minutes}m left"
    }
}

fun formatSize(sizeGb: Double): String {
    return if (sizeGb < 1.0) {
        String.format(
            Locale.UK,
            "%.0f MB",
            sizeGb * 1024.0
        )
    } else {
        String.format(
            Locale.UK,
            "%.2f GB",
            sizeGb
        )
    }
}