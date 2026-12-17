package com.example.network

import com.example.model.FlagCode
import com.example.model.RemoteServerDto
import com.example.model.ServerRegion
import com.example.model.VpnServer
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.util.Locale
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET

interface GitHubServerService {
  @GET("theanu387-sys/Hi-/refs/heads/main/Cyber.json")
  suspend fun fetchServers(): List<RemoteServerDto>
}

object GitHubServerApi {

  private const val BASE_URL = "https://raw.githubusercontent.com/"

  val moshi: Moshi by lazy {
    Moshi.Builder()
      .addLast(KotlinJsonAdapterFactory())
      .build()
  }

  private val okHttpClient: OkHttpClient by lazy {
    OkHttpClient.Builder()
      .connectTimeout(12, TimeUnit.SECONDS)
      .readTimeout(15, TimeUnit.SECONDS)
      .writeTimeout(12, TimeUnit.SECONDS)
      .build()
  }

  val service: GitHubServerService by lazy {
    Retrofit.Builder()
      .baseUrl(BASE_URL)
      .client(okHttpClient)
      .addConverterFactory(MoshiConverterFactory.create(moshi))
      .build()
      .create(GitHubServerService::class.java)
  }

  fun mapDtoToServer(dto: RemoteServerDto, index: Int): VpnServer? {
    val safeName = dto.name?.trim().orEmpty()
    val safeConfig = dto.config?.trim().orEmpty()
    if (safeName.isEmpty() && safeConfig.isEmpty()) return null

    val code = dto.countryCode?.trim()?.uppercase(Locale.US).orEmpty().ifEmpty { "SG" }
    val flagCode = mapCountryCodeToFlag(code)
    val region = mapRegion(dto.region, code)
    val ping = (dto.ping ?: 28).coerceIn(1, 999)
    val load = (dto.load ?: 25).coerceIn(1, 100)
    val (mapX, mapY) = coordinatesForCountry(code, region)
    val endpoint = extractEndpointFromConfig(safeConfig) ?: "node-${index + 1}.cybervpn.net"

    val estimatedDown = (52f - (ping * 0.18f) - (load * 0.08f)).coerceIn(18.0f, 68.0f)
    val estimatedUp = (estimatedDown * 0.42f).coerceIn(7.5f, 32.0f)

    return VpnServer(
      id = dto.id?.trim()?.takeIf { it.isNotEmpty() } ?: "gh-$code-$index",
      displayName = safeName.ifEmpty { "${countryDisplayName(code)} - Cyber Node" },
      country = countryDisplayName(code),
      city = safeName.substringBefore("-").trim().ifEmpty { countryDisplayName(code) },
      countryCode = code,
      latencyMs = ping,
      region = region,
      loadPercent = load,
      flagCode = flagCode,
      mapNormX = mapX,
      mapNormY = mapY,
      baseDownloadMbps = estimatedDown,
      baseUploadMbps = estimatedUp,
      endpointIp = endpoint,
      config = safeConfig,
      isCustom = false,
    )
  }

  fun mapCountryCodeToFlag(code: String): FlagCode {
    return when (code.uppercase(Locale.US)) {
      "SG" -> FlagCode.SG
      "JP" -> FlagCode.JP
      "DE" -> FlagCode.DE
      "GB", "UK" -> FlagCode.GB
      "US" -> FlagCode.US
      "AU" -> FlagCode.AU
      "NL" -> FlagCode.NL
      "CH" -> FlagCode.CH
      "FR" -> FlagCode.FR
      "CA" -> FlagCode.CA
      "IN" -> FlagCode.IN
      "KR" -> FlagCode.KR
      else -> FlagCode.OTHER
    }
  }

  private fun mapRegion(rawRegion: String?, code: String): ServerRegion {
    val norm = rawRegion?.trim()?.lowercase(Locale.US).orEmpty()
    return when {
      norm.contains("asia") || norm.contains("apac") || norm.contains("oceania") -> ServerRegion.ASIA
      norm.contains("euro") || norm == "eu" -> ServerRegion.EUROPE
      norm.contains("america") || norm == "us" || norm == "na" || norm == "sa" -> ServerRegion.AMERICAS
      code in setOf("SG", "JP", "AU", "IN", "KR", "HK", "TW") -> ServerRegion.ASIA
      code in setOf("DE", "GB", "UK", "NL", "CH", "FR", "SE", "FI", "PL", "IT") -> ServerRegion.EUROPE
      else -> ServerRegion.AMERICAS
    }
  }

  private fun coordinatesForCountry(code: String, region: ServerRegion): Pair<Float, Float> {
    return when (code.uppercase(Locale.US)) {
      "SG" -> 0.775f to 0.595f
      "JP" -> 0.855f to 0.395f
      "KR" -> 0.830f to 0.390f
      "IN" -> 0.695f to 0.485f
      "AU" -> 0.885f to 0.775f
      "DE" -> 0.525f to 0.315f
      "NL" -> 0.505f to 0.300f
      "CH" -> 0.515f to 0.345f
      "FR" -> 0.490f to 0.340f
      "GB", "UK" -> 0.475f to 0.305f
      "US" -> 0.275f to 0.375f
      "CA" -> 0.240f to 0.270f
      else -> when (region) {
        ServerRegion.ASIA -> 0.78f to 0.50f
        ServerRegion.EUROPE -> 0.52f to 0.32f
        ServerRegion.AMERICAS, ServerRegion.ALL -> 0.27f to 0.38f
      }
    }
  }

  private fun countryDisplayName(code: String): String {
    return when (code.uppercase(Locale.US)) {
      "SG" -> "Singapore"
      "JP" -> "Japan"
      "DE" -> "Germany"
      "GB", "UK" -> "United Kingdom"
      "US" -> "United States"
      "AU" -> "Australia"
      "NL" -> "Netherlands"
      "CH" -> "Switzerland"
      "FR" -> "France"
      "CA" -> "Canada"
      "IN" -> "India"
      "KR" -> "South Korea"
      else -> code.uppercase(Locale.US)
    }
  }

  fun extractEndpointFromConfig(config: String): String? {
    if (config.isBlank()) return null
    val wgEndpoint = Regex("""(?im)^\s*Endpoint\s*=\s*([^\s:#]+)(?::\d+)?""").find(config)
    if (wgEndpoint != null) return wgEndpoint.groupValues[1]

    val ovpnRemote = Regex("""(?im)^\s*remote\s+([^\s]+)(?:\s+\d+)?""").find(config)
    if (ovpnRemote != null) return ovpnRemote.groupValues[1]

    val uriHost = Regex("""(?:vless|vmess|trojan|ss)://[^@]*@([^:/?#]+)(?::\d+)?""").find(config)
    if (uriHost != null) return uriHost.groupValues[1]

    return null
  }
}
