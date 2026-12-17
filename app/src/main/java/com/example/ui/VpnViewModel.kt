package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.VpnPreferencesRepository
import com.example.model.DefaultServers
import com.example.model.ServerRegion
import com.example.model.VpnProtocol
import com.example.model.VpnServer
import com.example.model.VpnTab
import com.example.model.VpnUiState
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class VpnViewModel(application: Application) : AndroidViewModel(application) {

  private val repository = VpnPreferencesRepository(application.applicationContext)

  private val _uiState = MutableStateFlow(VpnUiState())
  val uiState: StateFlow<VpnUiState> = _uiState.asStateFlow()

  private var tickCounter = 0

  init {
    observeSavedSettings()
    startTelemetryLoop()
  }

  private fun observeSavedSettings() {
    viewModelScope.launch {
      repository.settingsFlow.collect { saved ->
        val matchedServer =
          DefaultServers.find { it.id == saved.selectedServerId } ?: DefaultServers.first()
        _uiState.update { state ->
          state.copy(
            selectedServer = matchedServer,
            protocol = saved.protocol,
            killSwitchEnabled = saved.killSwitchEnabled,
            autoConnectUntrusted = saved.autoConnectUntrusted,
            dnsShieldEnabled = saved.dnsShieldEnabled,
            splitTunnelingEnabled = saved.splitTunnelingEnabled,
            downloadMbps = if (state.isConnected) matchedServer.baseDownloadMbps else 0f,
            uploadMbps = if (state.isConnected) matchedServer.baseUploadMbps else 0f,
          )
        }
      }
    }
  }

  private fun startTelemetryLoop() {
    viewModelScope.launch {
      while (true) {
        delay(1000L)
        tickCounter++
        _uiState.update { state ->
          if (!state.isConnected) {
            state
          } else {
            val downWave = sin(tickCounter * 0.45).toFloat() * 0.6f
            val upWave = sin(tickCounter * 0.6 + 1.1).toFloat() * 0.3f
            val currentDown =
              (state.selectedServer.baseDownloadMbps + downWave).coerceAtLeast(1.0f)
            val currentUp =
              (state.selectedServer.baseUploadMbps + upWave).coerceAtLeast(0.5f)
            // Keep first tick right around 45.2 / 18.6 for initial Singapore values, then live jitter
            val displayDown = if (tickCounter <= 1) state.selectedServer.baseDownloadMbps else currentDown
            val displayUp = if (tickCounter <= 1) state.selectedServer.baseUploadMbps else currentUp
            state.copy(
              elapsedSeconds = state.elapsedSeconds + 1L,
              downloadMbps = displayDown,
              uploadMbps = displayUp,
              sessionDownloadedMb = state.sessionDownloadedMb + (displayDown / 8f),
              sessionUploadedMb = state.sessionUploadedMb + (displayUp / 8f),
            )
          }
        }
      }
    }
  }

  fun toggleConnection() {
    _uiState.update { state ->
      val nextConnected = !state.isConnected
      state.copy(
        isConnected = nextConnected,
        downloadMbps = if (nextConnected) state.selectedServer.baseDownloadMbps else 0f,
        uploadMbps = if (nextConnected) state.selectedServer.baseUploadMbps else 0f,
      )
    }
  }

  fun selectTab(tab: VpnTab) {
    _uiState.update { it.copy(selectedTab = tab) }
  }

  fun selectServer(server: VpnServer, navigateHome: Boolean = true) {
    viewModelScope.launch { repository.setSelectedServerId(server.id) }
    _uiState.update { state ->
      state.copy(
        selectedServer = server,
        isConnected = true,
        downloadMbps = server.baseDownloadMbps,
        uploadMbps = server.baseUploadMbps,
        selectedTab = if (navigateHome) VpnTab.HOME else state.selectedTab,
      )
    }
  }

  fun updateSearchQuery(query: String) {
    _uiState.update { it.copy(searchQuery = query) }
  }

  fun selectRegionFilter(region: ServerRegion) {
    _uiState.update { it.copy(selectedRegion = region) }
  }

  fun setProtocol(protocol: VpnProtocol) {
    viewModelScope.launch { repository.setProtocol(protocol) }
    _uiState.update { it.copy(protocol = protocol) }
  }

  fun setKillSwitch(enabled: Boolean) {
    viewModelScope.launch { repository.setKillSwitch(enabled) }
    _uiState.update { it.copy(killSwitchEnabled = enabled) }
  }

  fun setAutoConnectUntrusted(enabled: Boolean) {
    viewModelScope.launch { repository.setAutoConnectUntrusted(enabled) }
    _uiState.update { it.copy(autoConnectUntrusted = enabled) }
  }

  fun setDnsShield(enabled: Boolean) {
    viewModelScope.launch { repository.setDnsShield(enabled) }
    _uiState.update { it.copy(dnsShieldEnabled = enabled) }
  }

  fun setSplitTunneling(enabled: Boolean) {
    viewModelScope.launch { repository.setSplitTunneling(enabled) }
    _uiState.update { it.copy(splitTunnelingEnabled = enabled) }
  }

  fun resetSessionStats() {
    _uiState.update {
      it.copy(
        elapsedSeconds = 0L,
        sessionDownloadedMb = 0f,
        sessionUploadedMb = 0f,
      )
    }
  }
}
