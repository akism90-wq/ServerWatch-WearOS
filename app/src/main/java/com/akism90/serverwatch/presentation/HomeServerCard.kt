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
        when {
            !connected -> "🔴"
            serviceState == ServiceState.Up -> "🟢"
            else -> "🟡"
        }

    val statusText =
        when {
            !connected -> "Connection lost"
            serviceState == ServiceState.Up -> "Up"
            serviceState == ServiceState.Degraded -> "Services degraded"
            else -> "Services down"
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