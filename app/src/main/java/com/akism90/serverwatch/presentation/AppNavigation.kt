package com.akism90.serverwatch.presentation

import androidx.compose.runtime.Composable
import androidx.wear.compose.navigation.SwipeDismissableNavHost
import androidx.wear.compose.navigation.composable
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState

private const val HOME_ROUTE = "home"
private const val STORAGE_ROUTE = "storage"
private const val ATTENTION_ROUTE = "attention"
private const val SERVER_ROUTE = "server"
private const val DOWNLOADS_ROUTE = "downloads"

@Composable
fun AppNavigation(
    serverStatus: ServerStatus,
    connected: Boolean,
    lastSuccessfulUpdateMillis: Long?
) {
    val navController = rememberSwipeDismissableNavController()

    val currentServerStatus by rememberUpdatedState(serverStatus)

    val currentConnected by rememberUpdatedState(connected)

    val currentLastSuccessfulUpdateMillis by rememberUpdatedState(
        lastSuccessfulUpdateMillis
    )

    SwipeDismissableNavHost(
        navController = navController,
        startDestination = HOME_ROUTE
    ) {
        composable(HOME_ROUTE) {
            HomeScreen(
                serverStatus = currentServerStatus,
                connected = currentConnected,
                onAttentionClick = {
                    navController.navigate(ATTENTION_ROUTE)
                },
                onServerClick = {
                    navController.navigate(SERVER_ROUTE)
                },
                onStorageClick = {
                    navController.navigate(STORAGE_ROUTE)
                },
                onDownloadsClick = {
                    navController.navigate(DOWNLOADS_ROUTE)
                }
            )
        }

        composable(STORAGE_ROUTE) {
            StorageScreen(
                storage = currentServerStatus.storage,
                connected = currentConnected
            )
        }

        composable(ATTENTION_ROUTE) {
            AttentionScreen(
                alerts = currentServerStatus.alerts,
                connected = connected
            )
        }

        composable(SERVER_ROUTE) {
            ServerScreen(
                server = currentServerStatus.server,
                systemMetrics = currentServerStatus.systemMetrics,
                services = currentServerStatus.services,
                connected = currentConnected
            )
        }

        composable(DOWNLOADS_ROUTE) {
            DownloadsScreen(
                downloads = currentServerStatus.downloads,
                connected = currentConnected,
                lastSuccessfulUpdateMillis =
                    currentLastSuccessfulUpdateMillis,
                onDownloadClick = { download ->
                    println("Download tapped: ${download.title}")
                }
            )
        }
    }
}