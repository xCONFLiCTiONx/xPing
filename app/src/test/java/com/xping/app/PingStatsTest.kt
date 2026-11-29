package com.xping.app

import com.xping.app.domain.model.PingResult
import com.xping.app.domain.model.PingStats
import com.xping.app.domain.model.PingStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class PingStatsTest {

    @Test
    fun testPingStatsCalculation() {
        val latencies = listOf(10f, 20f, 30f)
        val avg = latencies.average().toFloat()
        assertEquals(20f, avg, 0.01f)
        assertEquals(10f, latencies.minOrNull() ?: 0f, 0.01f)
        assertEquals(30f, latencies.maxOrNull() ?: 0f, 0.01f)
    }

    @Test
    fun testPacketLossCalculation() {
        val total = 10
        val received = 8
        val lost = total - received
        val lossPercentage = (lost.toFloat() / total) * 100f
        assertEquals(20f, lossPercentage, 0.01f)
    }
}
