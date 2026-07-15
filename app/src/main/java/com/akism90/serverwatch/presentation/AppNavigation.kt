package com.akism90.serverwatch.presentation

import androidx.compose.runtime.Composable
import androidx.wear.compose.navigation.SwipeDismissableNavHost
import androidx.wear.compose.navigation.composable
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController

private const val HOME_ROUTE = "home"
private const val STORAGE_ROUTE = "storage"
private const val ATTENTION_ROUTE = "attention"
private const val SERVER_ROUTE = "server"
private const val DOWNLOADS_ROUTE = "downloads"

@Composable
fun AppNavigation(
    serverStatus: ServerStatus
) {
    val navController = rememberSwipeDismissableNavController()

    SwipeDismissableNavHost(
        navController = navController,
        startDestination = HOME_ROUTE
    ) {
        composable(HOME_ROUTE) {
            HomeScreen(
                serverStatus = serverStatus,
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
                storage = serverStatus.storage
            )
        }
        composable(ATTENTION_ROUTE) {
            PlaceholderScreen("Attention")
        }

        composable(SERVER_ROUTE) {
            PlaceholderScreen("Server")
        }

        composable(DOWNLOADS_ROUTE) {
            DownloadsScreen(
                downloads = serverStatus.downloads
            )
        }
    }
}