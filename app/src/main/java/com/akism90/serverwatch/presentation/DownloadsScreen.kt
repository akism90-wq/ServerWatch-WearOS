package com.akism90.serverwatch.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.material3.Card
import androidx.wear.compose.material3.Text
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Alignment
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay


@Composable
fun DownloadsScreen(
    downloads: List<DownloadStatus>,
    connected: Boolean,
    lastSuccessfulUpdateMillis: Long?
) {

    var currentTimeMillis by remember {
        mutableLongStateOf(System.currentTimeMillis())
    }

    LaunchedEffect(connected) {
        while (!connected) {
            currentTimeMillis = System.currentTimeMillis()
            delay(20_000)
        }
    }

    ScalingLazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        item {
            Header("Downloads")
        }

        if (!connected) {
            item {
                Card(
                    onClick = {}
                ) {
                    Text("Connection lost")
                    Text("Showing cached data")
                    Text(
                        formatLastUpdated(
                            lastSuccessfulUpdateMillis =
                                lastSuccessfulUpdateMillis,
                            currentTimeMillis = currentTimeMillis
                        )
                    )
                }
            }
        }

        if (downloads.isEmpty()) {

            item {
                Card(
                    onClick = {}
                ) {
                    Text("No active downloads")
                    Text("Everything is quiet.")
                }
            }

        } else {

            items(downloads.size) { index ->

                val download = downloads[index]

                println("DownloadsScreen: ${download.progressPercent}")

                Card(
                    onClick = {}
                ) {
                    val displayText =
                        if (download.subtitle.isBlank()) {
                            download.title
                        } else {
                            "${download.title} (${download.subtitle})"
                        }

                    Text(displayText)

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Box(
                            modifier = Modifier.weight(1f)
                        ) {
                            DownloadProgressBar(
                                progressPercent = download.progressPercent
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Text("${download.progressPercent}%")
                    }
                    Text(
                        "${formatSpeed(download.downloadSpeedBytesPerSecond)} • " +
                                formatEta(download.etaSeconds)
                    )

                    Text(
                        "${formatSize(download.sizeGb)} • ${download.state}"
                    )

                    if (download.suspicious) {
                        Text("⚠\uFE0F Large download")
                    }
                }
            }
        }
    }
}
@Composable
private fun DownloadProgressBar(
    progressPercent: Int
) {
    val progressFraction =
        progressPercent.coerceIn(0, 100) / 100f

    val shape = RoundedCornerShape(4.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(shape)
            .background(Color.DarkGray)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progressFraction)
                .fillMaxHeight()
                .background(Color.White)
        )
    }
}

private fun formatLastUpdated(
    lastSuccessfulUpdateMillis: Long?,
    currentTimeMillis: Long
): String {
    if (lastSuccessfulUpdateMillis == null) {
        return "No successful update"
    }

    val elapsedSeconds =
        ((currentTimeMillis - lastSuccessfulUpdateMillis) / 1000)
            .coerceAtLeast(0)

    return when {
        elapsedSeconds < 60 ->
            "Updated ${elapsedSeconds}s ago"

        elapsedSeconds < 3600 ->
            "Updated ${elapsedSeconds / 60}m ago"

        else ->
            "Updated ${elapsedSeconds / 3600}h ago"
    }
}