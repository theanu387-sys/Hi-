package com.example.model

enum class VpnTab {
  HOME,
  SERVERS,
  SETTINGS,
  ACCOUNT,
}

enum class ServerRegion(val label: String) {
  ALL("All"),
  ASIA("Asia"),
  EUROPE("Europe"),
  AMERICAS("Americas"),
}

enum class FlagCode {
  SG,
  JP,
  DE,
  GB,
  US,
  AU,
  NL,
  CH,
  FR,
  CA,
  IN,
  KR,
  OTHER,
}

enum class VpnProtocol(
  val title: String,
  val subtitle: String,
  val badge: String,
) {
  WIREGUARD(
    title = "WireGuard",
    subtitle = "Modern kernel-grade cipher with lowest latency",
    badge = "FASTEST",
  ),
  OPENVPN_TCP(
    title = "OpenVPN (TCP)",
    subtitle = "High reliability across strict firewalls & proxies",
    badge = "STEALTH",
  ),
  IKEV2(
    title = "IKEv2 / IPsec",
    subtitle = "Instant handover when switching Wi-Fi and 5G",
    badge = "MOBILE",
  ),
}

data class RemoteServerDto(
  val id: String? = null,
  val name: String? = null,
  val countryCode: String? = null,
  val region: String? = null,
  val ping: Int? = null,
  val load: Int? = null,
  val config: String? = null,
)

data class VpnServer(
  val id: String,
  val displayName: String,
  val country: String,
  val city: String,
  val countryCode: String,
  val latencyMs: Int,
  val region: ServerRegion,
  val loadPercent: Int,
  val flagCode: FlagCode,
  val mapNormX: Float,
  val mapNormY: Float,
  val baseDownloadMbps: Float,
  val baseUploadMbps: Float,
  val endpointIp: String,
  val config: String = "",
  val isCustom: Boolean = false,
  val isVip: Boolean = false,
  val expiryTimestamp: Long = 0L,
  val lockedHardwareId: String = "",
)

data class VpnUiState(
  val isConnected: Boolean = true,
  val elapsedSeconds: Long = 5058L, // 01:24:18
  val selectedServer: VpnServer = DefaultServers.first(),
  val servers: List<VpnServer> = DefaultServers,
  val customServers: List<VpnServer> = emptyList(),
  val hardwareId: String = "",
  val vipErrorDialogMessage: String? = null,
  val isRefreshingServers: Boolean = false,
  val serverSyncLabel: String = "Syncing nodes…",
  val isUsingOfflineCache: Boolean = false,
  val downloadMbps: Float = 45.2f,
  val uploadMbps: Float = 18.6f,
  val sessionDownloadedMb: Float = 1284.4f,
  val sessionUploadedMb: Float = 412.8f,
  val selectedTab: VpnTab = VpnTab.HOME,
  val protocol: VpnProtocol = VpnProtocol.WIREGUARD,
  val killSwitchEnabled: Boolean = true,
  val autoConnectUntrusted: Boolean = true,
  val dnsShieldEnabled: Boolean = true,
  val splitTunnelingEnabled: Boolean = false,
  val searchQuery: String = "",
  val selectedRegion: ServerRegion = ServerRegion.ALL,
  val activeTunnelConfigSummary: String = "",
)

val DefaultServers =
  listOf(
    VpnServer(
      id = "sg-fast",
      displayName = "Singapore - Fast Server",
      country = "Singapore",
      city = "Singapore",
      countryCode = "SG",
      latencyMs = 12,
      region = ServerRegion.ASIA,
      loadPercent = 24,
      flagCode = FlagCode.SG,
      mapNormX = 0.775f,
      mapNormY = 0.595f,
      baseDownloadMbps = 45.2f,
      baseUploadMbps = 18.6f,
      endpointIp = "103.214.112.48",
      config =
        """
        [Interface]
        PrivateKey = <local-client-key>
        Address = 10.8.0.2/32
        DNS = 1.1.1.1
        MTU = 1420
        [Peer]
        PublicKey = sgFastServerPublicKey==
        Endpoint = 103.214.112.48:51820
        AllowedIPs = 0.0.0.0/0
        """.trimIndent(),
    ),
    VpnServer(
      id = "jp-tokyo",
      displayName = "Tokyo - Low Ping Core",
      country = "Japan",
      city = "Tokyo",
      countryCode = "JP",
      latencyMs = 24,
      region = ServerRegion.ASIA,
      loadPercent = 31,
      flagCode = FlagCode.JP,
      mapNormX = 0.855f,
      mapNormY = 0.395f,
      baseDownloadMbps = 43.8f,
      baseUploadMbps = 17.9f,
      endpointIp = "45.76.210.94",
      config =
        """
        [Interface]
        Address = 10.8.0.3/32
        DNS = 1.1.1.1
        [Peer]
        Endpoint = 45.76.210.94:51820
        """.trimIndent(),
    ),
    VpnServer(
      id = "au-sydney",
      displayName = "Sydney - Edge Node",
      country = "Australia",
      city = "Sydney",
      countryCode = "AU",
      latencyMs = 39,
      region = ServerRegion.ASIA,
      loadPercent = 19,
      flagCode = FlagCode.AU,
      mapNormX = 0.885f,
      mapNormY = 0.775f,
      baseDownloadMbps = 39.4f,
      baseUploadMbps = 15.8f,
      endpointIp = "139.99.184.22",
      config =
        """
        [Interface]
        Address = 10.8.0.4/32
        DNS = 1.1.1.1
        [Peer]
        Endpoint = 139.99.184.22:51820
        """.trimIndent(),
    ),
    VpnServer(
      id = "de-frankfurt",
      displayName = "Frankfurt - Encrypted Hub",
      country = "Germany",
      city = "Frankfurt",
      countryCode = "DE",
      latencyMs = 42,
      region = ServerRegion.EUROPE,
      loadPercent = 44,
      flagCode = FlagCode.DE,
      mapNormX = 0.525f,
      mapNormY = 0.315f,
      baseDownloadMbps = 41.5f,
      baseUploadMbps = 16.4f,
      endpointIp = "185.220.101.67",
      config =
        """
        [Interface]
        Address = 10.8.0.5/32
        DNS = 1.1.1.1
        [Peer]
        Endpoint = 185.220.101.67:51820
        """.trimIndent(),
    ),
    VpnServer(
      id = "nl-amsterdam",
      displayName = "Amsterdam - High Speed",
      country = "Netherlands",
      city = "Amsterdam",
      countryCode = "NL",
      latencyMs = 38,
      region = ServerRegion.EUROPE,
      loadPercent = 28,
      flagCode = FlagCode.NL,
      mapNormX = 0.505f,
      mapNormY = 0.300f,
      baseDownloadMbps = 42.1f,
      baseUploadMbps = 17.1f,
      endpointIp = "194.36.144.19",
      config =
        """
        [Interface]
        Address = 10.8.0.6/32
        DNS = 1.1.1.1
        [Peer]
        Endpoint = 194.36.144.19:51820
        """.trimIndent(),
    ),
    VpnServer(
      id = "ch-zurich",
      displayName = "Zurich - Privacy Vault",
      country = "Switzerland",
      city = "Zurich",
      countryCode = "CH",
      latencyMs = 45,
      region = ServerRegion.EUROPE,
      loadPercent = 21,
      flagCode = FlagCode.CH,
      mapNormX = 0.515f,
      mapNormY = 0.345f,
      baseDownloadMbps = 38.9f,
      baseUploadMbps = 15.2f,
      endpointIp = "179.43.162.104",
      config =
        """
        [Interface]
        Address = 10.8.0.7/32
        DNS = 1.1.1.1
        [Peer]
        Endpoint = 179.43.162.104:51820
        """.trimIndent(),
    ),
    VpnServer(
      id = "gb-london",
      displayName = "London - Ultra Tunnel",
      country = "United Kingdom",
      city = "London",
      countryCode = "GB",
      latencyMs = 47,
      region = ServerRegion.EUROPE,
      loadPercent = 36,
      flagCode = FlagCode.GB,
      mapNormX = 0.475f,
      mapNormY = 0.305f,
      baseDownloadMbps = 40.3f,
      baseUploadMbps = 16.0f,
      endpointIp = "51.142.88.13",
      config =
        """
        [Interface]
        Address = 10.8.0.8/32
        DNS = 1.1.1.1
        [Peer]
        Endpoint = 51.142.88.13:51820
        """.trimIndent(),
    ),
    VpnServer(
      id = "us-newyork",
      displayName = "New York - East Shield",
      country = "United States",
      city = "New York",
      countryCode = "US",
      latencyMs = 68,
      region = ServerRegion.AMERICAS,
      loadPercent = 52,
      flagCode = FlagCode.US,
      mapNormX = 0.275f,
      mapNormY = 0.375f,
      baseDownloadMbps = 36.7f,
      baseUploadMbps = 14.3f,
      endpointIp = "198.51.100.77",
      config =
        """
        [Interface]
        Address = 10.8.0.9/32
        DNS = 1.1.1.1
        [Peer]
        Endpoint = 198.51.100.77:51820
        """.trimIndent(),
    ),
  )
