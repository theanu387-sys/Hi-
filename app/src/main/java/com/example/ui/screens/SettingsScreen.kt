package com.example.ui.screens

import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AltRoute
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material.icons.rounded.WifiProtectedSetup
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.crypto.VipVlessCrypto
import com.example.model.VpnUiState
import com.example.ui.components.AdminPasswordDialog
import com.example.ui.components.CreateVipFileDialog
import com.example.ui.components.HardwareIdCard
import com.example.ui.components.PasteConfigDialog
import com.example.ui.components.VipErrorDialog
import com.example.ui.components.rememberConfigFilePickerLauncher
import com.example.ui.theme.CyberCard
import com.example.ui.theme.CyberCardBorder
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberNavy
import com.example.ui.theme.CyberNavyDeep
import com.example.ui.theme.CyberPillSurface
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary

private enum class ProtectedConfigAction {
  CREATE_VIP_FILE,
  PASTE_KEY,
  IMPORT_PLAIN_FILE,
}

@Composable
fun SettingsScreen(
  uiState: VpnUiState,
  onToggleKillSwitch: (Boolean) -> Unit,
  onToggleAutoConnect: (Boolean) -> Unit,
  onToggleDnsShield: (Boolean) -> Unit,
  onToggleSplitTunneling: (Boolean) -> Unit,
  onImportVipFile: (rawContent: String) -> Boolean,
  onImportCustomConfig: (name: String, configText: String) -> Boolean,
  onCopyVipKey: (
    configName: String,
    rawKey: String,
    expiryTimestamp: Long,
    lockedHardwareId: String,
  ) -> Unit,
  onShareVipKey: (
    configName: String,
    rawKey: String,
    expiryTimestamp: Long,
    lockedHardwareId: String,
  ) -> Unit,
  onExportVipFile: (
    configName: String,
    rawKey: String,
    expiryTimestamp: Long,
    lockedHardwareId: String,
  ) -> Unit,
  onShowMessage: (String) -> Unit,
  onNavigateBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onNavigateBack)

  val context = LocalContext.current
  var showPasteDialog by remember { mutableStateOf(false) }
  var showCreateVipDialog by remember { mutableStateOf(false) }
  var pendingProtectedAction by remember { mutableStateOf<ProtectedConfigAction?>(null) }
  var pendingPlainFile by remember { mutableStateOf<Pair<String, String>?>(null) }
  var clipboardErrorMessage by remember { mutableStateOf<String?>(null) }

  val filePickerLauncher =
    rememberConfigFilePickerLauncher(
      onConfigImported = { displayName, content ->
        val isVipFile =
          VipVlessCrypto.isEncryptedVipContent(content) ||
            displayName.endsWith(".vless", ignoreCase = true)
        if (isVipFile) {
          // Buyer .vless import requires NO password; validates HWID & expiry internally
          onImportVipFile(content)
        } else {
          // Unencrypted raw config files require Admin Password
          val cleanName = displayName.substringBeforeLast('.').ifBlank { "Imported Config" }
          pendingPlainFile = cleanName to content
          pendingProtectedAction = ProtectedConfigAction.IMPORT_PLAIN_FILE
        }
      },
      onImportError = onShowMessage,
    )

  if (pendingProtectedAction != null) {
    val targetAction = pendingProtectedAction
    AdminPasswordDialog(
      onDismiss = {
        pendingProtectedAction = null
        pendingPlainFile = null
      },
      onVerified = {
        pendingProtectedAction = null
        when (targetAction) {
          ProtectedConfigAction.CREATE_VIP_FILE -> showCreateVipDialog = true
          ProtectedConfigAction.PASTE_KEY -> showPasteDialog = true
          ProtectedConfigAction.IMPORT_PLAIN_FILE -> {
            val filePair = pendingPlainFile
            pendingPlainFile = null
            if (filePair != null) {
              onImportCustomConfig(filePair.first, filePair.second)
            }
          }
          null -> Unit
        }
      },
    )
  }

  if (showCreateVipDialog) {
    CreateVipFileDialog(
      currentHardwareId = uiState.hardwareId,
      onDismiss = { showCreateVipDialog = false },
      onCopyVipKey = { name, key, expiry, hwid ->
        showCreateVipDialog = false
        onCopyVipKey(name, key, expiry, hwid)
      },
      onShareVipKey = { name, key, expiry, hwid ->
        showCreateVipDialog = false
        onShareVipKey(name, key, expiry, hwid)
      },
      onExportVipFile = { name, key, expiry, hwid ->
        showCreateVipDialog = false
        onExportVipFile(name, key, expiry, hwid)
      },
    )
  }

  clipboardErrorMessage?.let { errorMsg ->
    VipErrorDialog(
      message = errorMsg,
      onDismiss = { clipboardErrorMessage = null },
    )
  }

  if (showPasteDialog) {
    PasteConfigDialog(
      onDismiss = { showPasteDialog = false },
      onSave = onImportCustomConfig,
    )
  }

  Box(
    contentAlignment = Alignment.TopCenter,
    modifier = modifier.fillMaxSize().background(CyberNavy),
  ) {
    Column(
      modifier =
        Modifier
          .widthIn(max = 600.dp)
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 14.dp),
    ) {
      Text(
        text = stringResource(R.string.settings_title),
        color = CyberTextPrimary,
        style = MaterialTheme.typography.headlineMedium,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = "Hardware ID, VIP configuration & defensive rules",
        color = CyberTextSecondary,
        style = MaterialTheme.typography.bodyMedium,
      )

      Spacer(modifier = Modifier.height(16.dp))

      // Your Hardware ID card at top of Settings
      HardwareIdCard(
        hardwareId = uiState.hardwareId,
        onCopied = onShowMessage,
      )

      Spacer(modifier = Modifier.height(22.dp))

      // CUSTOM CONFIGURATION SECTION
      Text(
        text = stringResource(R.string.custom_config_section),
        color = CyberCyan,
        style = MaterialTheme.typography.labelSmall,
      )
      Spacer(modifier = Modifier.height(10.dp))

      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        CustomConfigActionCard(
          icon = Icons.Rounded.ContentPaste,
          title = "Import from Clipboard",
          subtitle = "Auto-detect copied HiVPN:// VIP key from clipboard",
          onClick = {
            val clipboard =
              context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clipText =
              clipboard.primaryClip
                ?.takeIf { it.itemCount > 0 }
                ?.getItemAt(0)
                ?.coerceToText(context)
                ?.toString()
                ?.trim()
                .orEmpty()
            when {
              clipText.isEmpty() -> {
                clipboardErrorMessage =
                  "Clipboard is empty! Copy a HiVPN:// VIP key first."
              }
              !clipText.startsWith(VipVlessCrypto.TOKEN_PREFIX) -> {
                clipboardErrorMessage =
                  "Invalid Clipboard! No HiVPN:// VIP key found in clipboard."
              }
              else -> {
                onImportVipFile(clipText)
              }
            }
          },
          testTag = "import_from_clipboard_card",
        )
        CustomConfigActionCard(
          icon = Icons.Rounded.UploadFile,
          title = stringResource(R.string.import_config_file),
          subtitle = "Load .vless VIP file (no password) or admin config",
          onClick = { filePickerLauncher.launch(arrayOf("*/*")) },
          testTag = "import_config_file_card",
        )
        CustomConfigActionCard(
          icon = Icons.Rounded.AdminPanelSettings,
          title = "Admin: Create VIP Key / File",
          subtitle = "Generate HiVPN:// key or hardware-locked .vless file",
          onClick = { pendingProtectedAction = ProtectedConfigAction.CREATE_VIP_FILE },
          testTag = "admin_create_vip_card",
        )
        CustomConfigActionCard(
          icon = Icons.Rounded.VpnKey,
          title = stringResource(R.string.paste_config_key),
          subtitle = stringResource(R.string.paste_config_key_desc),
          onClick = { pendingProtectedAction = ProtectedConfigAction.PASTE_KEY },
          testTag = "paste_config_key_card",
        )
      }

      Spacer(modifier = Modifier.height(22.dp))

      // PROTECTION CONTROLS SECTION
      Text(
        text = "PROTECTION CONTROLS",
        color = CyberCyan,
        style = MaterialTheme.typography.labelSmall,
      )
      Spacer(modifier = Modifier.height(10.dp))

      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SettingToggleCard(
          icon = Icons.Rounded.Shield,
          title = "Internet Kill Switch",
          subtitle = "Block all traffic if encrypted tunnel drops",
          checked = uiState.killSwitchEnabled,
          onCheckedChange = onToggleKillSwitch,
          testTag = "switch_kill_switch",
        )
        SettingToggleCard(
          icon = Icons.Rounded.WifiProtectedSetup,
          title = "Auto-Connect on Wi-Fi",
          subtitle = "Engage VPN automatically on untrusted networks",
          checked = uiState.autoConnectUntrusted,
          onCheckedChange = onToggleAutoConnect,
          testTag = "switch_auto_connect",
        )
        SettingToggleCard(
          icon = Icons.Rounded.Dns,
          title = "DNS Leak & Tracker Shield",
          subtitle = "Route DNS over encrypted tunnel & block trackers",
          checked = uiState.dnsShieldEnabled,
          onCheckedChange = onToggleDnsShield,
          testTag = "switch_dns_shield",
        )
        SettingToggleCard(
          icon = Icons.Rounded.AltRoute,
          title = "Split Tunneling",
          subtitle = "Allow selected local LAN devices to bypass VPN",
          checked = uiState.splitTunnelingEnabled,
          onCheckedChange = onToggleSplitTunneling,
          testTag = "switch_split_tunneling",
        )
      }

      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}

@Composable
private fun CustomConfigActionCard(
  icon: ImageVector,
  title: String,
  subtitle: String,
  onClick: () -> Unit,
  testTag: String,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = CyberCard,
    border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.28f)),
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .clickable(onClick = onClick)
        .testTag(testTag),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = CyberCyan,
        modifier = Modifier.size(22.dp),
      )
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          color = CyberTextPrimary,
          style = MaterialTheme.typography.titleMedium,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = subtitle,
          color = CyberTextSecondary,
          style = MaterialTheme.typography.bodyMedium,
        )
      }
      Spacer(modifier = Modifier.width(8.dp))
      Icon(
        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
        contentDescription = null,
        tint = CyberTextSecondary,
        modifier = Modifier.size(22.dp),
      )
    }
  }
}

@Composable
private fun SettingToggleCard(
  icon: ImageVector,
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = CyberCard,
    border = BorderStroke(1.dp, CyberCardBorder),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (checked) CyberCyan else CyberTextSecondary,
        modifier = Modifier.size(22.dp),
      )
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          color = CyberTextPrimary,
          style = MaterialTheme.typography.titleMedium,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = subtitle,
          color = CyberTextSecondary,
          style = MaterialTheme.typography.bodyMedium,
        )
      }
      Spacer(modifier = Modifier.width(10.dp))
      Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        colors =
          SwitchDefaults.colors(
            checkedThumbColor = CyberNavyDeep,
            checkedTrackColor = CyberCyan,
            uncheckedThumbColor = CyberTextSecondary,
            uncheckedTrackColor = CyberPillSurface,
            uncheckedBorderColor = CyberCardBorder,
          ),
        modifier = Modifier.testTag(testTag),
      )
    }
  }
}
