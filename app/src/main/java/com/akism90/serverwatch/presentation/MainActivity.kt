package com.akism90.serverwatch.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.ui.tooling.preview.WearPreviewDevices
import androidx.wear.compose.ui.tooling.preview.WearPreviewFontScales
import com.akism90.serverwatch.presentation.theme.ServerWatchTheme
import android.util.Log
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import kotlinx.coroutines.withContext
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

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

    LaunchedEffect(Unit) {
        try {
            val responseJson = withContext(Dispatchers.IO) {
                ServerWatchApi.fetchStatusJson()
            }

            val jsonParser = Json {
                /*
                 * The backend currently returns alerts, which the Wear app
                 * does not model yet.
                 */
                ignoreUnknownKeys = true
            }

            serverStatus = jsonParser.decodeFromString(responseJson)

        } catch (exception: Exception) {
            loadingError = exception.message ?: "Unknown error"
        }
    }

    ServerWatchTheme {
        AppScaffold {
            when {
                serverStatus != null -> {
                    AppNavigation(
                        serverStatus = serverStatus!!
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