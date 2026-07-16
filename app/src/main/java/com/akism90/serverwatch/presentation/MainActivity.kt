package com.akism90.serverwatch.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.ui.tooling.preview.WearPreviewDevices
import androidx.wear.compose.ui.tooling.preview.WearPreviewFontScales
import com.akism90.serverwatch.presentation.theme.ServerWatchTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlin.time.Duration.Companion.seconds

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
    var serverStatus by remember {
        mutableStateOf<ServerStatus?>(null)
    }

    var loadingError by remember {
        mutableStateOf<String?>(null)
    }

    var connected by remember {
        mutableStateOf(false)
    }

    var lastSuccessfulUpdateMillis by remember {
        mutableStateOf<Long?>(null)
    }

    LaunchedEffect(Unit) {
        val jsonParser = Json {
            ignoreUnknownKeys = true
        }

        while (isActive) {
            try {
                val responseJson = withContext(Dispatchers.IO) {
                    ServerWatchApi.fetchStatusJson()
                }

                serverStatus =
                    jsonParser.decodeFromString<ServerStatus>(responseJson)

                connected = true
                lastSuccessfulUpdateMillis = System.currentTimeMillis()
                loadingError = null

            } catch (exception: Exception) {
                connected = false

                if (serverStatus == null) {
                    loadingError =
                        exception.message ?: "Unknown error"
                }
            }

            delay(5.seconds)
        }
    }

    ServerWatchTheme {
        AppScaffold {
            when {
                serverStatus != null -> {
                    AppNavigation(
                        serverStatus = serverStatus!!,
                        connected = connected,
                        lastSuccessfulUpdateMillis = lastSuccessfulUpdateMillis
                    )
                }

                loadingError != null -> {
                    PlaceholderScreen(
                        title = "Connection failed"
                    )
                }

                else -> {
                    PlaceholderScreen(
                        title = "Connecting..."
                    )
                }
            }
        }
    }
}


@WearPreviewDevices
@WearPreviewFontScales
@Composable


fun DefaultPreview() {
    WearApp()
}