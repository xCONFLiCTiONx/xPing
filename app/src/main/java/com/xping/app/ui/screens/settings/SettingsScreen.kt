package com.xping.app.ui.screens.settings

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xping.app.domain.model.PingConfig
import com.xping.app.ui.theme.CyanAccent
import com.xping.app.ui.theme.DarkBackground
import com.xping.app.ui.theme.DarkBorder
import com.xping.app.ui.theme.DarkSurface
import com.xping.app.ui.theme.EmeraldSuccess
import com.xping.app.ui.theme.TextMuted
import com.xping.app.ui.theme.TextPrimary
import com.xping.app.ui.theme.TextSecondary

@Composable
fun SettingsScreen(
    currentConfig: PingConfig,
    onSaveConfig: (PingConfig) -> Unit,
    modifier: Modifier = Modifier
) {
    var packetSize by remember { mutableStateOf(currentConfig.packetSize.toString()) }
    var intervalMs by remember { mutableStateOf(currentConfig.intervalMs.toString()) }
    var timeoutMs by remember { mutableStateOf(currentConfig.timeoutMs.toString()) }
    var ttl by remember { mutableStateOf(currentConfig.ttl.toString()) }
    var packetCount by remember { mutableStateOf(currentConfig.count.toString()) }

    var saveConfirmation by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "PING ENGINE CONFIGURATION",
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Fine-tune ICMP socket parameters, payload size, and timers",
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted
        )

        // ICMP Parameter Settings Group
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(DarkSurface, RoundedCornerShape(16.dp))
                .border(1.dp, DarkBorder, RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Filled.Speed, contentDescription = null, tint = CyanAccent)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "ICMP Parameters",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedTextField(
                    value = packetSize,
                    onValueChange = { packetSize = it },
                    label = { Text("Packet Size (bytes)") },
                    supportingText = { Text("Standard ICMP payload is 32 or 64 bytes", color = TextMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyanAccent, unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary
                    )
                )

                OutlinedTextField(
                    value = intervalMs,
                    onValueChange = { intervalMs = it },
                    label = { Text("Interval (milliseconds)") },
                    supportingText = { Text("Time between consecutive ping requests (Default: 1000ms)", color = TextMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyanAccent, unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary
                    )
                )

                OutlinedTextField(
                    value = timeoutMs,
                    onValueChange = { timeoutMs = it },
                    label = { Text("Timeout (milliseconds)") },
                    supportingText = { Text("Maximum wait duration for echo reply", color = TextMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyanAccent, unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary
                    )
                )

                OutlinedTextField(
                    value = ttl,
                    onValueChange = { ttl = it },
                    label = { Text("Time to Live (TTL)") },
                    supportingText = { Text("IP packet hop count limit (Default: 64)", color = TextMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyanAccent, unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary
                    )
                )

                OutlinedTextField(
                    value = packetCount,
                    onValueChange = { packetCount = it },
                    label = { Text("Packet Count (0 = Continuous)") },
                    supportingText = { Text("Set 0 for continuous pinging until manually stopped", color = TextMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyanAccent, unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary
                    )
                )
            }
        }

        Button(
            onClick = {
                val newConfig = currentConfig.copy(
                    packetSize = packetSize.toIntOrNull() ?: 32,
                    intervalMs = intervalMs.toLongOrNull() ?: 1000L,
                    timeoutMs = timeoutMs.toLongOrNull() ?: 2000L,
                    ttl = ttl.toIntOrNull() ?: 64,
                    count = packetCount.toIntOrNull() ?: 0
                )
                onSaveConfig(newConfig)
                saveConfirmation = true
            },
            colors = ButtonDefaults.buttonColors(containerColor = CyanAccent, contentColor = DarkBackground),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text("SAVE CONFIGURATION", fontWeight = FontWeight.Bold)
        }

        if (saveConfirmation) {
            Text(
                text = "Configuration saved successfully!",
                style = MaterialTheme.typography.bodyMedium,
                color = EmeraldSuccess,
                fontWeight = FontWeight.Bold
            )
        }

        // About / Info Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(DarkSurface, RoundedCornerShape(16.dp))
                .border(1.dp, DarkBorder, RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Filled.Info, contentDescription = null, tint = CyanAccent)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "About xPing",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "xPing v1.0.0 — Professional Native Android ICMP & DNS Diagnostic Suite. Inspired by modern xPrivacyGuard aesthetics.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
