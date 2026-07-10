package com.akism90.serverwatch.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.wear.compose.material3.Card
import androidx.wear.compose.material3.Text

@Composable
fun DownloadCard(
    download: DownloadStatus,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick
    ) {
        Column {
            Text("Downloads")
            Text(download.name)
            Text("${download.sizeGb} GB")
            Text("${download.progressPercent}%")
        }
    }
}