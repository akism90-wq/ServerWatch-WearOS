package com.akism90.serverwatch.presentation

import kotlinx.serialization.Serializable

@Serializable
data class ServerStatus(
    val server: ServerInfo,
    val storage: StorageStatus,
    val downloads: List<DownloadStatus>,
    val services: List<ServiceHealth>,
    val alerts: List<Alert>,
    val systemMetrics: SystemMetrics
)

@Serializable
data class SystemMetrics(
    val cpuUsagePercent: Double,
    val memoryUsedGb: Double,
    val memoryTotalGb: Double,
    val temperatureCelsius: Double,
    val loadAverage: Double,
    val uptimeSeconds: Long
)

@Serializable
data class ServerInfo(
    val name: String,
    val online: Boolean,
    val operatingSystem: String
) {
    val statusSymbol: String
        get() = if (online) "●" else "○"
}

@Serializable
data class StorageStatus(
    val path: String,
    val usedPercent: Int,
    val usedGb: Double,
    val freeGb: Double,
    val totalGb: Double,
    val categories: List<StorageCategoryStatus>,
    val warning: Boolean
)

@Serializable
data class StorageCategoryStatus(
    val name: String,
    val usedGb: Double
)

@Serializable
data class DownloadStatus(
    val hash: String,
    val name: String,
    val title: String,
    val subtitle: String,
    val sizeGb: Double,
    val progressPercent: Int,
    val downloadSpeedBytesPerSecond: Long,
    val etaSeconds: Long,
    val amountLeftGb: Double,
    val state: String,
    val suspicious: Boolean
)

@Serializable
data class ServiceHealth(
    val name: String,
    val state: ServiceState,
    val detail: String
)

@Serializable
data class Alert(
    val severity: AlertSeverity,
    val title: String,
    val message: String
)

@Serializable
enum class AlertSeverity {
    Information,
    Warning,
    Problem
}