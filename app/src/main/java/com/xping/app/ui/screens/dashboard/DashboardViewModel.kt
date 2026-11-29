package com.xping.app.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xping.app.data.repository.PingRepository
import com.xping.app.data.service.PingEngine
import com.xping.app.data.service.TracerouteEngine
import com.xping.app.domain.model.PingConfig
import com.xping.app.domain.model.PingResult
import com.xping.app.domain.model.PingStats
import com.xping.app.domain.model.PingStatus
import com.xping.app.domain.model.PingTarget
import com.xping.app.domain.model.TraceEvent
import com.xping.app.domain.model.TraceHop
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.abs

data class DashboardUiState(
    val targetHost: String = "1.1.1.1",
    val isPinging: Boolean = false,
    val resolvedIp: String? = null,
    val currentRttMs: Float = 0f,
    val isFavorite: Boolean = false,
    val stats: PingStats = PingStats(),
    val latencyHistory: List<Float> = emptyList(),
    val resultsHistory: List<PingResult> = emptyList(),
    val config: PingConfig = PingConfig(targetHost = "1.1.1.1"),
    val targets: List<PingTarget> = emptyList(),
    val recentHosts: List<String> = emptyList(),
    val isTracing: Boolean = false,
    val traceTargetHost: String? = null,
    val traceResolvedIp: String? = null,
    val traceCanonicalName: String? = null,
    val traceHops: List<TraceHop> = emptyList(),
    val traceError: String? = null
)

class DashboardViewModel(
    private val pingEngine: PingEngine = PingEngine(),
    private val tracerouteEngine: TracerouteEngine = TracerouteEngine(),
    private val pingRepository: PingRepository = PingRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    private var pingJob: Job? = null
    private var traceJob: Job? = null
    private var activePingSessionId: Long = 0L
    private var activeTraceSessionId: Long = 0L
    private var hasAppliedInitialRecent: Boolean = false
    private var hasUserModifiedHost: Boolean = false

    init {
        viewModelScope.launch {
            pingRepository.targets.collect { targetList ->
                _uiState.update { state ->
                    val fav = targetList.find { it.host.equals(state.targetHost, ignoreCase = true) }?.isFavorite ?: false
                    state.copy(
                        targets = targetList,
                        isFavorite = fav
                    )
                }
            }
        }
        viewModelScope.launch {
            pingRepository.recentHosts.collect { recents ->
                _uiState.update { state ->
                    val shouldApplyDefault = !hasAppliedInitialRecent && !hasUserModifiedHost && recents.isNotEmpty()
                    if (shouldApplyDefault) {
                        hasAppliedInitialRecent = true
                        val lastUsed = recents.first()
                        val fav = state.targets.find { it.host.equals(lastUsed, ignoreCase = true) }?.isFavorite ?: false
                        state.copy(
                            recentHosts = recents,
                            targetHost = lastUsed,
                            config = state.config.copy(targetHost = lastUsed),
                            isFavorite = fav
                        )
                    } else {
                        state.copy(recentHosts = recents)
                    }
                }
            }
        }
    }

    fun setTargetHost(host: String) {
        hasUserModifiedHost = true
        val cleanHost = host.trim()
        _uiState.update { state ->
            val fav = state.targets.find { it.host.equals(cleanHost, ignoreCase = true) }?.isFavorite ?: false
            state.copy(
                targetHost = cleanHost,
                config = state.config.copy(targetHost = cleanHost),
                isFavorite = fav
            )
        }
    }

    fun selectAndPing(host: String) {
        setTargetHost(host)
        startPing()
    }

    fun removeRecentHost(host: String) {
        pingRepository.removeRecentHost(host)
    }

    fun clearRecentHosts() {
        pingRepository.clearRecentHosts()
    }

    fun updateConfig(config: PingConfig) {
        _uiState.value = _uiState.value.copy(config = config)
    }

    fun togglePing() {
        if (_uiState.value.isPinging) {
            stopPing()
        } else {
            startPing()
        }
    }

    fun startPing() {
        stopPing() // Cancel existing session if any

        val cleanHost = _uiState.value.targetHost.trim()
        if (cleanHost.isEmpty()) return

        pingRepository.addRecentHost(cleanHost)

        val sessionId = ++activePingSessionId
        val config = _uiState.value.config.copy(targetHost = cleanHost)
        val resultsList = mutableListOf<PingResult>()
        val latencyList = mutableListOf<Float>()

        _uiState.update {
            it.copy(
                isPinging = true,
                resolvedIp = null,
                resultsHistory = emptyList(),
                latencyHistory = emptyList(),
                stats = PingStats()
            )
        }

        pingJob = viewModelScope.launch {
            pingEngine.executePing(config)
                .onCompletion {
                    if (sessionId == activePingSessionId) {
                        _uiState.update { it.copy(isPinging = false) }
                    }
                }
                .catch {
                    if (sessionId == activePingSessionId) {
                        _uiState.update { it.copy(isPinging = false) }
                    }
                }
                .collect { result ->
                    if (sessionId != activePingSessionId) return@collect

                    resultsList.add(result)
                    if (result.status == PingStatus.SUCCESS) {
                        latencyList.add(result.timeMs)
                    }

                    val updatedStats = calculateStats(resultsList, latencyList)

                    _uiState.update {
                        it.copy(
                            currentRttMs = if (result.status == PingStatus.SUCCESS) result.timeMs else 0f,
                            resolvedIp = result.resolvedIp ?: it.resolvedIp,
                            stats = updatedStats,
                            latencyHistory = latencyList.takeLast(50),
                            resultsHistory = resultsList.toList()
                        )
                    }
                }
        }
    }

    fun stopPing() {
        activePingSessionId++
        pingJob?.cancel()
        pingJob = null
        _uiState.update { it.copy(isPinging = false) }
    }

    fun toggleTrace() {
        if (_uiState.value.isTracing) {
            stopTrace()
        } else {
            startTrace()
        }
    }

    fun startTrace(host: String = _uiState.value.targetHost) {
        stopTrace()

        val cleanHost = host.trim()
        if (cleanHost.isEmpty()) return

        if (cleanHost != _uiState.value.targetHost) {
            setTargetHost(cleanHost)
        }
        pingRepository.addRecentHost(cleanHost)

        val sessionId = ++activeTraceSessionId
        val hopsList = mutableListOf<TraceHop>()

        _uiState.update {
            it.copy(
                isTracing = true,
                traceTargetHost = cleanHost,
                traceResolvedIp = null,
                traceCanonicalName = null,
                traceHops = emptyList(),
                traceError = null
            )
        }

        traceJob = viewModelScope.launch {
            tracerouteEngine.traceRoute(cleanHost)
                .onCompletion {
                    if (sessionId == activeTraceSessionId) {
                        _uiState.update { it.copy(isTracing = false) }
                    }
                }
                .catch { e ->
                    if (sessionId == activeTraceSessionId) {
                        _uiState.update {
                            it.copy(
                                isTracing = false,
                                traceError = e.localizedMessage ?: "Traceroute failed"
                            )
                        }
                    }
                }
                .collect { event ->
                    if (sessionId != activeTraceSessionId) return@collect

                    when (event) {
                        is TraceEvent.Resolved -> {
                            _uiState.update {
                                it.copy(
                                    traceResolvedIp = event.targetIp,
                                    traceCanonicalName = event.canonicalName,
                                    resolvedIp = event.targetIp
                                )
                            }
                        }
                        is TraceEvent.Hop -> {
                            hopsList.add(event.hop)
                            _uiState.update {
                                it.copy(traceHops = hopsList.toList())
                            }
                        }
                        is TraceEvent.Error -> {
                            _uiState.update {
                                it.copy(
                                    traceError = event.message,
                                    isTracing = false
                                )
                            }
                        }
                    }
                }
        }
    }

    fun stopTrace() {
        activeTraceSessionId++
        traceJob?.cancel()
        traceJob = null
        _uiState.update { it.copy(isTracing = false) }
    }

    fun clearTrace() {
        stopTrace()
        _uiState.value = _uiState.value.copy(
            traceTargetHost = null,
            traceResolvedIp = null,
            traceCanonicalName = null,
            traceHops = emptyList(),
            traceError = null
        )
    }

    fun toggleFavorite() {
        val currentHost = _uiState.value.targetHost
        val existing = _uiState.value.targets.find { it.host.equals(currentHost, ignoreCase = true) }
        if (existing != null) {
            pingRepository.toggleFavorite(existing.id)
        } else {
            val added = pingRepository.addTarget(currentHost, currentHost)
            _uiState.value = _uiState.value.copy(isFavorite = true)
        }
    }

    fun clearLogs() {
        _uiState.value = _uiState.value.copy(
            resultsHistory = emptyList(),
            latencyHistory = emptyList(),
            stats = PingStats(),
            currentRttMs = 0f
        )
    }

    private fun calculateStats(
        results: List<PingResult>,
        latencies: List<Float>
    ): PingStats {
        val total = results.size
        val received = results.count { it.status == PingStatus.SUCCESS }
        val lost = total - received
        val lossPercentage = if (total > 0) (lost.toFloat() / total) * 100f else 0f

        if (latencies.isEmpty()) {
            return PingStats(
                sent = total,
                received = received,
                lost = lost,
                lossPercentage = lossPercentage
            )
        }

        val min = latencies.minOrNull() ?: 0f
        val max = latencies.maxOrNull() ?: 0f
        val avg = latencies.average().toFloat()

        // Calculate Jitter (Mean Absolute Difference between consecutive RTTs)
        var jitterSum = 0f
        if (latencies.size > 1) {
            for (i in 1 until latencies.size) {
                jitterSum += abs(latencies[i] - latencies[i - 1])
            }
        }
        val jitter = if (latencies.size > 1) jitterSum / (latencies.size - 1) else 0f

        return PingStats(
            sent = total,
            received = received,
            lost = lost,
            lossPercentage = lossPercentage,
            minMs = min,
            maxMs = max,
            avgMs = avg,
            jitterMs = jitter,
            currentRttMs = latencies.lastOrNull() ?: 0f
        )
    }

    override fun onCleared() {
        super.onCleared()
        stopPing()
        stopTrace()
    }
}
