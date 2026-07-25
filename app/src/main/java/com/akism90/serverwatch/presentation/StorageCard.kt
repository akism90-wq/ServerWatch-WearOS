package com.akism90.serverwatch.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.wear.compose.material3.Card
import androidx.wear.compose.material3.Text

@Composable
fun StorageCard(
    storage: StorageStatus,
    connected: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick
    ) {
        Column {
            Text(
                if (storage.warning) {
                    "Storage ⚠️"
                } else {
                    "Storage"
                }
            )

            if (!connected) {
                Text("Unable to assess")
            } else {
                Text("${storage.usedPercent}% used")
            }
        }
    }
}