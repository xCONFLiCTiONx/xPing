package com.xping.app.domain.model

data class PingConfig(
    val targetHost: String = "1.1.1.1",
    val count: Int = 0, // 0 = continuous ping
    val packetSize: Int = 32, // bytes
    val intervalMs: Long = 1000L,
    val timeoutMs: Long = 2000L,
    val ttl: Int = 64
)
