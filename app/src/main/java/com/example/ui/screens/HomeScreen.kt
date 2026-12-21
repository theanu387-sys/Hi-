package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.VpnServer
import com.example.model.VpnUiState
import com.example.ui.components.CyberPowerButton
import com.example.ui.components.CyberWorldMap
import com.example.ui.components.ServerFlagIcon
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
import com.example.ui.theme.SpaceGroteskFontFamily
import java.util.Locale

@Composable
fun HomeScreen(
  uiState: VpnUiState,
  onToggleConnection: () -> Unit,
  onOpenServers: () -> Unit,
  onOpenSettings: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BoxWithConstraints(
    modifier = modifier.fillMaxSize()
  ) {
    val isCompactHeight = maxHeight < 660.dp
    val powerDiameter = if (isCompactHeight) 176.dp else 206.dp

    // Glowing cyan dotted digital world map in the upper-middle background
    CyberWorldMap(
      isConnected = uiState.isConnected,
      nodeNormX = uiState.selectedServer.mapNormX,
      nodeNormY = uiState.selectedServer.mapNormY,
      modifier =
        Modifier
          .fillMaxWidth()
          .height(if (isCompactHeight) 240.dp else 310.dp)
          .padding(top = 56.dp)
          .align(Alignment.TopCenter),
    )

    // Subtle dark vignette at bottom to keep cards ultra-legible while showing shooting stars
    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .background(
            Brush.verticalGradient(
              colors =
                listOf(
                  Color.Transparent,
                  Color.Transparent,
                  CyberNavy.copy(alpha = 0.25f),
                  CyberNavy.copy(alpha = 0.55f),
                )
            )
          )
    )

    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier =
        Modifier
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
      ) {
        // Top Header
        HomeTopHeader(
          isConnected = uiState.isConnected,
          onOpenSettings = onOpenSettings,
        )

        Spacer(modifier = Modifier.height(if (isCompactHeight) 16.dp else 28.dp))

        // Center Power Button
        CyberPowerButton(
          isConnected = uiState.isConnected,
          onClick = onToggleConnection,
          diameter = powerDiameter,
        )

        Spacer(modifier = Modifier.height(if (isCompactHeight) 12.dp else 18.dp))

        // Timer Badge
        TimerStatusBadge(
          isConnected = uiState.isConnected,
          elapsedSeconds = uiState.elapsedSeconds,
        )

        Spacer(modifier = Modifier.height(if (isCompactHeight) 18.dp else 28.dp))

        // Server Card
        ActiveServerCard(
          server = uiState.selectedServer,
          onClick = onOpenServers,
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Two Equal Side-by-Side Speed Cards
        Row(
          horizontalArrangement = Arrangement.spacedBy(14.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          SpeedTelemetryCard(
            icon = Icons.Rounded.ArrowDownward,
            label = stringResource(R.string.label_download),
            speedMbps = uiState.downloadMbps,
            isConnected = uiState.isConnected,
            contentDesc = stringResource(R.string.cd_download_speed),
            modifier = Modifier.weight(1f).testTag("download_speed_card"),
          )
          SpeedTelemetryCard(
            icon = Icons.Rounded.ArrowUpward,
            label = stringResource(R.string.label_upload),
            speedMbps = uiState.uploadMbps,
            isConnected = uiState.isConnected,
            contentDesc = stringResource(R.string.cd_upload_speed),
            modifier = Modifier.weight(1f).testTag("upload_speed_card"),
          )
        }

        Spacer(modifier = Modifier.height(12.dp))
      }
    }
  }
}

@Composable
private fun HomeTopHeader(
  isConnected: Boolean,
  onOpenSettings: () -> Unit,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
    modifier = Modifier.fillMaxWidth(),
  ) {
    // Left: Cyan shield icon + bold white "VPN"
    Row(verticalAlignment = Alignment.CenterVertically) {
      Icon(
        imageVector = Icons.Filled.Shield,
        contentDescription = stringResource(R.string.cd_vpn_shield),
        tint = CyberCyan,
        modifier = Modifier.size(28.dp),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = stringResource(R.string.brand_vpn),
        color = CyberTextPrimary,
        fontFamily = SpaceGroteskFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        letterSpacing = 1.2.sp,
      )
    }

    // Right: Dark pill badge ("Secure Connection") + thin outline settings gear icon
    Row(verticalAlignment = Alignment.CenterVertically) {
      Surface(
        shape = RoundedCornerShape(50),
        color = CyberPillSurface,
        border =
          BorderStroke(
            width = 1.dp,
            color = if (isConnected) CyberCyan.copy(alpha = 0.28f) else CyberCardBorder,
          ),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
        ) {
          Box(
            modifier =
              Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(if (isConnected) CyberGreen else CyberDisconnected)
          )
          Spacer(modifier = Modifier.width(7.dp))
          Text(
            text =
              if (isConnected) stringResource(R.string.status_secure_connection)
              else stringResource(R.string.status_disconnected_badge),
            color = if (isConnected) CyberTextPrimary else CyberTextSecondary,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      Spacer(modifier = Modifier.width(4.dp))

      IconButton(
        onClick = onOpenSettings,
        modifier = Modifier.testTag("header_settings_button"),
      ) {
        Icon(
          imageVector = Icons.Outlined.Settings,
          contentDescription = stringResource(R.string.cd_settings_icon),
          tint = CyberTextSecondary,
          modifier = Modifier.size(24.dp),
        )
      }
    }
  }
}

@Composable
private fun TimerStatusBadge(
  isConnected: Boolean,
  elapsedSeconds: Long,
) {
  val formattedTime = formatDuration(elapsedSeconds)
  val prefix =
    if (isConnected) stringResource(R.string.timer_prefix_secured)
    else stringResource(R.string.timer_prefix_paused)

  Surface(
    shape = RoundedCornerShape(50),
    color = CyberCard,
    border =
      BorderStroke(
        width = 1.dp,
        color = if (isConnected) CyberCyan.copy(alpha = 0.30f) else CyberCardBorder,
      ),
    modifier = Modifier.testTag("timer_badge"),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
    ) {
      Box(
        modifier =
          Modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(if (isConnected) CyberGreen else CyberDisconnected)
      )
      Spacer(modifier = Modifier.width(9.dp))
      Text(
        text = "$prefix • $formattedTime",
        color = if (isConnected) CyberTextPrimary else CyberTextSecondary,
        style = MonoBadgeStyle,
      )
    }
  }
}

@Composable
private fun ActiveServerCard(
  server: VpnServer,
  onClick: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = CyberCard,
    border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.32f)),
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(18.dp))
        .clickable(onClick = onClick)
        .testTag("server_card"),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
    ) {
      ServerFlagIcon(
        flagCode = server.flagCode,
        countryCode = server.countryCode,
        isCustom = server.isCustom,
        size = 38.dp,
      )

      Spacer(modifier = Modifier.width(14.dp))

      Column(modifier = Modifier.weight(1f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = server.displayName,
            color = CyberTextPrimary,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
          )
          if (server.isCustom) {
            Spacer(modifier = Modifier.width(8.dp))
            val badgeLabel =
              when {
                server.isVip && server.lockedHardwareId.isNotBlank() -> "VIP • Device Locked"
                server.isVip -> "VIP"
                else -> stringResource(R.string.custom_badge)
              }
            Surface(
              shape = RoundedCornerShape(6.dp),
              color = CyberCyan.copy(alpha = 0.16f),
            ) {
              Text(
                text = badgeLabel,
                color = CyberCyan,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
              )
            }
          }
        }
        Spacer(modifier = Modifier.height(3.dp))
        val subText =
          when {
            server.isVip && server.expiryTimestamp > 0L -> {
              val remDays =
                ((server.expiryTimestamp - System.currentTimeMillis()).coerceAtLeast(0L) /
                    86_400_000L)
                  .toInt()
              if (System.currentTimeMillis() > server.expiryTimestamp) "Expired • ${server.latencyMs} ms"
              else "${remDays}d left • ${server.latencyMs} ms"
            }
            server.isCustom -> "Protected Profile • ${server.latencyMs} ms"
            else -> "${server.latencyMs} ms"
          }
        Text(
          text = subText,
          color = CyberCyan,
          style = MonoBadgeStyle.copy(fontSize = 13.sp, letterSpacing = 0.3.sp),
        )
      }

      Icon(
        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
        contentDescription = stringResource(R.string.cd_server_select),
        tint = CyberTextSecondary,
        modifier = Modifier.size(24.dp),
      )
    }
  }
}

@Composable
private fun SpeedTelemetryCard(
  icon: ImageVector,
  label: String,
  speedMbps: Float,
  isConnected: Boolean,
  contentDesc: String,
  modifier: Modifier = Modifier,
) {
  val formattedSpeed =
    String.format(Locale.US, "%.1f %s", speedMbps, stringResource(R.string.unit_mbps))

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = CyberCard,
    border = BorderStroke(1.dp, CyberCardBorder),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = icon,
          contentDescription = contentDesc,
          tint = CyberCyan,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = label,
          color = CyberTextSecondary,
          style = MaterialTheme.typography.labelSmall,
        )
      }
      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text = formattedSpeed,
        color = if (isConnected) CyberTextPrimary else CyberTextSecondary,
        style = MonoTelemetryStyle.copy(fontSize = 19.sp),
        maxLines = 1,
      )
    }
  }
}

fun formatDuration(totalSeconds: Long): String {
  val hours = totalSeconds / 3600L
  val minutes = (totalSeconds % 3600L) / 60L
  val seconds = totalSeconds % 60L
  return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
}
