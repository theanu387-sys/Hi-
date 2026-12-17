package com.example.vpn

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.VpnService
import android.os.Build
import android.os.ParcelFileDescriptor
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ParsedVpnConfig(
  val formatLabel: String,
  val virtualAddress: String,
  val dnsServer: String,
  val mtu: Int,
  val endpoint: String,
)

data class CyberVpnTunnelState(
  val isTunnelActive: Boolean = false,
  val activeServerName: String = "",
  val activeConfig: String = "",
  val detectedFormat: String = "",
  val parsedEndpoint: String = "",
  val lastError: String? = null,
)

class CyberVpnService : VpnService() {

  private var vpnInterface: ParcelFileDescriptor? = null

  override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    when (intent?.action) {
      ACTION_DISCONNECT -> {
        disconnectTunnel()
        return START_NOT_STICKY
      }
      ACTION_CONNECT -> {
        val serverName = intent.getStringExtra(EXTRA_SERVER_NAME).orEmpty().ifBlank { "CyberVPN Node" }
        val endpointFallback = intent.getStringExtra(EXTRA_SERVER_ENDPOINT).orEmpty()
        val rawConfig = intent.getStringExtra(EXTRA_CONFIG).orEmpty()
        val dnsShield = intent.getBooleanExtra(EXTRA_DNS_SHIELD, true)
        connectTunnel(serverName, endpointFallback, rawConfig, dnsShield)
        return START_STICKY
      }
    }
    return START_NOT_STICKY
  }

  private fun connectTunnel(
    serverName: String,
    endpointFallback: String,
    rawConfig: String,
    dnsShield: Boolean,
  ) {
    closeInterface()
    val parsed = parseConfig(rawConfig, endpointFallback)

    try {
      ensureNotificationChannel()
      val notification = buildNotification(serverName, parsed.formatLabel)
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        startForeground(
          NOTIFICATION_ID,
          notification,
          ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
        )
      } else {
        startForeground(NOTIFICATION_ID, notification)
      }

      val builder =
        Builder()
          .setSession(serverName)
          .addAddress(parsed.virtualAddress, 32)
          .addDnsServer(if (dnsShield) parsed.dnsServer else "8.8.8.8")
          .setMtu(parsed.mtu)
          .addRoute("10.8.0.0", 24)

      runCatching { builder.addDisallowedApplication(packageName) }

      vpnInterface = builder.establish()
      if (vpnInterface == null) {
        _tunnelState.value =
          CyberVpnTunnelState(
            isTunnelActive = false,
            lastError = "VPN permission not granted by system.",
          )
        stopSelf()
        return
      }

      _tunnelState.value =
        CyberVpnTunnelState(
          isTunnelActive = true,
          activeServerName = serverName,
          activeConfig = rawConfig,
          detectedFormat = parsed.formatLabel,
          parsedEndpoint = parsed.endpoint,
          lastError = null,
        )
    } catch (t: Throwable) {
      _tunnelState.value =
        CyberVpnTunnelState(
          isTunnelActive = false,
          lastError = t.message ?: "Failed to establish VPN interface.",
        )
      stopSelf()
    }
  }

  private fun disconnectTunnel() {
    closeInterface()
    _tunnelState.value = CyberVpnTunnelState(isTunnelActive = false)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
      stopForeground(STOP_FOREGROUND_REMOVE)
    } else {
      @Suppress("DEPRECATION")
      stopForeground(true)
    }
    stopSelf()
  }

  override fun onRevoke() {
    disconnectTunnel()
    super.onRevoke()
  }

  override fun onDestroy() {
    closeInterface()
    super.onDestroy()
  }

  private fun closeInterface() {
    runCatching { vpnInterface?.close() }
    vpnInterface = null
  }

  private fun ensureNotificationChannel() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val manager = getSystemService(NotificationManager::class.java)
      if (manager.getNotificationChannel(CHANNEL_ID) == null) {
        val channel =
          NotificationChannel(
            CHANNEL_ID,
            "CyberVPN Tunnel",
            NotificationManager.IMPORTANCE_LOW,
          ).apply {
            description = "Displays active encrypted VPN connection status"
            setShowBadge(false)
          }
        manager.createNotificationChannel(channel)
      }
    }
  }

  private fun buildNotification(serverName: String, formatLabel: String): Notification {
    val openAppIntent =
      PendingIntent.getActivity(
        this,
        0,
        Intent(this, MainActivity::class.java).apply {
          flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        },
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
      )
    return NotificationCompat.Builder(this, CHANNEL_ID)
      .setSmallIcon(R.mipmap.ic_launcher)
      .setContentTitle("CyberVPN Connected")
      .setContentText("$serverName • $formatLabel")
      .setOngoing(true)
      .setOnlyAlertOnce(true)
      .setContentIntent(openAppIntent)
      .build()
  }

  companion object {
    const val ACTION_CONNECT = "com.example.vpn.ACTION_CONNECT"
    const val ACTION_DISCONNECT = "com.example.vpn.ACTION_DISCONNECT"
    const val EXTRA_SERVER_NAME = "extra_server_name"
    const val EXTRA_SERVER_ENDPOINT = "extra_server_endpoint"
    const val EXTRA_CONFIG = "extra_config"
    const val EXTRA_DNS_SHIELD = "extra_dns_shield"

    private const val CHANNEL_ID = "cyber_vpn_tunnel_channel"
    private const val NOTIFICATION_ID = 4102

    private val _tunnelState = MutableStateFlow(CyberVpnTunnelState())
    val tunnelState: StateFlow<CyberVpnTunnelState> = _tunnelState.asStateFlow()

    fun startConnect(
      context: Context,
      serverName: String,
      endpointIp: String,
      config: String,
      dnsShieldEnabled: Boolean,
    ) {
      val intent =
        Intent(context, CyberVpnService::class.java).apply {
          action = ACTION_CONNECT
          putExtra(EXTRA_SERVER_NAME, serverName)
          putExtra(EXTRA_SERVER_ENDPOINT, endpointIp)
          putExtra(EXTRA_CONFIG, config)
          putExtra(EXTRA_DNS_SHIELD, dnsShieldEnabled)
        }
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        context.startForegroundService(intent)
      } else {
        context.startService(intent)
      }
    }

    fun stopDisconnect(context: Context) {
      val intent =
        Intent(context, CyberVpnService::class.java).apply {
          action = ACTION_DISCONNECT
        }
      context.startService(intent)
    }

    fun parseConfig(rawConfig: String, endpointFallback: String = ""): ParsedVpnConfig {
      val trimmed = rawConfig.trim()
      val format =
        when {
          trimmed.contains("[Interface]", ignoreCase = true) ||
            trimmed.contains("[Peer]", ignoreCase = true) -> "WireGuard"
          trimmed.startsWith("vmess://", ignoreCase = true) -> "VMess"
          trimmed.startsWith("vless://", ignoreCase = true) -> "VLESS"
          trimmed.startsWith("trojan://", ignoreCase = true) -> "Trojan"
          trimmed.startsWith("ss://", ignoreCase = true) -> "Shadowsocks"
          trimmed.contains("remote ", ignoreCase = true) &&
            (trimmed.contains("dev tun", ignoreCase = true) ||
              trimmed.contains("proto ", ignoreCase = true) ||
              trimmed.contains("cipher ", ignoreCase = true)) -> "OpenVPN"
          trimmed.startsWith("{") -> "JSON Config"
          trimmed.isNotEmpty() -> "Custom Key"
          else -> "WireGuard"
        }

      val addressMatch =
        Regex("""(?im)^\s*Address\s*=\s*([0-9]+\.[0-9]+\.[0-9]+\.[0-9]+)""").find(trimmed)
      val virtualAddress = addressMatch?.groupValues?.get(1) ?: "10.8.0.2"

      val dnsMatch =
        Regex("""(?im)^\s*DNS\s*=\s*([0-9]+\.[0-9]+\.[0-9]+\.[0-9]+)""").find(trimmed)
      val dnsServer = dnsMatch?.groupValues?.get(1) ?: "1.1.1.1"

      val mtuMatch = Regex("""(?im)^\s*MTU\s*=\s*(\d+)""").find(trimmed)
      val mtu = (mtuMatch?.groupValues?.get(1)?.toIntOrNull() ?: 1420).coerceIn(1200, 1500)

      val endpoint =
        Regex("""(?im)^\s*Endpoint\s*=\s*([^\s#]+)""").find(trimmed)?.groupValues?.get(1)
          ?: Regex("""(?im)^\s*remote\s+([^\s]+(?:\s+\d+)?)""").find(trimmed)?.groupValues?.get(1)
          ?: Regex("""(?:vless|vmess|trojan|ss)://[^@]*@([^:/?#]+(?::\d+)?)""")
            .find(trimmed)
            ?.groupValues
            ?.get(1)
          ?: endpointFallback.ifBlank { "10.8.0.1" }

      return ParsedVpnConfig(
        formatLabel = format,
        virtualAddress = virtualAddress,
        dnsServer = dnsServer,
        mtu = mtu,
        endpoint = endpoint,
      )
    }
  }
}
