package com.akism90.serverwatch.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.material3.Card
import androidx.wear.compose.material3.Text
import java.util.Locale

@Composable
fun ServerScreen(
    server: ServerInfo,
    systemMetrics: SystemMetrics,
    services: List<ServiceHealth>,
    connected: Boolean
) {
    ScalingLazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Header(server.name)
        }

        if (!connected) {
            item {
                Card(
                    onClick = {}
                ) {
                    Text("Connection lost")
                    Text("Showing cached metrics")
                }
            }
        }

        item {
            Card(
                onClick = {}
            ) {
                MetricRow(
                    label = "Status",
                    value = if (connected) "Online" else "Offline"
                )

                MetricRow(
                    label = "CPU",
                    value = String.format(
                        Locale.UK,
                        "%.1f%%",
                        systemMetrics.cpuUsagePercent
                    )
                )

                MetricRow(
                    label = "RAM",
                    value = String.format(
                        Locale.UK,
                        "%.1f / %.1f GB",
                        systemMetrics.memoryUsedGb,
                        systemMetrics.memoryTotalGb
                    )
                )

                MetricRow(
                    label = "Temp",
                    value = if (systemMetrics.temperatureCelsius > 0.0) {
                        String.format(
                            Locale.UK,
                            "%.0f°C",
                            systemMetrics.temperatureCelsius
                        )
                    } else {
                        "—"
                    }
                )

                MetricRow(
                    label = "Load",
                    value = String.format(
                        Locale.UK,
                        "%.2f",
                        systemMetrics.loadAverage
                    )
                )

                MetricRow(
                    label = "Uptime",
                    value = formatUptime(
                        systemMetrics.uptimeSeconds
                    )
                )
            }
        }

        item {
            Card(
                onClick = {}
            ) {
                Text("Applications")

                Text("")

                services.forEach { service ->
                    MetricRow(
                        label = if (service.name == "qBittorrent") "qBit" else service.name,
                        value =
                            if (service.state == ServiceState.Up) {
                                "🟢"
                            } else {
                                "🔴"
                            }
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            maxLines = 1
        )

        Text(
            text = value,
            modifier = Modifier.weight(2f),
            textAlign = TextAlign.End,
            maxLines = 1
        )
    }
}

private fun formatUptime(
    uptimeSeconds: Long
): String {
    val totalHours = uptimeSeconds / 3600
    val days = totalHours / 24
    val hours = totalHours % 24

    return when {
        days > 0 ->
            "${days}d ${hours}h"

        totalHours > 0 ->
            "${totalHours}h"

        else ->
            "${uptimeSeconds / 60}m"
    }
}