package com.example

import com.example.model.FlagCode
import com.example.model.RemoteServerDto
import com.example.model.ServerRegion
import com.example.network.GitHubServerApi
import com.example.vpn.CyberVpnService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class VpnConfigAndMapperTest {

  @Test
  fun `mapDtoToServer maps all remote JSON fields accurately`() {
    val dto =
      RemoteServerDto(
        id = "sg-01",
        name = "Singapore - Cyber Core",
        countryCode = "SG",
        region = "Asia",
        ping = 14,
        load = 22,
        config = "[Interface]\nAddress = 10.9.0.2/32\n[Peer]\nEndpoint = 103.10.10.5:51820",
      )

    val server = GitHubServerApi.mapDtoToServer(dto, 0)
    assertNotNull(server)
    assertEquals("sg-01", server!!.id)
    assertEquals("Singapore - Cyber Core", server.displayName)
    assertEquals("SG", server.countryCode)
    assertEquals(FlagCode.SG, server.flagCode)
    assertEquals(ServerRegion.ASIA, server.region)
    assertEquals(14, server.latencyMs)
    assertEquals(22, server.loadPercent)
    assertEquals("103.10.10.5", server.endpointIp)
  }

  @Test
  fun `parseConfig handles WireGuard OpenVPN and VLESS links`() {
    val wg =
      CyberVpnService.parseConfig(
        "[Interface]\nAddress = 10.66.66.2/32\nDNS = 9.9.9.9\nMTU = 1380\n[Peer]\nEndpoint = 45.10.20.30:51820"
      )
    assertEquals("WireGuard", wg.formatLabel)
    assertEquals("10.66.66.2", wg.virtualAddress)
    assertEquals("9.9.9.9", wg.dnsServer)
    assertEquals(1380, wg.mtu)
    assertEquals("45.10.20.30:51820", wg.endpoint)

    val ovpn =
      CyberVpnService.parseConfig("client\ndev tun\nproto udp\nremote vpn.example.org 1194")
    assertEquals("OpenVPN", ovpn.formatLabel)
    assertEquals("vpn.example.org 1194", ovpn.endpoint)

    val vless =
      CyberVpnService.parseConfig("vless://uuid-here@sg.v2node.net:443?security=tls#SG")
    assertEquals("VLESS", vless.formatLabel)
    assertEquals("sg.v2node.net:443", vless.endpoint)
  }
}
