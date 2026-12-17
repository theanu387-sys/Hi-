package com.example.crypto

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.File
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

data class VipVlessPayload(
  val name: String,
  val key: String,
  val expiryTimestamp: Long,
  val lockedHardwareId: String = "",
)

sealed interface VipDecryptResult {
  data class Success(val payload: VipVlessPayload) : VipDecryptResult
  data class Failure(val reason: String) : VipDecryptResult
}

@OptIn(ExperimentalEncodingApi::class)
object VipVlessCrypto {

  const val TOKEN_PREFIX = "HiVPN://"
  private const val ENVELOPE_PREFIX = "CYBERVIP1:"
  private const val AES_TRANSFORMATION = "AES/GCM/NoPadding"
  private const val GCM_TAG_BITS = 128
  private const val IV_LENGTH_BYTES = 12

  // 256-bit key derived deterministically via SHA-256 for portable cross-device VIP keys & files
  private const val MASTER_KEY_MATERIAL = "CyberVPN_PAO28_AES256_VIP_VLESS_KEY_V1"

  private val moshi: Moshi by lazy {
    Moshi.Builder()
      .addLast(KotlinJsonAdapterFactory())
      .build()
  }

  private val payloadAdapter by lazy {
    moshi.adapter(VipVlessPayload::class.java)
  }

  private fun deriveAes256Key(): SecretKeySpec {
    val hash =
      MessageDigest.getInstance("SHA-256")
        .digest(MASTER_KEY_MATERIAL.toByteArray(Charsets.UTF_8))
    return SecretKeySpec(hash, "AES")
  }

  fun isEncryptedVipContent(raw: String): Boolean {
    val trimmed = raw.trim()
    return trimmed.startsWith(TOKEN_PREFIX) || trimmed.startsWith(ENVELOPE_PREFIX)
  }

  fun encryptToken(payload: VipVlessPayload): String {
    val encoded = encryptToBase64(payload, urlSafe = true)
    return "$TOKEN_PREFIX$encoded"
  }

  fun encryptPayload(payload: VipVlessPayload): String {
    val encoded = encryptToBase64(payload, urlSafe = false)
    return "$ENVELOPE_PREFIX$encoded"
  }

  private fun encryptToBase64(payload: VipVlessPayload, urlSafe: Boolean): String {
    val cleanPayload =
      payload.copy(
        name = payload.name.trim(),
        key = payload.key.trim(),
        lockedHardwareId = payload.lockedHardwareId.trim().uppercase(),
      )
    val jsonBytes = payloadAdapter.toJson(cleanPayload).toByteArray(Charsets.UTF_8)

    val iv = ByteArray(IV_LENGTH_BYTES).also { SecureRandom().nextBytes(it) }
    val cipher = Cipher.getInstance(AES_TRANSFORMATION)
    cipher.init(Cipher.ENCRYPT_MODE, deriveAes256Key(), GCMParameterSpec(GCM_TAG_BITS, iv))
    val encryptedBytes = cipher.doFinal(jsonBytes)

    val combined = ByteArray(iv.size + encryptedBytes.size)
    System.arraycopy(iv, 0, combined, 0, iv.size)
    System.arraycopy(encryptedBytes, 0, combined, iv.size, encryptedBytes.size)

    return if (urlSafe) Base64.UrlSafe.encode(combined) else Base64.encode(combined)
  }

  fun decryptPayload(rawContent: String): VipDecryptResult {
    val trimmed = rawContent.trim()
    val (base64Body, isUrlSafe) =
      when {
        trimmed.startsWith(TOKEN_PREFIX) ->
          trimmed.removePrefix(TOKEN_PREFIX).trim() to true
        trimmed.startsWith(ENVELOPE_PREFIX) ->
          trimmed.removePrefix(ENVELOPE_PREFIX).trim() to false
        else ->
          return VipDecryptResult.Failure("Invalid VIP Key! Unrecognized HiVPN:// or .vless format.")
      }

    return runCatching {
      val combined =
        if (isUrlSafe) {
          runCatching { Base64.UrlSafe.decode(base64Body) }
            .getOrElse { Base64.decode(base64Body) }
        } else {
          Base64.decode(base64Body)
        }
      if (combined.size <= IV_LENGTH_BYTES) {
        return VipDecryptResult.Failure("Invalid VIP Key! Corrupted payload.")
      }

      val iv = combined.copyOfRange(0, IV_LENGTH_BYTES)
      val cipherBytes = combined.copyOfRange(IV_LENGTH_BYTES, combined.size)

      val cipher = Cipher.getInstance(AES_TRANSFORMATION)
      cipher.init(Cipher.DECRYPT_MODE, deriveAes256Key(), GCMParameterSpec(GCM_TAG_BITS, iv))
      val plainBytes = cipher.doFinal(cipherBytes)
      val json = String(plainBytes, Charsets.UTF_8)
      val payload = payloadAdapter.fromJson(json)
        ?: return VipDecryptResult.Failure("Invalid VIP Key! Missing configuration fields.")

      if (payload.name.isBlank() || payload.key.isBlank()) {
        return VipDecryptResult.Failure("Invalid VIP Key! Empty server name or key.")
      }
      VipDecryptResult.Success(payload)
    }.getOrElse {
      VipDecryptResult.Failure("Invalid VIP Key! Decryption failed.")
    }
  }

  fun writeExportFile(cacheDir: File, configName: String, encryptedContent: String): File {
    val safeFileName =
      configName.trim()
        .replace(Regex("[^A-Za-z0-9._-]"), "_")
        .ifBlank { "CyberVIP" }
        .removeSuffix(".vless") + ".vless"

    val exportDir = File(cacheDir, "vip_exports").apply { mkdirs() }
    val outFile = File(exportDir, safeFileName)
    outFile.writeText(encryptedContent, Charsets.UTF_8)
    return outFile
  }
}
