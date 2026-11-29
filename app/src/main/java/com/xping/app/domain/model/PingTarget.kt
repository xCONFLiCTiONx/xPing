package com.xping.app.domain.model

data class PingTarget(
    val id: String = java.util.UUID.randomUUID().toString(),
    val host: String,
    val name: String,
    val isFavorite: Boolean = false,
    val iconName: String = "dns",
    val lastPingMs: Long? = null,
    val healthStatus: HealthStatus = HealthStatus.UNKNOWN
)

enum class HealthStatus {
    EXCELLENT, // < 30 ms
    GOOD,      // 30 - 80 ms
    FAIR,      // 80 - 150 ms
    POOR,      // > 150 ms
    OFFLINE,   // 100% loss / timeout
    UNKNOWN
}
