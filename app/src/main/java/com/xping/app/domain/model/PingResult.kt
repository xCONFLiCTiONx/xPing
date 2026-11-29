package com.xping.app.domain.model

data class PingResult(
    val sequence: Int,
    val bytes: Int,
    val timeMs: Float,
    val ttl: Int,
    val timestamp: Long = System.currentTimeMillis(),
    val status: PingStatus = PingStatus.SUCCESS,
    val resolvedIp: String? = null,
    val errorMessage: String? = null
)

enum class PingStatus {
    SUCCESS,
    TIMEOUT,
    UNREACHABLE,
    ERROR
}
