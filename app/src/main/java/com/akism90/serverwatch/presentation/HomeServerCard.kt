package com.akism90.serverwatch.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.wear.compose.material3.Card
import androidx.wear.compose.material3.Text

@Composable
fun HomeServerCard(
    name: String,
    online: Boolean,
    connected: Boolean,
    serviceState: ServiceState,
    onClick: () -> Unit
) {

    val serviceStatus = serviceState.name
    val statusSymbol =
        if (connected && online) "●" else "○"

    val statusText =
        if (!connected) {
            "Connection lost"
        } else {
            serviceState.name
        }

    Card(
        onClick = onClick
    ) {
        Column {
            Text("$name $statusSymbol")
            Text(statusText)
        }
    }
}