package com.akism90.serverwatch.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.akism90.serverwatch.R
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset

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

    val hasAttention =
        !connected || serverStatus.alerts.isNotEmpty()

    val attentionMessage =
        when {
            !connected ->
                "Connection lost\nUnable to assess server health"

            serverStatus.alerts.size == 1 ->
                serverStatus.alerts.first().title

            serverStatus.alerts.size > 1 ->
                "${serverStatus.alerts.size} issues need attention"

            else ->
                "No attention required"
        }

    val showHealthyCat =
        connected &&
                !hasAttention &&
                overallServiceState == ServiceState.Up

    ScalingLazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Header("ServerWatch")
        }


        if (showHealthyCat) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(97.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.sleeping_catt),
                        contentDescription = "Sleeping cat",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .offset(y = 15.dp),
                        contentScale = ContentScale.Crop
                    )
                }
            }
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