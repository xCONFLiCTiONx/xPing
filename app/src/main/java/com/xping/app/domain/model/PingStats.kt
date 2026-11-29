package com.xping.app.domain.model

data class PingStats(
    val sent: Int = 0,
    val received: Int = 0,
    val lost: Int = 0,
    val lossPercentage: Float = 0f,
    val minMs: Float = 0f,
    val maxMs: Float = 0f,
    val avgMs: Float = 0f,
    val jitterMs: Float = 0f,
    val currentRttMs: Float = 0f
)
