package com.example.ui.components

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val AllowedExtensions = setOf("conf", "ovpn", "json", "txt")

@Composable
fun rememberConfigFilePickerLauncher(
  onConfigImported: (name: String, content: String) -> Unit,
  onImportError: (String) -> Unit,
): ManagedActivityResultLauncher<Array<String>, Uri?> {
  val context = LocalContext.current
  return rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument(),
  ) { uri ->
    if (uri == null) return@rememberLauncherForActivityResult
    runCatching {
      val displayName = resolveDisplayName(context, uri)
      val ext = displayName.substringAfterLast('.', "").lowercase()
      if (ext.isNotEmpty() && ext !in AllowedExtensions) {
        onImportError("Unsupported file .$ext (choose .conf, .ovpn, .json, or .txt)")
        return@rememberLauncherForActivityResult
      }
      val content =
        context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
          it.readText()
        }.orEmpty().trim()
      if (content.isEmpty()) {
        onImportError("Selected configuration file is empty")
        return@rememberLauncherForActivityResult
      }
      val cleanServerName = displayName.substringBeforeLast('.').ifBlank { "Imported Config" }
      onConfigImported(cleanServerName, content)
    }.onFailure {
      onImportError("Could not read selected file")
    }
  }
}

private fun resolveDisplayName(context: Context, uri: Uri): String {
  context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
    ?.use { cursor ->
      if (cursor.moveToFirst()) {
        val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (index >= 0) {
          val value = cursor.getString(index)
          if (!value.isNullOrBlank()) return value
        }
      }
    }
  return uri.lastPathSegment?.substringAfterLast('/') ?: "custom_config.conf"
}
