package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.VpnProtocol
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.vpnDataStore: DataStore<Preferences> by preferencesDataStore(name = "cyber_vpn_prefs")

data class StoredVpnSettings(
  val selectedServerId: String = "sg-fast",
  val protocol: VpnProtocol = VpnProtocol.WIREGUARD,
  val killSwitchEnabled: Boolean = true,
  val autoConnectUntrusted: Boolean = true,
  val dnsShieldEnabled: Boolean = true,
  val splitTunnelingEnabled: Boolean = false,
)

class VpnPreferencesRepository(private val context: Context) {

  private object Keys {
    val SELECTED_SERVER_ID = stringPreferencesKey("selected_server_id")
    val PROTOCOL = stringPreferencesKey("vpn_protocol")
    val KILL_SWITCH = booleanPreferencesKey("kill_switch")
    val AUTO_CONNECT = booleanPreferencesKey("auto_connect_untrusted")
    val DNS_SHIELD = booleanPreferencesKey("dns_shield")
    val SPLIT_TUNNELING = booleanPreferencesKey("split_tunneling")
  }

  val settingsFlow: Flow<StoredVpnSettings> =
    context.vpnDataStore.data.map { prefs ->
      val protocolName = prefs[Keys.PROTOCOL] ?: VpnProtocol.WIREGUARD.name
      val protocol =
        runCatching { VpnProtocol.valueOf(protocolName) }.getOrDefault(VpnProtocol.WIREGUARD)
      StoredVpnSettings(
        selectedServerId = prefs[Keys.SELECTED_SERVER_ID] ?: "sg-fast",
        protocol = protocol,
        killSwitchEnabled = prefs[Keys.KILL_SWITCH] ?: true,
        autoConnectUntrusted = prefs[Keys.AUTO_CONNECT] ?: true,
        dnsShieldEnabled = prefs[Keys.DNS_SHIELD] ?: true,
        splitTunnelingEnabled = prefs[Keys.SPLIT_TUNNELING] ?: false,
      )
    }

  suspend fun setSelectedServerId(serverId: String) {
    context.vpnDataStore.edit { it[Keys.SELECTED_SERVER_ID] = serverId }
  }

  suspend fun setProtocol(protocol: VpnProtocol) {
    context.vpnDataStore.edit { it[Keys.PROTOCOL] = protocol.name }
  }

  suspend fun setKillSwitch(enabled: Boolean) {
    context.vpnDataStore.edit { it[Keys.KILL_SWITCH] = enabled }
  }

  suspend fun setAutoConnectUntrusted(enabled: Boolean) {
    context.vpnDataStore.edit { it[Keys.AUTO_CONNECT] = enabled }
  }

  suspend fun setDnsShield(enabled: Boolean) {
    context.vpnDataStore.edit { it[Keys.DNS_SHIELD] = enabled }
  }

  suspend fun setSplitTunneling(enabled: Boolean) {
    context.vpnDataStore.edit { it[Keys.SPLIT_TUNNELING] = enabled }
  }
}
