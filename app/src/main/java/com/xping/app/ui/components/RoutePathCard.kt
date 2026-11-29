package com.xping.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AltRoute
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xping.app.domain.model.TraceHop
import com.xping.app.ui.theme.AmberWarning
import com.xping.app.ui.theme.CyanAccent
import com.xping.app.ui.theme.DarkBackground
import com.xping.app.ui.theme.DarkBorder
import com.xping.app.ui.theme.DarkSurface
import com.xping.app.ui.theme.DarkSurfaceVariant
import com.xping.app.ui.theme.EmeraldSuccess
import com.xping.app.ui.theme.RoseError
import com.xping.app.ui.theme.TextMuted
import com.xping.app.ui.theme.TextPrimary
import com.xping.app.ui.theme.TextSecondary
import com.xping.app.ui.theme.VioletPurple

@Composable
fun RoutePathCard(
    currentTargetHost: String,
    traceTargetHost: String?,
    traceResolvedIp: String?,
    traceCanonicalName: String?,
    hops: List<TraceHop>,
    isTracing: Boolean,
    traceError: String?,
    onToggleTrace: () -> Unit,
    onClearTrace: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(DarkSurface, RoundedCornerShape(18.dp))
            .border(1.dp, DarkBorder, RoundedCornerShape(18.dp))
            .padding(16.dp)
    ) {
        // Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.AltRoute,
                    contentDescription = null,
                    tint = VioletPurple,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "ROUTE PATH",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                if (hops.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${hops.size} ${if (hops.size == 1) "HOP" else "HOPS"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanAccent,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .background(CyanAccent.copy(alpha = 0.14f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if ((hops.isNotEmpty() || traceError != null) && !isTracing) {
                    IconButton(
                        onClick = onClearTrace,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Clear route",
                            tint = TextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                }

                val pillColor = if (isTracing) RoseError else CyanAccent
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(pillColor.copy(alpha = 0.15f))
                        .border(1.dp, pillColor.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                        .clickable { onToggleTrace() }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    if (isTracing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(12.dp),
                            color = RoseError,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Filled.Stop,
                            contentDescription = "Stop trace",
                            tint = RoseError,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "STOP",
                            style = MaterialTheme.typography.labelSmall,
                            color = RoseError,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = "Trace route",
                            tint = CyanAccent,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "TRACE",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyanAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Target Resolution Banner
        if (!traceTargetHost.isNullOrBlank() && !traceResolvedIp.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkSurfaceVariant, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (traceTargetHost != traceResolvedIp) {
                            "$traceTargetHost  ->  $traceResolvedIp"
                        } else {
                            traceResolvedIp
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = CyanAccent,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!traceCanonicalName.isNullOrBlank() &&
                        !traceCanonicalName.equals(traceTargetHost, ignoreCase = true)
                    ) {
                        Text(
                            text = "Server: $traceCanonicalName",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        if (!traceError.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = traceError,
                style = MaterialTheme.typography.bodySmall,
                color = RoseError
            )
        }

        if (hops.isEmpty() && !isTracing && traceError == null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Tap TRACE to see the network hops and servers for ${currentTargetHost.ifBlank { "your target" }}.",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        } else if (hops.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                hops.forEachIndexed { index, hop ->
                    TraceHopRow(
                        hop = hop,
                        isLast = index == hops.lastIndex && !isTracing
                    )
                }
                if (isTracing) {
                    Row(
                        modifier = Modifier.padding(top = 6.dp, start = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            color = CyanAccent,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Probing hop ${hops.size + 1}...",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        } else if (isTracing) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    color = CyanAccent,
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Resolving & probing hop 1...",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

@Composable
private fun TraceHopRow(
    hop: TraceHop,
    isLast: Boolean
) {
    val nodeColor = when {
        hop.isDestination -> EmeraldSuccess
        hop.isTimeout -> TextMuted
        else -> CyanAccent
    }

    val isPrivateIp = hop.ip != null && (
        hop.ip.startsWith("192.168.") ||
            hop.ip.startsWith("10.") ||
            hop.ip.startsWith("172.16.") ||
            hop.ip.startsWith("172.17.") ||
            hop.ip.startsWith("172.18.") ||
            hop.ip.startsWith("172.19.") ||
            hop.ip.startsWith("172.2") ||
            hop.ip.startsWith("172.30.") ||
            hop.ip.startsWith("172.31.")
        )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.Top
    ) {
        // Timeline column: hop circle + vertical connector
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(28.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .background(nodeColor.copy(alpha = 0.16f), CircleShape)
                    .border(1.dp, nodeColor.copy(alpha = 0.7f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = hop.hopNumber.toString(),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = nodeColor
                )
            }
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(1.5.dp)
                        .height(22.dp)
                        .background(DarkBorder)
                )
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        // Server / IP details
        Column(modifier = Modifier.weight(1f)) {
            val primaryLabel = when {
                hop.isTimeout -> "* * * (No response)"
                !hop.hostname.isNullOrBlank() -> hop.hostname
                !hop.ip.isNullOrBlank() -> hop.ip
                else -> "Unknown"
            }

            Text(
                text = primaryLabel,
                style = MaterialTheme.typography.bodySmall,
                color = if (hop.isTimeout) TextMuted else TextPrimary,
                fontFamily = FontFamily.Monospace,
                fontWeight = if (hop.isDestination) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (!hop.ip.isNullOrBlank() && !hop.hostname.isNullOrBlank()) {
                    Text(
                        text = hop.ip,
                        fontSize = 11.sp,
                        color = TextSecondary,
                        fontFamily = FontFamily.Monospace
                    )
                }

                if (hop.isDestination) {
                    Text(
                        text = "DESTINATION",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkBackground,
                        modifier = Modifier
                            .background(EmeraldSuccess, RoundedCornerShape(4.dp))
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                } else if (isPrivateIp) {
                    Text(
                        text = "LOCAL",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = AmberWarning,
                        modifier = Modifier
                            .background(AmberWarning.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Latency
        val rttText = if (hop.rttMs != null && !hop.isTimeout) {
            String.format("%.1f ms", hop.rttMs)
        } else {
            "--"
        }
        val rttColor = when {
            hop.isTimeout || hop.rttMs == null -> TextMuted
            hop.rttMs < 50f -> EmeraldSuccess
            hop.rttMs < 150f -> CyanAccent
            else -> AmberWarning
        }

        Text(
            text = rttText,
            style = MaterialTheme.typography.labelSmall,
            color = rttColor,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}
