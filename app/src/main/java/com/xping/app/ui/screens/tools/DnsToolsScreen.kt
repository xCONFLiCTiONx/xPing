package com.xping.app.ui.screens.tools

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AltRoute
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xping.app.data.service.DnsResolverService
import com.xping.app.domain.model.DnsInfo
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
import kotlinx.coroutines.launch

@Composable
fun DnsToolsScreen(
    recentDomains: List<String> = emptyList(),
    resolverService: DnsResolverService = remember { DnsResolverService() },
    onTraceDomain: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var domainQuery by remember { mutableStateOf(recentDomains.firstOrNull() ?: "google.com") }
    var hasUserEdited by remember { mutableStateOf(false) }
    var dnsResult by remember { mutableStateOf<DnsInfo?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(recentDomains) {
        if (!hasUserEdited && recentDomains.isNotEmpty()) {
            domainQuery = recentDomains.first()
        }
    }

    fun runLookup(query: String) {
        val clean = query.trim()
        if (clean.isEmpty()) return
        domainQuery = clean
        hasUserEdited = true
        isLoading = true
        scope.launch {
            dnsResult = resolverService.resolveDomain(clean)
            isLoading = false
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(16.dp)
    ) {
        Text(
            text = "DNS DIAGNOSTICS & LOOKUP",
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Resolve IPv4, IPv6, canonical names and DNS lookup latency",
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Search Field & Action Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = domainQuery,
                onValueChange = {
                    hasUserEdited = true
                    domainQuery = it
                },
                modifier = Modifier.weight(1f),
                label = { Text("Domain Hostname") },
                placeholder = { Text("e.g. google.com or cloudflare.com") },
                singleLine = true,
                leadingIcon = {
                    Icon(imageVector = Icons.Filled.Language, contentDescription = null, tint = CyanAccent)
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyanAccent,
                    unfocusedBorderColor = DarkBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                shape = RoundedCornerShape(16.dp)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Button(
                onClick = { runLookup(domainQuery) },
                enabled = !isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = CyanAccent, contentColor = DarkBackground),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.height(56.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = DarkBackground)
                } else {
                    Icon(imageVector = Icons.Filled.Search, contentDescription = "Lookup")
                }
            }
        }

        if (recentDomains.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.History,
                    contentDescription = null,
                    tint = CyanAccent,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "RECENTLY PINGED DOMAINS",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 2.dp)
            ) {
                items(recentDomains, key = { it.lowercase() }) { domain ->
                    val isSelected = domain.equals(domainQuery.trim(), ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) CyanAccent.copy(alpha = 0.14f) else DarkSurface)
                            .border(1.dp, if (isSelected) CyanAccent else DarkBorder, RoundedCornerShape(12.dp))
                            .clickable { runLookup(domain) }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = domain,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSelected) CyanAccent else TextPrimary,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Results Card
        val result = dnsResult
        if (result != null) {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    // Summary Card
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(DarkSurface, RoundedCornerShape(16.dp))
                            .border(1.dp, DarkBorder, RoundedCornerShape(16.dp))
                            .padding(16.dp)
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Filled.Dns, contentDescription = null, tint = CyanAccent)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = result.queryHost,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.weight(1f))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.Timer,
                                        contentDescription = null,
                                        tint = EmeraldSuccess,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${result.lookupTimeMs} ms",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldSuccess,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            if (result.canonicalName.isNotBlank() && result.canonicalName != result.queryHost) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "CNAME: ${result.canonicalName}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                    fontFamily = FontFamily.Monospace
                                )
                            }

                            if (result.error != null) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Error: ${result.error}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = RoseError
                                )
                            } else if (onTraceDomain != null) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = { onTraceDomain(result.queryHost) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = VioletPurple.copy(alpha = 0.2f),
                                        contentColor = CyanAccent
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AltRoute,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "TRACE ROUTE PATH",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                if (result.ipv4Addresses.isNotEmpty()) {
                    item {
                        Text(
                            text = "IPv4 ADDRESSES (A RECORDS)",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextMuted,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    items(result.ipv4Addresses) { ip ->
                        AddressItemRow(ip = ip, recordType = "A")
                    }
                }

                if (result.ipv6Addresses.isNotEmpty()) {
                    item {
                        Text(
                            text = "IPv6 ADDRESSES (AAAA RECORDS)",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextMuted,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    items(result.ipv6Addresses) { ip ->
                        AddressItemRow(ip = ip, recordType = "AAAA")
                    }
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Enter a domain above to perform instant DNS lookup",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextMuted
                )
            }
        }
    }
}

@Composable
private fun AddressItemRow(ip: String, recordType: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(DarkSurface, RoundedCornerShape(12.dp))
            .border(1.dp, DarkBorder, RoundedCornerShape(12.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .background(
                    if (recordType == "A") CyanAccent.copy(alpha = 0.15f) else VioletPurple.copy(alpha = 0.15f),
                    RoundedCornerShape(8.dp)
                )
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(
                text = recordType,
                style = MaterialTheme.typography.labelSmall,
                color = if (recordType == "A") CyanAccent else VioletPurple,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = ip,
            style = MaterialTheme.typography.bodyLarge,
            color = TextPrimary,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Medium
        )
    }
}
