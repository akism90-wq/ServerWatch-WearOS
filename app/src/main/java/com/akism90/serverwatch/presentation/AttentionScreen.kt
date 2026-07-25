package com.akism90.serverwatch.presentation

import androidx.compose.runtime.Composable
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.material3.Text
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxWidth

@Composable
fun AttentionScreen(
    alerts: List<Alert>,
    connected: Boolean
) {
    val displayAlerts =
        if (connected) {
            alerts
        } else {
            listOf(
                Alert(
                    severity = AlertSeverity.Problem,
                    title = "Connection lost",
                    message = "Unable to assess server health."
                )
            )
        }

    val title =
        when (displayAlerts.size) {
            0 -> "Attention"
            1 -> "1 Issue"
            else -> "${alerts.size} Issues"
        }

    ScalingLazyColumn {

        item {
            Header(title)
        }

        item {
            Text("")
        }

        if (displayAlerts.isEmpty()) {
            item {
                Text("✓ No attention required")
            }
        } else {
            displayAlerts.forEach { alert ->

                val icon = when (alert.severity) {
                    AlertSeverity.Problem -> "❌"
                    AlertSeverity.Warning -> "⚠️"
                    AlertSeverity.Information -> "ℹ"
                }

                item {
                    Text("$icon ${alert.title}")
                }

                item {
                    Text(
                        text = alert.message,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                }

                item {
                    Text("")
                }
            }
        }
    }
}