package com.akism90.serverwatch.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.wear.compose.material3.Card
import androidx.wear.compose.material3.Text

@Composable
fun DownloadCard(
    downloads: List<DownloadStatus>,
    connected: Boolean,
    onClick: () -> Unit
) {
    val suspiciousDownloads =
        downloads.count { download ->
            download.suspicious
        }

    Card(
        onClick = onClick
    ) {
        Text("Downloads")

        if (!connected) {
            Text("Connection lost")
        } else if (downloads.isEmpty()) {
            Text("No active downloads")
        } else {
            Text(
                if (downloads.size == 1) {
                    "1 active"
                } else {
                    "${downloads.size} active"
                }
            )

            if (suspiciousDownloads > 0) {
                Text("⚠\uFE0F Large download")
            }
        }
    }
}
