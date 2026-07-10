package com.akism90.serverwatch.presentation

data class ServerStatus(
    val server: ServerInfo,
    val storage: StorageStatus,
    val download: DownloadStatus,
    val serviceHealth: ServiceHealth
)

data class ServerInfo(
    val name: String,
    val online: Boolean
) {
    val statusSymbol: String
        get() = if (online) "●" else "○"
}

data class StorageStatus(
    val usedPercent: Int
)

data class DownloadStatus(
    val name: String,
    val sizeGb: Double,
    val progressPercent: Int
)

data class ServiceHealth(
    val state: ServiceState
)