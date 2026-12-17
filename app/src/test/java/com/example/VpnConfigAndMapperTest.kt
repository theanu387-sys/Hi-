package com.example

import com.example.crypto.HardwareIdProvider
import com.example.crypto.VipDecryptResult
import com.example.crypto.VipVlessCrypto
import com.example.crypto.VipVlessPayload
import com.example.model.FlagCode
import com.example.model.RemoteServerDto
import com.example.model.ServerRegion
import com.example.network.GitHubServerApi
import com.example.ui.VipValidator
import com.example.vpn.CyberVpnService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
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

  @Test
  fun `hardwareId formats deterministically as HI-XXXX-XXXX`() {
    val id1 = HardwareIdProvider.formatHardwareIdFromSeed("device-seed-12345")
    val id2 = HardwareIdProvider.formatHardwareIdFromSeed("device-seed-12345")
    assertEquals(id1, id2)
    assertTrue(id1.matches(Regex("^HI-[0-9A-F]{4}-[0-9A-F]{4}$")))
  }

  @Test
  fun `vip vless encryption round-trip and validation checks work`() {
    val hwid = HardwareIdProvider.formatHardwareIdFromSeed("buyer-phone-01")
    val futureExpiry = 2_000_000_000_000L
    val payload =
      VipVlessPayload(
        name = "Hi",
        key = "vless://secret-key@vip.cyber.net:443#Hi",
        expiryTimestamp = futureExpiry,
        lockedHardwareId = hwid,
      )

    val encrypted = VipVlessCrypto.encryptPayload(payload)
    assertTrue(VipVlessCrypto.isEncryptedVipContent(encrypted))
    assertTrue(!encrypted.contains("secret-key"))

    val decrypted = VipVlessCrypto.decryptPayload(encrypted)
    assertTrue(decrypted is VipDecryptResult.Success)
    val recovered = (decrypted as VipDecryptResult.Success).payload
    assertEquals("Hi", recovered.name)
    assertEquals(payload.key, recovered.key)
    assertEquals(hwid, recovered.lockedHardwareId)

    // Matching HWID & future expiry -> valid
    assertNull(VipValidator.validatePayload(recovered, hwid, nowMs = 1_700_000_000_000L))

    // Wrong HWID -> Device Mismatch
    assertEquals(
      VipValidator.ERROR_DEVICE_MISMATCH,
      VipValidator.validatePayload(recovered, "HI-DEAD-BEEF", nowMs = 1_700_000_000_000L),
    )

    // Expired timestamp -> VIP File Expired
    assertEquals(
      VipValidator.ERROR_VIP_EXPIRED,
      VipValidator.validatePayload(recovered, hwid, nowMs = futureExpiry + 1000L),
    )

    // Blank lockedHardwareId -> works on any device
    val unlockedPayload = recovered.copy(lockedHardwareId = "")
    assertNull(VipValidator.validatePayload(unlockedPayload, "HI-ANY1-2345", nowMs = 1_700_000_000_000L))
  }

  @Test
  fun `hivpn token encryption round-trip and validation checks work`() {
    val hwid = HardwareIdProvider.formatHardwareIdFromSeed("buyer-phone-99")
    val futureExpiry = 2_000_000_000_000L
    val payload =
      VipVlessPayload(
        name = "SG-VIP",
        key = "vless://ultra-secret-uuid@sg.vipnode.net:443?security=tls#SG-VIP",
        expiryTimestamp = futureExpiry,
        lockedHardwareId = hwid,
      )

    val token = VipVlessCrypto.encryptToken(payload)
    assertTrue(token.startsWith(VipVlessCrypto.TOKEN_PREFIX))
    assertTrue(VipVlessCrypto.isEncryptedVipContent(token))
    assertTrue(!token.contains("ultra-secret-uuid"))

    val decrypted = VipVlessCrypto.decryptPayload(token)
    assertTrue(decrypted is VipDecryptResult.Success)
    val recovered = (decrypted as VipDecryptResult.Success).payload
    assertEquals("SG-VIP", recovered.name)
    assertEquals(payload.key, recovered.key)
    assertEquals(hwid, recovered.lockedHardwareId)

    assertNull(VipValidator.validatePayload(recovered, hwid, nowMs = 1_700_000_000_000L))
    assertEquals(
      VipValidator.ERROR_DEVICE_MISMATCH,
      VipValidator.validatePayload(recovered, "HI-9999-AAAA", nowMs = 1_700_000_000_000L),
    )
    assertEquals(
      VipValidator.ERROR_VIP_EXPIRED,
      VipValidator.validatePayload(recovered, hwid, nowMs = futureExpiry + 5000L),
    )
  }
}
