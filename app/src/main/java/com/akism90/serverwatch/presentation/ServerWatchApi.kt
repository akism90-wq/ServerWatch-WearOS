package com.akism90.serverwatch.presentation

import java.net.HttpURLConnection
import java.net.URL
import com.akism90.serverwatch.BuildConfig
import java.io.OutputStreamWriter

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

    fun deleteDownload(hash: String) {
        val deleteUrl =
            STATUS_URL.replace("/status", "/downloads/delete")

        val connection =
            URL(deleteUrl).openConnection() as HttpURLConnection

        try {
            connection.requestMethod = "POST"
            connection.connectTimeout = 5_000
            connection.readTimeout = 5_000
            connection.doOutput = true

            connection.setRequestProperty(
                "Content-Type",
                "application/json"
            )

            connection.setRequestProperty(
                "X-ServerWatch-Api-Key",
                BuildConfig.SERVERWATCH_API_KEY
            )

            OutputStreamWriter(connection.outputStream).use { writer ->
                writer.write("""{"hash":"$hash"}""")
            }

            if (connection.responseCode != HttpURLConnection.HTTP_NO_CONTENT) {
                throw IllegalStateException(
                    "ServerWatch Agent returned HTTP ${connection.responseCode}"
                )
            }
        } finally {
            connection.disconnect()
        }
    }
}