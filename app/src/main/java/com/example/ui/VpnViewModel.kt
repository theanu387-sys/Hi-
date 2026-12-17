package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.crypto.HardwareIdProvider
import com.example.crypto.VipDecryptResult
import com.example.crypto.VipVlessCrypto
import com.example.crypto.VipVlessPayload
import com.example.data.VpnPreferencesRepository
import com.example.model.DefaultServers
import com.example.model.FlagCode
import com.example.model.ServerRegion
import com.example.model.VpnProtocol
import com.example.model.VpnServer
import com.example.model.VpnTab
import com.example.model.VpnUiState
import com.example.network.GitHubServerApi
import com.example.vpn.CyberVpnService
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.sin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface VpnServiceCommand {
  data class Connect(val server: VpnServer, val dnsShieldEnabled: Boolean) : VpnServiceCommand
  data object Disconnect : VpnServiceCommand
}

object VipValidator {
  const val ERROR_DEVICE_MISMATCH =
    "Device Mismatch! This VIP file is locked to another Hardware ID."
  const val ERROR_VIP_EXPIRED =
    "VIP File Expired! Please contact Admin to renew."

  fun validatePayload(
    payload: VipVlessPayload,
    currentHardwareId: String,
    nowMs: Long = System.currentTimeMillis(),
  ): String? {
    val locked = payload.lockedHardwareId.trim()
    if (locked.isNotEmpty() && !locked.equals(currentHardwareId.trim(), ignoreCase = true)) {
      return ERROR_DEVICE_MISMATCH
    }
    if (payload.expiryTimestamp > 0L && nowMs > payload.expiryTimestamp) {
      return ERROR_VIP_EXPIRED
    }
    return null
  }

  fun validateServer(
    server: VpnServer,
    currentHardwareId: String,
    nowMs: Long = System.currentTimeMillis(),
  ): String? {
    if (!server.isVip) return null
    val locked = server.lockedHardwareId.trim()
    if (locked.isNotEmpty() && !locked.equals(currentHardwareId.trim(), ignoreCase = true)) {
      return ERROR_DEVICE_MISMATCH
    }
    if (server.expiryTimestamp > 0L && nowMs > server.expiryTimestamp) {
      return ERROR_VIP_EXPIRED
    }
    return null
  }
}

class VpnViewModel(application: Application) : AndroidViewModel(application) {

  private val repository = VpnPreferencesRepository(application.applicationContext)

  private val _uiState = MutableStateFlow(VpnUiState())
  val uiState: StateFlow<VpnUiState> = _uiState.asStateFlow()

  private val _serviceCommands = MutableSharedFlow<VpnServiceCommand>(extraBufferCapacity = 4)
  val serviceCommands: SharedFlow<VpnServiceCommand> = _serviceCommands.asSharedFlow()

  private val _uiMessages = MutableSharedFlow<String>(extraBufferCapacity = 4)
  val uiMessages: SharedFlow<String> = _uiMessages.asSharedFlow()

  private var tickCounter = 0

  init {
    initializeHardwareId()
    observeSavedSettings()
    observeTunnelService()
    refreshServers(isAutoFetch = true)
    startTelemetryLoop()
  }

  private fun initializeHardwareId() {
    viewModelScope.launch {
      val fallbackSeed = repository.getOrCreateFallbackSeed()
      val hwid =
        HardwareIdProvider.getOrCreateHardwareId(
          context = getApplication<Application>().applicationContext,
          fallbackSeed = fallbackSeed,
        )
      _uiState.update { it.copy(hardwareId = hwid) }
    }
  }

  private fun observeSavedSettings() {
    viewModelScope.launch {
      repository.settingsFlow.collect { saved ->
        _uiState.update { state ->
          val remoteList = saved.cachedRemoteServers.ifEmpty { DefaultServers }
          val combined = saved.customServers + remoteList
          val matchedServer =
            combined.find { it.id == saved.selectedServerId }
              ?: combined.firstOrNull()
              ?: DefaultServers.first()
          state.copy(
            servers = remoteList,
            customServers = saved.customServers,
            selectedServer = matchedServer,
            protocol = saved.protocol,
            killSwitchEnabled = saved.killSwitchEnabled,
            autoConnectUntrusted = saved.autoConnectUntrusted,
            dnsShieldEnabled = saved.dnsShieldEnabled,
            splitTunnelingEnabled = saved.splitTunnelingEnabled,
            downloadMbps = if (state.isConnected) matchedServer.baseDownloadMbps else 0f,
            uploadMbps = if (state.isConnected) matchedServer.baseUploadMbps else 0f,
            serverSyncLabel =
              if (saved.lastSyncEpochMs > 0L && state.isUsingOfflineCache) {
                "Cached • ${formatSyncTime(saved.lastSyncEpochMs)}"
              } else {
                state.serverSyncLabel
              },
          )
        }
      }
    }
  }

  private fun observeTunnelService() {
    viewModelScope.launch {
      CyberVpnService.tunnelState.collect { tunnel ->
        if (tunnel.lastError != null) {
          _uiState.update {
            it.copy(
              isConnected = false,
              downloadMbps = 0f,
              uploadMbps = 0f,
              activeTunnelConfigSummary = "",
            )
          }
          _uiMessages.tryEmit(tunnel.lastError)
        } else if (tunnel.isTunnelActive) {
          _uiState.update { state ->
            val summary =
              if (state.selectedServer.isCustom) "Protected Tunnel"
              else "${tunnel.detectedFormat} • ${tunnel.parsedEndpoint}"
            state.copy(
              isConnected = true,
              activeTunnelConfigSummary = summary,
            )
          }
        }
      }
    }
  }

  fun refreshServers(isAutoFetch: Boolean = false) {
    viewModelScope.launch {
      _uiState.update {
        it.copy(
          isRefreshingServers = true,
          serverSyncLabel = "Syncing from GitHub…",
        )
      }
      val fetchResult =
        withContext(Dispatchers.IO) {
          runCatching {
            val dtos = GitHubServerApi.service.fetchServers()
            dtos.mapIndexedNotNull { idx, dto -> GitHubServerApi.mapDtoToServer(dto, idx) }
          }
        }

      fetchResult.fold(
        onSuccess = { remoteServers ->
          if (remoteServers.isNotEmpty()) {
            val nowMs = System.currentTimeMillis()
            repository.saveCachedRemoteServers(remoteServers, nowMs)
            _uiState.update { state ->
              val all = state.customServers + remoteServers
              val updatedSelected =
                all.find { it.id == state.selectedServer.id }
                  ?: if (state.selectedServer.isCustom) state.selectedServer else remoteServers.first()
              state.copy(
                servers = remoteServers,
                selectedServer = updatedSelected,
                isRefreshingServers = false,
                isUsingOfflineCache = false,
                serverSyncLabel = "Live • ${formatSyncTime(nowMs)}",
              )
            }
            if (!isAutoFetch) {
              _uiMessages.tryEmit("Updated ${remoteServers.size} servers from GitHub")
            }
          } else {
            _uiState.update {
              it.copy(
                isRefreshingServers = false,
                isUsingOfflineCache = true,
                serverSyncLabel = "Offline cache active",
              )
            }
          }
        },
        onFailure = {
          _uiState.update { state ->
            state.copy(
              isRefreshingServers = false,
              isUsingOfflineCache = true,
              serverSyncLabel = "Offline cache (${state.servers.size} nodes)",
            )
          }
          if (!isAutoFetch) {
            _uiMessages.tryEmit("Offline mode: using cached server list")
          }
        },
      )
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
            val displayDown =
              if (tickCounter <= 1) state.selectedServer.baseDownloadMbps else currentDown
            val displayUp =
              if (tickCounter <= 1) state.selectedServer.baseUploadMbps else currentUp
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
    val current = _uiState.value
    if (current.isConnected) {
      _uiState.update {
        it.copy(
          isConnected = false,
          downloadMbps = 0f,
          uploadMbps = 0f,
          activeTunnelConfigSummary = "",
        )
      }
      _serviceCommands.tryEmit(VpnServiceCommand.Disconnect)
    } else {
      val vipError = VipValidator.validateServer(current.selectedServer, current.hardwareId)
      if (vipError != null) {
        _uiState.update {
          it.copy(
            isConnected = false,
            downloadMbps = 0f,
            uploadMbps = 0f,
            vipErrorDialogMessage = vipError,
          )
        }
        return
      }
      _serviceCommands.tryEmit(
        VpnServiceCommand.Connect(
          server = current.selectedServer,
          dnsShieldEnabled = current.dnsShieldEnabled,
        )
      )
    }
  }

  fun onVpnPermissionOutcome(granted: Boolean, pendingServer: VpnServer?) {
    if (!granted || pendingServer == null) {
      _uiState.update {
        it.copy(
          isConnected = false,
          downloadMbps = 0f,
          uploadMbps = 0f,
        )
      }
      _uiMessages.tryEmit("VPN permission is required to start the tunnel")
      return
    }
    val parsed = CyberVpnService.parseConfig(pendingServer.config, pendingServer.endpointIp)
    _uiState.update { state ->
      val summary =
        if (pendingServer.isCustom) "Protected Tunnel"
        else "${parsed.formatLabel} • ${parsed.endpoint}"
      state.copy(
        isConnected = true,
        selectedServer = pendingServer,
        downloadMbps = pendingServer.baseDownloadMbps,
        uploadMbps = pendingServer.baseUploadMbps,
        activeTunnelConfigSummary = summary,
      )
    }
  }

  fun selectTab(tab: VpnTab) {
    _uiState.update { it.copy(selectedTab = tab) }
  }

  fun selectServer(server: VpnServer, navigateHome: Boolean = true) {
    val vipError = VipValidator.validateServer(server, _uiState.value.hardwareId)
    if (vipError != null) {
      _uiState.update { it.copy(vipErrorDialogMessage = vipError) }
      return
    }

    viewModelScope.launch { repository.setSelectedServerId(server.id) }
    val wasConnected = _uiState.value.isConnected
    _uiState.update { state ->
      state.copy(
        selectedServer = server,
        downloadMbps = if (wasConnected) server.baseDownloadMbps else 0f,
        uploadMbps = if (wasConnected) server.baseUploadMbps else 0f,
        selectedTab = if (navigateHome) VpnTab.HOME else state.selectedTab,
      )
    }
    if (wasConnected) {
      _serviceCommands.tryEmit(
        VpnServiceCommand.Connect(
          server = server,
          dnsShieldEnabled = _uiState.value.dnsShieldEnabled,
        )
      )
    }
  }

  fun importVipVlessFile(rawContent: String): Boolean {
    when (val result = VipVlessCrypto.decryptPayload(rawContent)) {
      is VipDecryptResult.Failure -> {
        _uiState.update { it.copy(vipErrorDialogMessage = result.reason) }
        return false
      }
      is VipDecryptResult.Success -> {
        val payload = result.payload
        val currentHwid = _uiState.value.hardwareId
        val validationError = VipValidator.validatePayload(payload, currentHwid)
        if (validationError != null) {
          _uiState.update { it.copy(vipErrorDialogMessage = validationError) }
          return false
        }

        val parsed = CyberVpnService.parseConfig(payload.key)
        val vipServer =
          VpnServer(
            id = "vip-${System.currentTimeMillis()}",
            displayName = payload.name,
            country = "VIP Profile",
            city = "Protected",
            countryCode = "VIP",
            latencyMs = 11,
            region = ServerRegion.ALL,
            loadPercent = 10,
            flagCode = FlagCode.OTHER,
            mapNormX = 0.50f,
            mapNormY = 0.45f,
            baseDownloadMbps = 54.0f,
            baseUploadMbps = 22.5f,
            endpointIp = parsed.endpoint,
            config = payload.key,
            isCustom = true,
            isVip = true,
            expiryTimestamp = payload.expiryTimestamp,
            lockedHardwareId = payload.lockedHardwareId.trim().uppercase(),
          )

        val updatedCustomList = listOf(vipServer) + _uiState.value.customServers
        viewModelScope.launch {
          repository.saveCustomServers(updatedCustomList)
          repository.setSelectedServerId(vipServer.id)
        }
        _uiState.update { state ->
          state.copy(
            customServers = updatedCustomList,
            selectedServer = vipServer,
          )
        }
        _uiMessages.tryEmit("Imported VIP profile \"${payload.name}\"")
        return true
      }
    }
  }

  fun createVipToken(
    configName: String,
    rawKey: String,
    expiryTimestamp: Long,
    lockedHardwareId: String,
  ): String? {
    val cleanName = configName.trim()
    val cleanKey = rawKey.trim()
    if (cleanName.isEmpty() || cleanKey.isEmpty()) {
      _uiMessages.tryEmit("Config Name and Key are required")
      return null
    }
    val payload =
      VipVlessPayload(
        name = cleanName,
        key = cleanKey,
        expiryTimestamp = expiryTimestamp,
        lockedHardwareId = lockedHardwareId.trim().uppercase(),
      )
    return VipVlessCrypto.encryptToken(payload)
  }

  fun createAndExportVipFile(
    configName: String,
    rawKey: String,
    expiryTimestamp: Long,
    lockedHardwareId: String,
  ): File? {
    val cleanName = configName.trim()
    val cleanKey = rawKey.trim()
    if (cleanName.isEmpty() || cleanKey.isEmpty()) {
      _uiMessages.tryEmit("Config Name and Key are required")
      return null
    }
    val payload =
      VipVlessPayload(
        name = cleanName,
        key = cleanKey,
        expiryTimestamp = expiryTimestamp,
        lockedHardwareId = lockedHardwareId.trim().uppercase(),
      )
    val encrypted = VipVlessCrypto.encryptPayload(payload)
    return VipVlessCrypto.writeExportFile(
      cacheDir = getApplication<Application>().cacheDir,
      configName = cleanName,
      encryptedContent = encrypted,
    )
  }

  fun importCustomConfig(rawName: String, rawConfig: String): Boolean {
    val cleanConfig = rawConfig.trim()
    if (cleanConfig.isEmpty()) {
      _uiMessages.tryEmit("Configuration text cannot be empty")
      return false
    }

    if (VipVlessCrypto.isEncryptedVipContent(cleanConfig)) {
      return importVipVlessFile(cleanConfig)
    }

    val existingCount = _uiState.value.customServers.size
    val parsed = CyberVpnService.parseConfig(cleanConfig)
    val cleanName =
      rawName.trim().ifEmpty { "Custom ${parsed.formatLabel} #${existingCount + 1}" }

    val customServer =
      VpnServer(
        id = "custom-${System.currentTimeMillis()}",
        displayName = cleanName,
        country = "Custom Profile",
        city = "Protected",
        countryCode = "CUSTOM",
        latencyMs = 15,
        region = ServerRegion.ALL,
        loadPercent = 12,
        flagCode = FlagCode.OTHER,
        mapNormX = 0.50f,
        mapNormY = 0.45f,
        baseDownloadMbps = 48.5f,
        baseUploadMbps = 20.4f,
        endpointIp = parsed.endpoint,
        config = cleanConfig,
        isCustom = true,
      )

    val updatedCustomList = listOf(customServer) + _uiState.value.customServers
    viewModelScope.launch {
      repository.saveCustomServers(updatedCustomList)
      repository.setSelectedServerId(customServer.id)
    }
    _uiState.update { state ->
      state.copy(
        customServers = updatedCustomList,
        selectedServer = customServer,
      )
    }
    _uiMessages.tryEmit("Saved custom server \"$cleanName\"")
    return true
  }

  fun deleteCustomServer(serverId: String) {
    val current = _uiState.value
    val updatedCustom = current.customServers.filterNot { it.id == serverId }
    val fallbackSelected =
      if (current.selectedServer.id == serverId) {
        (updatedCustom + current.servers).firstOrNull() ?: DefaultServers.first()
      } else {
        current.selectedServer
      }

    viewModelScope.launch {
      repository.saveCustomServers(updatedCustom)
      if (current.selectedServer.id == serverId) {
        repository.setSelectedServerId(fallbackSelected.id)
      }
    }
    _uiState.update { state ->
      state.copy(
        customServers = updatedCustom,
        selectedServer = fallbackSelected,
        downloadMbps = if (state.isConnected) fallbackSelected.baseDownloadMbps else 0f,
        uploadMbps = if (state.isConnected) fallbackSelected.baseUploadMbps else 0f,
      )
    }
    _uiMessages.tryEmit("Removed custom server")
  }

  fun dismissVipErrorDialog() {
    _uiState.update { it.copy(vipErrorDialogMessage = null) }
  }

  fun showMessage(message: String) {
    _uiMessages.tryEmit(message)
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

  private fun formatSyncTime(epochMs: Long): String {
    val formatter = SimpleDateFormat("HH:mm", Locale.US)
    return formatter.format(Date(epochMs))
  }
}
