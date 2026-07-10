package com.akism90.serverwatch.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.ui.tooling.preview.WearPreviewDevices
import androidx.wear.compose.ui.tooling.preview.WearPreviewFontScales
import com.akism90.serverwatch.presentation.theme.ServerWatchTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WearApp()
        }
    }
}

@Composable
fun WearApp() {

    val serverStatus = ServerStatus(
        server = ServerInfo(
            name = "grey-area",
            online = true
        ),
        storage = StorageStatus(
            usedPercent = 42
        ),
        download = DownloadStatus(
            name = "Alien Romulus",
            sizeGb = 72.4,
            progressPercent = 14
        ),
        serviceHealth = ServiceHealth(
            state = ServiceState.Up
        )
    )

    ServerWatchTheme {
        AppScaffold {
            AppNavigation(serverStatus)
        }
    }
}


@WearPreviewDevices
@WearPreviewFontScales
@Composable


fun DefaultPreview() {
    WearApp()
}