package com.xping.app.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.xping.app.domain.model.PingTarget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.UUID

private val Context.xpingDataStore: DataStore<Preferences> by preferencesDataStore(name = "xping_prefs")

class PingRepository(context: Context? = null) {

    private val dataStore = context?.applicationContext?.xpingDataStore
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val recentHostsKey = stringPreferencesKey("recent_hosts")
    private val maxRecentHosts = 20

    private val defaultPresets = listOf(
        PingTarget(id = "preset_cloudflare", host = "1.1.1.1", name = "Cloudflare DNS", isFavorite = true, iconName = "dns"),
        PingTarget(id = "preset_google", host = "8.8.8.8", name = "Google Primary DNS", isFavorite = true, iconName = "google"),
        PingTarget(id = "preset_quad9", host = "9.9.9.9", name = "Quad9 Security DNS", isFavorite = true, iconName = "shield"),
        PingTarget(id = "preset_opendns", host = "208.67.222.222", name = "OpenDNS Home", isFavorite = false, iconName = "dns"),
        PingTarget(id = "preset_gateway", host = "192.168.1.1", name = "Local Gateway Router", isFavorite = false, iconName = "router"),
        PingTarget(id = "preset_github", host = "github.com", name = "GitHub Inc.", isFavorite = false, iconName = "code")
    )

    private val _targets = MutableStateFlow<List<PingTarget>>(defaultPresets)
    val targets: StateFlow<List<PingTarget>> = _targets.asStateFlow()

    private val _recentHosts = MutableStateFlow<List<String>>(emptyList())
    val recentHosts: StateFlow<List<String>> = _recentHosts.asStateFlow()

    init {
        if (dataStore != null) {
            scope.launch {
                val prefs = dataStore.data.first()
                val raw = prefs[recentHostsKey].orEmpty()
                if (raw.isNotBlank()) {
                    _recentHosts.value = raw.lines()
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                        .distinctBy { it.lowercase() }
                        .take(maxRecentHosts)
                }
            }
        }
    }

    fun addRecentHost(host: String) {
        val clean = host.trim()
        if (clean.isEmpty()) return

        val updated = (listOf(clean) + _recentHosts.value.filterNot { it.equals(clean, ignoreCase = true) })
            .take(maxRecentHosts)
        _recentHosts.value = updated
        persistRecentHosts(updated)
    }

    fun removeRecentHost(host: String) {
        val updated = _recentHosts.value.filterNot { it.equals(host, ignoreCase = true) }
        _recentHosts.value = updated
        persistRecentHosts(updated)
    }

    fun clearRecentHosts() {
        _recentHosts.value = emptyList()
        persistRecentHosts(emptyList())
    }

    private fun persistRecentHosts(hosts: List<String>) {
        val store = dataStore ?: return
        scope.launch {
            store.edit { prefs ->
                prefs[recentHostsKey] = hosts.joinToString("\n")
            }
        }
    }

    fun toggleFavorite(targetId: String) {
        _targets.value = _targets.value.map { target ->
            if (target.id == targetId) {
                target.copy(isFavorite = !target.isFavorite)
            } else {
                target
            }
        }
    }

    fun addTarget(host: String, name: String): PingTarget {
        val newTarget = PingTarget(
            id = UUID.randomUUID().toString(),
            host = host.trim(),
            name = if (name.isBlank()) host.trim() else name.trim(),
            isFavorite = true
        )
        _targets.value = listOf(newTarget) + _targets.value
        return newTarget
    }

    fun deleteTarget(targetId: String) {
        _targets.value = _targets.value.filter { it.id != targetId }
    }
}
