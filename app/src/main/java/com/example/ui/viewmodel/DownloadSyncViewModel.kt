package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Simulates a variable-speed network download (`0f..100f`) with realistic slowdowns,
 * brief stalls, and fast catch-up bursts to demonstrate [com.example.update.ProgressSyncedVideoController].
 */
class DownloadSyncViewModel : ViewModel() {

    private val _downloadProgress = MutableStateFlow(0f)
    val downloadProgress: StateFlow<Float> = _downloadProgress.asStateFlow()

    private val _networkStatusLabel = MutableStateFlow("Preparing downlink…")
    val networkStatusLabel: StateFlow<String> = _networkStatusLabel.asStateFlow()

    private val _isPaused = MutableStateFlow(false)
    val isPaused: StateFlow<Boolean> = _isPaused.asStateFlow()

    private var simulationJob: Job? = null

    init {
        startSimulation()
    }

    fun startSimulation() {
        simulationJob?.cancel()
        _downloadProgress.value = 0f
        _isPaused.value = false
        _networkStatusLabel.value = "Initial burst · cruising speed"

        simulationJob = viewModelScope.launch {
            var progress = 0f
            var tick = 0
            while (progress < 100f) {
                delay(140L)
                if (_isPaused.value) continue
                tick++

                // Variable network profile:
                // - Ticks 1..20: steady start (0 -> ~24%)
                // - Ticks 21..42: simulated network congestion / stall (~24 -> ~30%)
                // - Ticks 43..72: high-speed fiber catch-up burst (~30 -> ~84%)
                // - Ticks 73+: final verification cadence (~84 -> 100%)
                val delta = when {
                    tick in 21..32 -> {
                        _networkStatusLabel.value = "Network congestion · pausing video ahead"
                        0.08f
                    }
                    tick in 33..44 -> {
                        _networkStatusLabel.value = "Slow cellular link · stretching video (0.3×–0.8×)"
                        0.45f
                    }
                    tick in 45..70 -> {
                        _networkStatusLabel.value = "5G burst catch-up · accelerating (1.3×–2.5×)"
                        2.15f
                    }
                    else -> {
                        _networkStatusLabel.value = "Steady download · synchronized playback"
                        1.15f
                    }
                }

                progress = (progress + delta).coerceIn(0f, 100f)
                _downloadProgress.value = progress
            }
            _networkStatusLabel.value = "Download complete · 100%"
        }
    }

    fun togglePause() {
        _isPaused.value = !_isPaused.value
        if (_isPaused.value) {
            _networkStatusLabel.value = "Paused · waiting for resume"
        }
    }

    fun restartSimulation() {
        startSimulation()
    }

    override fun onCleared() {
        super.onCleared()
        simulationJob?.cancel()
    }
}
