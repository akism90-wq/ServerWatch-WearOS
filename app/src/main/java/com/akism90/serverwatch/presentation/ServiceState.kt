package com.akism90.serverwatch.presentation

import kotlinx.serialization.Serializable

@Serializable
enum class ServiceState {
    Up,
    Degraded,
    Down
}