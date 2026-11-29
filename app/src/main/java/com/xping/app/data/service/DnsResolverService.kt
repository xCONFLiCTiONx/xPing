package com.xping.app.data.service

import com.xping.app.domain.model.DnsInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.Inet4Address
import java.net.Inet6Address
import java.net.InetAddress

class DnsResolverService {

    suspend fun resolveDomain(domain: String): DnsInfo = withContext(Dispatchers.IO) {
        val startTime = System.currentTimeMillis()
        try {
            val addresses = InetAddress.getAllByName(domain)
            val elapsed = System.currentTimeMillis() - startTime

            val v4List = mutableListOf<String>()
            val v6List = mutableListOf<String>()
            var canonicalName = domain

            addresses.forEach { addr ->
                if (canonicalName == domain) {
                    canonicalName = addr.canonicalHostName
                }
                when (addr) {
                    is Inet4Address -> v4List.add(addr.hostAddress ?: "")
                    is Inet6Address -> v6List.add(addr.hostAddress ?: "")
                }
            }

            DnsInfo(
                queryHost = domain,
                canonicalName = canonicalName,
                ipv4Addresses = v4List.filter { it.isNotEmpty() },
                ipv6Addresses = v6List.filter { it.isNotEmpty() },
                lookupTimeMs = elapsed
            )
        } catch (e: Exception) {
            val elapsed = System.currentTimeMillis() - startTime
            DnsInfo(
                queryHost = domain,
                lookupTimeMs = elapsed,
                error = e.localizedMessage ?: "Unknown DNS Resolution Error"
            )
        }
    }
}
