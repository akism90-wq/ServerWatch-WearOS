package com.akism90.serverwatch.presentation

import androidx.compose.runtime.Composable
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.material3.Text

@Composable
fun PlaceholderScreen(
    title: String
) {
    ScalingLazyColumn {
        item {
            Text(title)
        }

        item {
            Text("TODO")
        }
    }
}