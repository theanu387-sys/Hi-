package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.VpnUiState
import com.example.ui.components.HardwareIdCard
import com.example.ui.theme.CyberCard
import com.example.ui.theme.CyberCardBorder
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberDisconnected
import com.example.ui.theme.CyberGreen
import com.example.ui.theme.CyberNavy
import com.example.ui.theme.CyberPillSurface
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import com.example.ui.theme.MonoBadgeStyle
import com.example.ui.theme.MonoTelemetryStyle
import java.util.Locale

@Composable
fun AccountScreen(
  uiState: VpnUiState,
  onResetSessionStats: () -> Unit,
  onShowMessage: (String) -> Unit,
  onNavigateBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onNavigateBack)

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
        text = stringResource(R.string.account_title),
        color = CyberTextPrimary,
        style = MaterialTheme.typography.headlineMedium,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = "Device Hardware ID & session diagnostics",
        color = CyberTextSecondary,
        style = MaterialTheme.typography.bodyMedium,
      )

      Spacer(modifier = Modifier.height(18.dp))

      HardwareIdCard(
        hardwareId = uiState.hardwareId,
        onCopied = onShowMessage,
      )

      Spacer(modifier = Modifier.height(16.dp))

      // Tunnel Identity Card
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = CyberCard,
        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.30f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(18.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              contentAlignment = Alignment.Center,
              modifier =
                Modifier
                  .size(48.dp)
                  .clip(CircleShape)
                  .background(CyberCyan.copy(alpha = 0.14f)),
            ) {
              Icon(
                imageVector = Icons.Rounded.VerifiedUser,
                contentDescription = null,
                tint = CyberCyan,
                modifier = Modifier.size(26.dp),
              )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "CyberVPN Local Node",
                color = CyberTextPrimary,
                style = MaterialTheme.typography.titleMedium,
              )
              Spacer(modifier = Modifier.height(3.dp))
              Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                  modifier =
                    Modifier
                      .size(8.dp)
                      .clip(CircleShape)
                      .background(if (uiState.isConnected) CyberGreen else CyberDisconnected)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text =
                    if (uiState.isConnected) "Encrypted Tunnel Active"
                    else "Standby • Ready",
                  color = CyberTextSecondary,
                  style = MaterialTheme.typography.bodyMedium,
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(16.dp))

          DiagnosticRow(
            icon = Icons.Rounded.Security,
            label = "Virtual Endpoint",
            value =
              when {
                !uiState.isConnected -> "Disconnected"
                uiState.selectedServer.isCustom -> "••••• (Protected)"
                else -> uiState.selectedServer.endpointIp
              },
          )
          Spacer(modifier = Modifier.height(10.dp))
          DiagnosticRow(
            icon = Icons.Rounded.Key,
            label = "Key Fingerprint",
            value = "WG-7F9A:C204:88E1",
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Session Traffic Summary
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = CyberCard,
        border = BorderStroke(1.dp, CyberCardBorder),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(18.dp)) {
          Text(
            text = "SESSION TRAFFIC",
            color = CyberCyan,
            style = MaterialTheme.typography.labelSmall,
          )
          Spacer(modifier = Modifier.height(14.dp))
          Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = CyberPillSurface,
              modifier = Modifier.weight(1f),
            ) {
              Column(modifier = Modifier.padding(14.dp)) {
                Text(
                  text = "RECEIVED",
                  color = CyberTextSecondary,
                  style = MaterialTheme.typography.labelSmall,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = formatMegabytes(uiState.sessionDownloadedMb),
                  color = CyberTextPrimary,
                  style = MonoTelemetryStyle,
                )
              }
            }
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = CyberPillSurface,
              modifier = Modifier.weight(1f),
            ) {
              Column(modifier = Modifier.padding(14.dp)) {
                Text(
                  text = "TRANSMITTED",
                  color = CyberTextSecondary,
                  style = MaterialTheme.typography.labelSmall,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = formatMegabytes(uiState.sessionUploadedMb),
                  color = CyberTextPrimary,
                  style = MonoTelemetryStyle,
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          OutlinedButton(
            onClick = onResetSessionStats,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, CyberCardBorder),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberCyan),
            modifier = Modifier.fillMaxWidth().testTag("reset_stats_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Refresh,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Reset Session Counters")
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}

@Composable
private fun DiagnosticRow(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  value: String,
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = CyberPillSurface,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = CyberCyan,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(10.dp))
      Text(
        text = label,
        color = CyberTextSecondary,
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.weight(1f),
      )
      Text(
        text = value,
        color = CyberTextPrimary,
        style = MonoBadgeStyle,
      )
    }
  }
}

private fun formatMegabytes(mb: Float): String {
  return if (mb >= 1024f) {
    String.format(Locale.US, "%.2f GB", mb / 1024f)
  } else {
    String.format(Locale.US, "%.1f MB", mb)
  }
}
