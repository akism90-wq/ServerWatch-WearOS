package com.akism90.serverwatch.presentation

import java.net.HttpURLConnection
import java.net.URL
import com.akism90.serverwatch.BuildConfig

object ServerWatchApi {

    /*
     * 10.0.2.2 is the Android emulator's special address for the
     * development machine hosting the emulator.
     */
    private val STATUS_URL = BuildConfig.SERVERWATCH_URL

    fun fetchStatusJson(): String {
        val connection = URL(STATUS_URL).openConnection() as HttpURLConnection

        return try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 5_000
            connection.readTimeout = 5_000

            connection.setRequestProperty(
                "X-ServerWatch-Api-Key",
                BuildConfig.SERVERWATCH_API_KEY
            )

            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                throw IllegalStateException(
                    "ServerWatch Agent returned HTTP ${connection.responseCode}"
                )
            }

            connection.inputStream
                .bufferedReader()
                .use { reader -> reader.readText() }
        } finally {
            connection.disconnect()
        }
    }
}