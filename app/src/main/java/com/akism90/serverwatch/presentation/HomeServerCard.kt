package com.akism90.serverwatch.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.wear.compose.material3.Card
import androidx.wear.compose.material3.Text

@Composable
fun HomeServerCard(
    name: String,
    online: Boolean,
    serviceState: ServiceState,
    onClick: () -> Unit
) {
    val statusSymbol = if (online) "●" else "○"
    val serviceStatus = serviceState.name

    Card(
        onClick = onClick
    ) {
        Column {
            Text("$name $statusSymbol")
            Text(serviceStatus)
        }
    }
}