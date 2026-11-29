package com.xping.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xping.app.data.repository.PingRepository
import com.xping.app.ui.screens.dashboard.DashboardScreen
import com.xping.app.ui.screens.dashboard.DashboardViewModel
import com.xping.app.ui.screens.favorites.FavoritesScreen
import com.xping.app.ui.screens.settings.SettingsScreen
import com.xping.app.ui.screens.tools.DnsToolsScreen
import com.xping.app.ui.theme.CyanAccent
import com.xping.app.ui.theme.DarkBackground
import com.xping.app.ui.theme.DarkBorder
import com.xping.app.ui.theme.DarkSurface
import com.xping.app.ui.theme.DarkSurfaceHeader
import com.xping.app.ui.theme.EmeraldSuccess
import com.xping.app.ui.theme.TextMuted
import com.xping.app.ui.theme.TextPrimary
import com.xping.app.ui.theme.TextSecondary

sealed class NavItem(val route: String, val title: String, val icon: ImageVector) {
    object Dashboard : NavItem("dashboard", "Dashboard", Icons.Filled.Speed)
    object Favorites : NavItem("favorites", "Favorites", Icons.Filled.Favorite)
    object DnsTools : NavItem("dns_tools", "DNS Tools", Icons.Filled.Dns)
    object Settings : NavItem("settings", "Settings", Icons.Filled.Settings)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    val context = LocalContext.current.applicationContext
    val pingRepository = remember(context) { PingRepository(context) }
    val dashboardViewModel = remember(pingRepository) {
        DashboardViewModel(pingRepository = pingRepository)
    }
    var selectedTab by remember { mutableIntStateOf(0) }
    val items = listOf(
        NavItem.Dashboard,
        NavItem.Favorites,
        NavItem.DnsTools,
        NavItem.Settings
    )

    val uiState by dashboardViewModel.uiState.collectAsState()

    LaunchedEffect(selectedTab) {
        if (selectedTab != 0) {
            dashboardViewModel.stopPing()
            dashboardViewModel.stopTrace()
        }
    }

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "xPing",
                            style = MaterialTheme.typography.titleLarge,
                            color = CyanAccent,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black,
                            fontSize = 22.sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "PRO",
                            style = MaterialTheme.typography.labelSmall,
                            color = DarkBackground,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .background(CyanAccent, RoundedCornerShape(4.dp))
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                },
                actions = {
                    // Header Network Status Pill
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(DarkSurface, RoundedCornerShape(20.dp))
                            .border(1.dp, DarkBorder, RoundedCornerShape(20.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.NetworkCheck,
                            contentDescription = null,
                            tint = EmeraldSuccess,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "ONLINE",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldSuccess,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DarkSurfaceHeader
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = DarkSurfaceHeader,
                contentColor = TextPrimary,
                tonalElevation = 8.dp
            ) {
                items.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(item.icon, contentDescription = item.title) },
                        label = { Text(item.title, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = CyanAccent,
                            selectedTextColor = CyanAccent,
                            unselectedIconColor = TextMuted,
                            unselectedTextColor = TextMuted,
                            indicatorColor = CyanAccent.copy(alpha = 0.15f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> DashboardScreen(viewModel = dashboardViewModel)
                1 -> FavoritesScreen(
                    repository = pingRepository,
                    onSelectTarget = { host ->
                        dashboardViewModel.setTargetHost(host)
                        selectedTab = 0
                    }
                )
                2 -> {
                    val ipv4Regex = remember { Regex("^\\d{1,3}(\\.\\d{1,3}){3}$") }
                    val recentDomains = remember(uiState.recentHosts) {
                        uiState.recentHosts.filter { host ->
                            !ipv4Regex.matches(host) && !host.contains(":") && host.any { it.isLetter() }
                        }
                    }
                    DnsToolsScreen(
                        recentDomains = recentDomains,
                        onTraceDomain = { domain ->
                            selectedTab = 0
                            dashboardViewModel.startTrace(domain)
                        }
                    )
                }
                3 -> SettingsScreen(
                    currentConfig = uiState.config,
                    onSaveConfig = { newConfig ->
                        dashboardViewModel.updateConfig(newConfig)
                    }
                )
            }
        }
    }
}
