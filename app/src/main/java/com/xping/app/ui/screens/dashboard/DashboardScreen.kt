package com.xping.app.ui.screens.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xping.app.ui.components.HeroStatusCard
import com.xping.app.ui.components.LiveLatencyChart
import com.xping.app.ui.components.MetricCard
import com.xping.app.ui.components.RoutePathCard
import com.xping.app.ui.components.TargetPresetChip
import com.xping.app.ui.components.TerminalLogView
import com.xping.app.ui.theme.AmberWarning
import com.xping.app.ui.theme.CyanAccent
import com.xping.app.ui.theme.DarkBackground
import com.xping.app.ui.theme.DarkBorder
import com.xping.app.ui.theme.DarkSurface
import com.xping.app.ui.theme.EmeraldSuccess
import com.xping.app.ui.theme.RoseError
import com.xping.app.ui.theme.TextMuted
import com.xping.app.ui.theme.TextPrimary
import com.xping.app.ui.theme.TextSecondary
import com.xping.app.ui.theme.VioletPurple

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Target Input Field & Start Button Bar
        TargetInputBar(
            host = uiState.targetHost,
            isPinging = uiState.isPinging,
            onHostChange = { viewModel.setTargetHost(it) },
            onStartStop = { viewModel.togglePing() }
        )

        // Recent Entries Quick-Access Carousel
        if (uiState.recentHosts.isNotEmpty()) {
            RecentHostsSection(
                recentHosts = uiState.recentHosts,
                currentHost = uiState.targetHost,
                onSelectHost = { viewModel.selectAndPing(it) },
                onRemoveHost = { viewModel.removeRecentHost(it) },
                onClearAll = { viewModel.clearRecentHosts() }
            )
        }

        // Presets Chips Carousel
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 2.dp)
        ) {
            items(uiState.targets) { target ->
                TargetPresetChip(
                    target = target,
                    isSelected = target.host.equals(uiState.targetHost, ignoreCase = true),
                    onClick = {
                        viewModel.setTargetHost(target.host)
                    }
                )
            }
        }

        // Hero Status Card
        HeroStatusCard(
            targetHost = uiState.targetHost,
            resolvedIp = uiState.resolvedIp,
            isPinging = uiState.isPinging,
            currentRttMs = uiState.currentRttMs,
            isFavorite = uiState.isFavorite,
            onToggleFavorite = { viewModel.toggleFavorite() }
        )

        // Route Path / Traceroute Card
        RoutePathCard(
            currentTargetHost = uiState.targetHost,
            traceTargetHost = uiState.traceTargetHost,
            traceResolvedIp = uiState.traceResolvedIp,
            traceCanonicalName = uiState.traceCanonicalName,
            hops = uiState.traceHops,
            isTracing = uiState.isTracing,
            traceError = uiState.traceError,
            onToggleTrace = { viewModel.toggleTrace() },
            onClearTrace = { viewModel.clearTrace() }
        )

        // Metrics Grid (Min, Avg, Max, Loss & Jitter)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MetricCard(
                title = "MIN LATENCY",
                value = if (uiState.stats.minMs > 0) String.format("%.1f", uiState.stats.minMs) else "--",
                unit = "ms",
                icon = Icons.Filled.ArrowDownward,
                accentColor = EmeraldSuccess,
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                title = "AVG LATENCY",
                value = if (uiState.stats.avgMs > 0) String.format("%.1f", uiState.stats.avgMs) else "--",
                unit = "ms",
                icon = Icons.Filled.Timer,
                accentColor = CyanAccent,
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                title = "MAX LATENCY",
                value = if (uiState.stats.maxMs > 0) String.format("%.1f", uiState.stats.maxMs) else "--",
                unit = "ms",
                icon = Icons.Filled.ArrowUpward,
                accentColor = RoseError,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MetricCard(
                title = "PACKET LOSS",
                value = String.format("%.1f", uiState.stats.lossPercentage),
                unit = "%",
                icon = Icons.Filled.Speed,
                accentColor = if (uiState.stats.lossPercentage > 0f) RoseError else EmeraldSuccess,
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                title = "JITTER",
                value = String.format("%.1f", uiState.stats.jitterMs),
                unit = "ms",
                icon = Icons.Filled.GraphicEq,
                accentColor = VioletPurple,
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                title = "PACKETS",
                value = "${uiState.stats.received}/${uiState.stats.sent}",
                unit = "rx/tx",
                icon = Icons.Filled.Search,
                accentColor = AmberWarning,
                modifier = Modifier.weight(1f)
            )
        }

        // Real-Time Latency Graph
        LiveLatencyChart(
            latencyHistory = uiState.latencyHistory
        )

        // Terminal Log Console Feed
        TerminalLogView(
            results = uiState.resultsHistory,
            onClearLogs = { viewModel.clearLogs() }
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun RecentHostsSection(
    recentHosts: List<String>,
    currentHost: String,
    onSelectHost: (String) -> Unit,
    onRemoveHost: (String) -> Unit,
    onClearAll: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.History,
                    contentDescription = null,
                    tint = CyanAccent,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "RECENT",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = "Clear",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { onClearAll() }
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 2.dp)
        ) {
            items(recentHosts, key = { it.lowercase() }) { host ->
                val isSelected = host.equals(currentHost, ignoreCase = true)
                val borderColor = if (isSelected) CyanAccent else DarkBorder
                val bgColor = if (isSelected) CyanAccent.copy(alpha = 0.14f) else DarkSurface

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(bgColor)
                        .border(1.dp, borderColor, RoundedCornerShape(12.dp))
                        .clickable { onSelectHost(host) }
                        .padding(start = 10.dp, end = 6.dp, top = 7.dp, bottom = 7.dp)
                ) {
                    Text(
                        text = host,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isSelected) CyanAccent else TextPrimary,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Remove $host",
                        tint = TextMuted,
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .clickable { onRemoveHost(host) }
                            .padding(1.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TargetInputBar(
    host: String,
    isPinging: Boolean,
    onHostChange: (String) -> Unit,
    onStartStop: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = host,
            onValueChange = onHostChange,
            modifier = Modifier.weight(1f),
            placeholder = {
                Text("IP Address or Domain (e.g. 1.1.1.1, google.com)", color = TextMuted, fontSize = 13.sp)
            },
            singleLine = true,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = null,
                    tint = CyanAccent
                )
            },
            trailingIcon = {
                if (host.isNotEmpty()) {
                    IconButton(onClick = { onHostChange("") }) {
                        Icon(
                            imageVector = Icons.Filled.Clear,
                            contentDescription = "Clear",
                            tint = TextMuted
                        )
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = DarkSurface,
                unfocusedContainerColor = DarkSurface,
                focusedBorderColor = CyanAccent,
                unfocusedBorderColor = DarkBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            ),
            shape = RoundedCornerShape(16.dp),
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Medium
            )
        )

        Spacer(modifier = Modifier.width(10.dp))

        // Start / Stop Button
        val buttonColor = if (isPinging) RoseError else EmeraldSuccess

        Button(
            onClick = onStartStop,
            colors = ButtonDefaults.buttonColors(
                containerColor = buttonColor,
                contentColor = DarkBackground
            ),
            shape = RoundedCornerShape(16.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Icon(
                imageVector = if (isPinging) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                contentDescription = if (isPinging) "Stop" else "Ping",
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (isPinging) "STOP" else "PING",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Black
            )
        }
    }
}
