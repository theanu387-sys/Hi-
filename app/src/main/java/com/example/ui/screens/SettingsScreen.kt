package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.AltRoute
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Lock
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.VpnProtocol
import com.example.model.VpnUiState
import com.example.ui.components.PasteConfigDialog
import com.example.ui.components.rememberConfigFilePickerLauncher
import com.example.ui.theme.CyberCard
import com.example.ui.theme.CyberCardBorder
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberNavy
import com.example.ui.theme.CyberNavyDeep
import com.example.ui.theme.CyberPillSurface
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary

@Composable
fun SettingsScreen(
  uiState: VpnUiState,
  onSelectProtocol: (VpnProtocol) -> Unit,
  onToggleKillSwitch: (Boolean) -> Unit,
  onToggleAutoConnect: (Boolean) -> Unit,
  onToggleDnsShield: (Boolean) -> Unit,
  onToggleSplitTunneling: (Boolean) -> Unit,
  onImportCustomConfig: (name: String, configText: String) -> Boolean,
  onImportError: (String) -> Unit,
  onNavigateBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onNavigateBack)

  var showPasteDialog by remember { mutableStateOf(false) }

  val filePickerLauncher =
    rememberConfigFilePickerLauncher(
      onConfigImported = { name, content ->
        onImportCustomConfig(name, content)
      },
      onImportError = onImportError,
    )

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
        text = "Encryption protocol, custom configs & defensive rules",
        color = CyberTextSecondary,
        style = MaterialTheme.typography.bodyMedium,
      )

      Spacer(modifier = Modifier.height(20.dp))

      // CUSTOM CONFIGURATION SECTION
      Text(
        text = stringResource(R.string.custom_config_section),
        color = CyberCyan,
        style = MaterialTheme.typography.labelSmall,
      )
      Spacer(modifier = Modifier.height(10.dp))

      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        CustomConfigActionCard(
          icon = Icons.Rounded.UploadFile,
          title = stringResource(R.string.import_config_file),
          subtitle = stringResource(R.string.import_config_file_desc),
          onClick = { filePickerLauncher.launch(arrayOf("*/*")) },
          testTag = "import_config_file_card",
        )
        CustomConfigActionCard(
          icon = Icons.Rounded.VpnKey,
          title = stringResource(R.string.paste_config_key),
          subtitle = stringResource(R.string.paste_config_key_desc),
          onClick = { showPasteDialog = true },
          testTag = "paste_config_key_card",
        )
      }

      Spacer(modifier = Modifier.height(22.dp))

      Text(
        text = "TUNNEL PROTOCOL",
        color = CyberCyan,
        style = MaterialTheme.typography.labelSmall,
      )
      Spacer(modifier = Modifier.height(10.dp))

      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        VpnProtocol.entries.forEach { protocol ->
          val selected = uiState.protocol == protocol
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = CyberCard,
            border =
              BorderStroke(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) CyberCyan else CyberCardBorder,
              ),
            modifier =
              Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable { onSelectProtocol(protocol) }
                .testTag("protocol_option_${protocol.name.lowercase()}"),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = if (selected) CyberCyan else CyberTextSecondary,
                modifier = Modifier.size(22.dp),
              )
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Text(
                    text = protocol.title,
                    color = CyberTextPrimary,
                    style = MaterialTheme.typography.titleMedium,
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Surface(
                    shape = RoundedCornerShape(6.dp),
                    color =
                      if (selected) CyberCyan.copy(alpha = 0.16f) else CyberPillSurface,
                  ) {
                    Text(
                      text = protocol.badge,
                      color = if (selected) CyberCyan else CyberTextSecondary,
                      style = MaterialTheme.typography.labelSmall,
                      modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                  }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                  text = protocol.subtitle,
                  color = CyberTextSecondary,
                  style = MaterialTheme.typography.bodyMedium,
                )
              }
              if (selected) {
                Icon(
                  imageVector = Icons.Rounded.CheckCircle,
                  contentDescription = "Active protocol",
                  tint = CyberCyan,
                  modifier = Modifier.size(20.dp),
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(22.dp))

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
