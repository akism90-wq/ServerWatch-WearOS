package com.akism90.serverwatch.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn

@Composable
fun HomeScreen(
    serverStatus: ServerStatus,
    onAttentionClick: () -> Unit,
    onServerClick: () -> Unit,
    onStorageClick: () -> Unit,
    onDownloadsClick: () -> Unit
) {
    val overallServiceState = when {
        serverStatus.services.any { it.state == ServiceState.Down } ->
            ServiceState.Down

        serverStatus.services.any { it.state == ServiceState.Degraded } ->
            ServiceState.Degraded

        else ->
            ServiceState.Up
    }

    ScalingLazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Header("ServerWatch")
        }

        item {
            AttentionCard(
                hasAttention = false,
                message = "No attention required",
                onClick = onAttentionClick
            )
        }

        item {
            HomeServerCard(
                name = serverStatus.server.name,
                online = serverStatus.server.online,
                serviceState = overallServiceState,
                onClick = onServerClick
            )
        }

        item {
            StorageCard(
                storage = serverStatus.storage,
                onClick = onStorageClick
            )
        }

        item {
            DownloadCard(
                downloads = serverStatus.downloads,
                onClick = onDownloadsClick
            )
        }
    }
}
