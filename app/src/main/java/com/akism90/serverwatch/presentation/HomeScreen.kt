package com.akism90.serverwatch.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn

@Composable
fun HomeScreen(
    serverStatus: ServerStatus,
    connected: Boolean,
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

    val suspiciousDownloads =
        serverStatus.downloads.count { download ->
            download.suspicious
        }

    val hasAttention =
        !connected ||
                serverStatus.storage.warning ||
                suspiciousDownloads > 0

    val attentionMessage =
        when {
            !connected ->
                "Connection lost\nUnable to assess server health"

            serverStatus.storage.warning ->
                "${serverStatus.storage.freeGb} GB free"

            suspiciousDownloads == 1 ->
                "Large download"

            suspiciousDownloads > 1 ->
                "$suspiciousDownloads large downloads"

            else ->
                "No attention required"
        }

    ScalingLazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Header("ServerWatch")
        }

        item {
            AttentionCard(
                hasAttention = hasAttention,
                message = attentionMessage,
                onClick = onAttentionClick
            )
        }

        item {
            HomeServerCard(
                name = serverStatus.server.name,
                online = serverStatus.server.online,
                connected = connected,
                serviceState = overallServiceState,
                onClick = onServerClick
            )
        }

        item {
            StorageCard(
                storage = serverStatus.storage,
                connected = connected,
                onClick = onStorageClick
            )
        }

        item {
            DownloadCard(
                downloads = serverStatus.downloads,
                connected = connected,
                onClick = onDownloadsClick
            )
        }
    }
}