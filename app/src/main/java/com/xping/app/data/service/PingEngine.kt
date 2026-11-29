package com.xping.app.data.service

import com.xping.app.domain.model.PingConfig
import com.xping.app.domain.model.PingResult
import com.xping.app.domain.model.PingStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.InetAddress
import java.util.regex.Pattern

class PingEngine {

    fun executePing(config: PingConfig): Flow<PingResult> = flow {
        var sequence = 1
        val maxCount = config.count

        // Pre-resolve IP if target is a hostname
        val resolvedIp = try {
            InetAddress.getByName(config.targetHost).hostAddress
        } catch (e: Exception) {
            null
        }

        while (maxCount == 0 || sequence <= maxCount) {
            currentCoroutineContext().ensureActive()
            val startTime = System.currentTimeMillis()
            val result = executeSinglePing(config, sequence, resolvedIp)
            currentCoroutineContext().ensureActive()
            emit(result)

            sequence++
            if (maxCount == 0 || sequence <= maxCount) {
                val elapsed = System.currentTimeMillis() - startTime
                val sleepTime = (config.intervalMs - elapsed).coerceAtLeast(100L)
                delay(sleepTime)
            }
        }
    }.flowOn(Dispatchers.IO)

    private fun executeSinglePing(config: PingConfig, sequence: Int, preResolvedIp: String?): PingResult {
        val host = config.targetHost
        val timeoutSec = (config.timeoutMs / 1000L).coerceAtLeast(1L)
        val packetSize = config.packetSize
        var process: Process? = null

        return try {
            // Command string for Android Linux shell ping
            // Format: ping -c 1 -w <timeoutSec> -s <packetSize> -t <ttl> <host>
            process = Runtime.getRuntime().exec(
                arrayOf(
                    "/system/bin/ping",
                    "-c", "1",
                    "-w", timeoutSec.toString(),
                    "-s", packetSize.toString(),
                    "-t", config.ttl.toString(),
                    host
                )
            )

            val reader = BufferedReader(InputStreamReader(process.inputStream))
            var line: String?
            var pingResult: PingResult? = null

            // Example ICMP success output:
            // "64 bytes from 1.1.1.1: icmp_seq=1 ttl=57 time=14.2 ms"
            val successPattern = Pattern.compile("(\\d+) bytes from ([^:]+): icmp_seq=(\\d+) ttl=(\\d+) time=([\\d\\.]+) ms")

            while (reader.readLine().also { line = it } != null) {
                val currentLine = line ?: continue
                val matcher = successPattern.matcher(currentLine)
                if (matcher.find()) {
                    val bytes = matcher.group(1)?.toIntOrNull() ?: config.packetSize
                    val ip = matcher.group(2) ?: preResolvedIp ?: host
                    val seq = matcher.group(3)?.toIntOrNull() ?: sequence
                    val ttl = matcher.group(4)?.toIntOrNull() ?: config.ttl
                    val timeMs = matcher.group(5)?.toFloatOrNull() ?: 0f

                    pingResult = PingResult(
                        sequence = seq,
                        bytes = bytes,
                        timeMs = timeMs,
                        ttl = ttl,
                        status = PingStatus.SUCCESS,
                        resolvedIp = ip
                    )
                    break
                }
            }

            process.waitFor()

            if (pingResult != null) {
                pingResult
            } else {
                // Check if socket connect ping fallback is needed
                executeFallbackSocketPing(host, config, sequence, preResolvedIp)
            }
        } catch (e: Exception) {
            executeFallbackSocketPing(host, config, sequence, preResolvedIp)
        } finally {
            process?.destroy()
        }
    }

    private fun executeFallbackSocketPing(
        host: String,
        config: PingConfig,
        sequence: Int,
        resolvedIp: String?
    ): PingResult {
        return try {
            val startTime = System.nanoTime()
            val address = InetAddress.getByName(host)
            val reachable = address.isReachable(config.timeoutMs.toInt())
            val endTime = System.nanoTime()
            val timeMs = (endTime - startTime) / 1_000_000f

            if (reachable) {
                PingResult(
                    sequence = sequence,
                    bytes = config.packetSize,
                    timeMs = timeMs,
                    ttl = config.ttl,
                    status = PingStatus.SUCCESS,
                    resolvedIp = address.hostAddress ?: resolvedIp
                )
            } else {
                PingResult(
                    sequence = sequence,
                    bytes = 0,
                    timeMs = 0f,
                    ttl = 0,
                    status = PingStatus.TIMEOUT,
                    resolvedIp = address.hostAddress ?: resolvedIp,
                    errorMessage = "Request timed out"
                )
            }
        } catch (e: Exception) {
            PingResult(
                sequence = sequence,
                bytes = 0,
                timeMs = 0f,
                ttl = 0,
                status = PingStatus.ERROR,
                resolvedIp = resolvedIp,
                errorMessage = e.localizedMessage ?: "Network unreachable"
            )
        }
    }
}
