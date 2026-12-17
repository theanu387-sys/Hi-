package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.VpnProtocol
import com.example.model.VpnServer
import com.example.network.GitHubServerApi
import com.squareup.moshi.Types
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.vpnDataStore: DataStore<Preferences> by preferencesDataStore(name = "cyber_vpn_prefs")

data class StoredVpnSettings(
  val selectedServerId: String = "sg-fast",
  val protocol: VpnProtocol = VpnProtocol.WIREGUARD,
  val killSwitchEnabled: Boolean = true,
  val autoConnectUntrusted: Boolean = true,
  val dnsShieldEnabled: Boolean = true,
  val splitTunnelingEnabled: Boolean = false,
  val cachedRemoteServers: List<VpnServer> = emptyList(),
  val customServers: List<VpnServer> = emptyList(),
  val lastSyncEpochMs: Long = 0L,
)

class VpnPreferencesRepository(private val context: Context) {

  private object Keys {
    val SELECTED_SERVER_ID = stringPreferencesKey("selected_server_id")
    val PROTOCOL = stringPreferencesKey("vpn_protocol")
    val KILL_SWITCH = booleanPreferencesKey("kill_switch")
    val AUTO_CONNECT = booleanPreferencesKey("auto_connect_untrusted")
    val DNS_SHIELD = booleanPreferencesKey("dns_shield")
    val SPLIT_TUNNELING = booleanPreferencesKey("split_tunneling")
    val CACHED_REMOTE_SERVERS = stringPreferencesKey("cached_remote_servers_json")
    val CUSTOM_SERVERS = stringPreferencesKey("custom_servers_json")
    val LAST_SYNC_EPOCH_MS = longPreferencesKey("last_sync_epoch_ms")
    val FALLBACK_DEVICE_SEED = stringPreferencesKey("fallback_device_seed")
  }

  private val serverListType =
    Types.newParameterizedType(List::class.java, VpnServer::class.java)
  private val serverListAdapter = GitHubServerApi.moshi.adapter<List<VpnServer>>(serverListType)

  val settingsFlow: Flow<StoredVpnSettings> =
    context.vpnDataStore.data.map { prefs ->
      val protocolName = prefs[Keys.PROTOCOL] ?: VpnProtocol.WIREGUARD.name
      val protocol =
        runCatching { VpnProtocol.valueOf(protocolName) }.getOrDefault(VpnProtocol.WIREGUARD)
      val cachedRemote = decodeServers(prefs[Keys.CACHED_REMOTE_SERVERS])
      val custom = decodeServers(prefs[Keys.CUSTOM_SERVERS])

      StoredVpnSettings(
        selectedServerId = prefs[Keys.SELECTED_SERVER_ID] ?: "sg-fast",
        protocol = protocol,
        killSwitchEnabled = prefs[Keys.KILL_SWITCH] ?: true,
        autoConnectUntrusted = prefs[Keys.AUTO_CONNECT] ?: true,
        dnsShieldEnabled = prefs[Keys.DNS_SHIELD] ?: true,
        splitTunnelingEnabled = prefs[Keys.SPLIT_TUNNELING] ?: false,
        cachedRemoteServers = cachedRemote,
        customServers = custom,
        lastSyncEpochMs = prefs[Keys.LAST_SYNC_EPOCH_MS] ?: 0L,
      )
    }

  suspend fun getOrCreateFallbackSeed(): String {
    val existing = context.vpnDataStore.data.first()[Keys.FALLBACK_DEVICE_SEED]
    if (!existing.isNullOrBlank()) return existing
    val created = UUID.randomUUID().toString()
    context.vpnDataStore.edit { it[Keys.FALLBACK_DEVICE_SEED] = created }
    return created
  }

  private fun decodeServers(json: String?): List<VpnServer> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching { serverListAdapter.fromJson(json).orEmpty() }.getOrDefault(emptyList())
  }

  private fun encodeServers(servers: List<VpnServer>): String {
    return runCatching { serverListAdapter.toJson(servers) }.getOrDefault("[]")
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

  suspend fun saveCachedRemoteServers(servers: List<VpnServer>, syncedAtMs: Long) {
    val json = encodeServers(servers)
    context.vpnDataStore.edit {
      it[Keys.CACHED_REMOTE_SERVERS] = json
      it[Keys.LAST_SYNC_EPOCH_MS] = syncedAtMs
    }
  }

  suspend fun saveCustomServers(servers: List<VpnServer>) {
    val json = encodeServers(servers)
    context.vpnDataStore.edit { it[Keys.CUSTOM_SERVERS] = json }
  }
}
