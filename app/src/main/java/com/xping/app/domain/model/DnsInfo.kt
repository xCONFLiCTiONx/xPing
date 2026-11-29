package com.xping.app.domain.model

data class DnsInfo(
    val queryHost: String,
    val canonicalName: String = "",
    val ipv4Addresses: List<String> = emptyList(),
    val ipv6Addresses: List<String> = emptyList(),
    val lookupTimeMs: Long = 0,
    val error: String? = null
)
