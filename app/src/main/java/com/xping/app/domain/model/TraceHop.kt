package com.xping.app.domain.model

data class TraceHop(
    val hopNumber: Int,
    val ip: String?,
    val hostname: String?,
    val rttMs: Float?,
    val isDestination: Boolean = false,
    val isTimeout: Boolean = false
)

sealed class TraceEvent {
    data class Resolved(
        val targetHost: String,
        val targetIp: String,
        val canonicalName: String?
    ) : TraceEvent()

    data class Hop(val hop: TraceHop) : TraceEvent()

    data class Error(val message: String) : TraceEvent()
}
