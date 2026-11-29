package com.xping.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ClearAll
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xping.app.domain.model.PingResult
import com.xping.app.domain.model.PingStatus
import com.xping.app.ui.theme.CyanAccent
import com.xping.app.ui.theme.DarkBackground
import com.xping.app.ui.theme.DarkBorder
import com.xping.app.ui.theme.DarkSurface
import com.xping.app.ui.theme.DarkSurfaceHeader
import com.xping.app.ui.theme.EmeraldSuccess
import com.xping.app.ui.theme.RoseError
import com.xping.app.ui.theme.TextMuted
import com.xping.app.ui.theme.TextPrimary
import com.xping.app.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TerminalLogView(
    results: List<PingResult>,
    onClearLogs: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    LaunchedEffect(results.size) {
        if (results.isNotEmpty()) {
            listState.animateScrollToItem(results.size - 1)
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(260.dp)
            .background(DarkBackground, RoundedCornerShape(16.dp))
            .border(1.dp, DarkBorder, RoundedCornerShape(16.dp))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkSurfaceHeader)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Terminal,
                    contentDescription = null,
                    tint = CyanAccent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "ICMP PACKET LOG",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "${results.size} entries",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = onClearLogs,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.ClearAll,
                        contentDescription = "Clear Logs",
                        tint = TextSecondary
                    )
                }
            }

            // Log Console Stream
            if (results.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No ICMP packets recorded yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted,
                        fontFamily = FontFamily.Monospace
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(results) { result ->
                        PingLogRow(result = result)
                    }
                }
            }
        }
    }
}

@Composable
private fun PingLogRow(result: PingResult) {
    val timeFormatter = SimpleDateFormat("HH:mm:ss.SSS", Locale.US)
    val timeStr = timeFormatter.format(Date(result.timestamp))

    val statusColor = when (result.status) {
        PingStatus.SUCCESS -> if (result.timeMs < 50) EmeraldSuccess else CyanAccent
        PingStatus.TIMEOUT -> RoseError
        PingStatus.UNREACHABLE -> RoseError
        PingStatus.ERROR -> RoseError
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "[$timeStr]",
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "#${result.sequence}",
            style = MaterialTheme.typography.labelSmall,
            color = CyanAccent,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp
        )
        Spacer(modifier = Modifier.width(8.dp))

        if (result.status == PingStatus.SUCCESS) {
            Text(
                text = "${result.bytes} bytes from ${result.resolvedIp ?: "target"}: icmp_seq=${result.sequence} ttl=${result.ttl} time=${String.format("%.1f", result.timeMs)}ms",
                style = MaterialTheme.typography.labelSmall,
                color = TextPrimary,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp
            )
        } else {
            Text(
                text = "Request failed: ${result.errorMessage ?: result.status.name}",
                style = MaterialTheme.typography.labelSmall,
                color = RoseError,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp
            )
        }
    }
}
