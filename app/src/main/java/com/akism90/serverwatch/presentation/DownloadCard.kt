package com.akism90.serverwatch.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.wear.compose.material3.Card
import androidx.wear.compose.material3.Text

@Composable
fun DownloadCard(
    downloads: List<DownloadStatus>,
    onClick: () -> Unit
) {
    val suspiciousDownloads = downloads.count { it.suspicious }

    Card(
        onClick = onClick
    ) {
        Column {

            Text("Downloads")

            when {
                downloads.isEmpty() -> {
                    Text("No active downloads")
                    Text("Everything is quiet.")
                }

                suspiciousDownloads > 0 -> {
                    Text("${downloads.size} active")
                    Text("⚠ Large download")
                }

                else -> {
                    Text("${downloads.size} active")
                    Text("No issues")
                }
            }
        }
    }
}