package com.akism90.serverwatch.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.wear.compose.material3.Card
import androidx.wear.compose.material3.Text

@Composable
fun AttentionCard(
    hasAttention: Boolean,
    message: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick
    ) {
        Column {
            if (hasAttention) {
                Text("⚠️ Attention Required")
            } else {
                Text("☕ System Healthy")
            }

            Text(message)
        }
    }
}