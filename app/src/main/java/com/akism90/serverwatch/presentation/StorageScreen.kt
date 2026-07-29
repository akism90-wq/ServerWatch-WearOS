package com.akism90.serverwatch.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.material3.Card
import androidx.wear.compose.material3.Text
import java.util.Locale

@Composable
fun StorageScreen(
    storage: StorageStatus,
    connected: Boolean
) {
    ScalingLazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Header("Storage")
        }
        if (!connected) {
            item {
                Card(
                    onClick = {}
                ) {
                    Text("Connection lost")
                    Text("Showing cached storage data")
                }
            }
        }

        item {
            Card(
                onClick = {}
            ) {
                Text(
                    if (storage.warning) {
                        "Storage Warning"
                    } else {
                        "${storage.usedPercent}% Used"
                    }
                )

                if (storage.warning) {
                    Text("${storage.usedPercent}% Used")
                }

                Text(
                    String.format(
                        Locale.UK,
                        "%.1f / %.1f GB",
                        storage.usedGb,
                        storage.totalGb
                    )
                )

                Text(
                    String.format(
                        Locale.UK,
                        "%.1f GB Free",
                        storage.freeGb
                    )
                )
            }
        }

        items(storage.categories.size) { index ->

            val category = storage.categories[index]

            Card(
                onClick = {}
            ) {
                Text(category.name)

                Text(
                    String.format(
                        Locale.UK,
                        "%.1f GB",
                        category.usedGb
                    )
                )
            }
        }
    }
}