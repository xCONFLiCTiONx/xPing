package com.xping.app.data.service

import com.xping.app.domain.model.TraceEvent
import com.xping.app.domain.model.TraceHop
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withTimeoutOrNull
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.InetAddress
import java.util.regex.Pattern

class TracerouteEngine {

    private val replyPattern = Pattern.compile(
        "bytes from (?:[^(]+\\()?([0-9a-fA-F:.]+)\\)?:.*time=([\\d.]+)\\s*ms",
        Pattern.CASE_INSENSITIVE
    )

    private val ttlExceededPattern = Pattern.compile(
        "From (?:[^(]+\\()?([0-9a-fA-F:.]+)\\)?[:\\s].*(?:Time to live exceeded|Exceed)",
        Pattern.CASE_INSENSITIVE
    )

    fun traceRoute(
        targetHost: String,
        maxHops: Int = 30,
        timeoutSec: Int = 2
    ): Flow<TraceEvent> = flow {
        val cleanHost = targetHost.trim()
        if (cleanHost.isEmpty()) {
            emit(TraceEvent.Error("Enter a domain or IP address to trace."))
            return@flow
        }

        val resolvedAddress = try {
            InetAddress.getByName(cleanHost)
        } catch (e: Exception) {
            emit(TraceEvent.Error("Could not resolve \"$cleanHost\": ${e.localizedMessage ?: "Unknown host"}"))
            return@flow
        }

        val targetIp = resolvedAddress.hostAddress ?: cleanHost
        val canonicalName = try {
            withTimeoutOrNull(800L) {
                resolvedAddress.canonicalHostName?.takeIf { it != targetIp }
            }
        } catch (_: Exception) {
            null
        }

        emit(
            TraceEvent.Resolved(
                targetHost = cleanHost,
                targetIp = targetIp,
                canonicalName = canonicalName
            )
        )

        var consecutiveTimeouts = 0

        for (ttl in 1..maxHops) {
            currentCoroutineContext().ensureActive()

            val hop = probeHop(targetIp = targetIp, ttl = ttl, timeoutSec = timeoutSec)
            emit(TraceEvent.Hop(hop))

            if (hop.isDestination) {
                break
            }

            if (hop.isTimeout) {
                consecutiveTimeouts++
                if (consecutiveTimeouts >= 6) {
                    break
                }
            } else {
                consecutiveTimeouts = 0
            }
        }
    }.flowOn(Dispatchers.IO)

    private suspend fun probeHop(targetIp: String, ttl: Int, timeoutSec: Int): TraceHop {
        var process: Process? = null
        return try {
            val startNs = System.nanoTime()
            process = Runtime.getRuntime().exec(
                arrayOf(
                    "/system/bin/ping",
                    "-n",
                    "-c", "1",
                    "-t", ttl.toString(),
                    "-W", timeoutSec.toString(),
                    targetIp
                )
            )

            val outputLines = mutableListOf<String>()
            BufferedReader(InputStreamReader(process.inputStream)).use { reader ->
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    line?.let { outputLines.add(it) }
                }
            }
            process.waitFor()
            val elapsedMs = (System.nanoTime() - startNs) / 1_000_000f

            var hopIp: String? = null
            var rttMs: Float? = null
            var reached = false

            for (line in outputLines) {
                val replyMatcher = replyPattern.matcher(line)
                if (replyMatcher.find()) {
                    hopIp = replyMatcher.group(1)
                    rttMs = replyMatcher.group(2)?.toFloatOrNull() ?: elapsedMs
                    reached = true
                    break
                }

                val ttlMatcher = ttlExceededPattern.matcher(line)
                if (ttlMatcher.find()) {
                    hopIp = ttlMatcher.group(1)
                    rttMs = elapsedMs
                    reached = hopIp == targetIp
                    break
                }
            }

            if (hopIp == null) {
                TraceHop(
                    hopNumber = ttl,
                    ip = null,
                    hostname = null,
                    rttMs = null,
                    isDestination = false,
                    isTimeout = true
                )
            } else {
                val hostname = resolveReverseDns(hopIp)
                TraceHop(
                    hopNumber = ttl,
                    ip = hopIp,
                    hostname = hostname,
                    rttMs = rttMs,
                    isDestination = reached || hopIp == targetIp,
                    isTimeout = false
                )
            }
        } catch (e: Exception) {
            TraceHop(
                hopNumber = ttl,
                ip = null,
                hostname = null,
                rttMs = null,
                isDestination = false,
                isTimeout = true
            )
        } finally {
            process?.destroy()
        }
    }

    private suspend fun resolveReverseDns(ip: String): String? {
        return try {
            withTimeoutOrNull(800L) {
                val host = InetAddress.getByName(ip).canonicalHostName
                if (host.isNullOrBlank() || host == ip) null else host
            }
        } catch (_: Exception) {
            null
        }
    }
}
