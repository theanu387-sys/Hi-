package com.example.crypto

import android.annotation.SuppressLint
import android.content.Context
import android.provider.Settings
import java.security.MessageDigest
import java.util.Locale

object HardwareIdProvider {

  private const val SALT = "CYBERVPN_HWID_SALT_V1"

  @SuppressLint("HardwareIds")
  fun getOrCreateHardwareId(context: Context, fallbackSeed: String): String {
    val androidId =
      runCatching {
        Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
      }.getOrNull()?.trim().orEmpty()

    val rawSeed =
      if (androidId.isNotEmpty() && androidId != "9774d56d682e549c") {
        androidId
      } else {
        fallbackSeed
      }

    return formatHardwareIdFromSeed(rawSeed)
  }

  fun formatHardwareIdFromSeed(seed: String): String {
    val digest =
      MessageDigest.getInstance("SHA-256")
        .digest("$SALT:$seed".toByteArray(Charsets.UTF_8))
    val hex = digest.joinToString("") { "%02X".format(Locale.US, it) }
    val part1 = hex.substring(0, 4)
    val part2 = hex.substring(4, 8)
    return "HI-$part1-$part2"
  }
}
