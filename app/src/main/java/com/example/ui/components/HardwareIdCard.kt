package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Fingerprint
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CyberCard
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberPillSurface
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import com.example.ui.theme.MonoTelemetryStyle

@Composable
fun HardwareIdCard(
  hardwareId: String,
  onCopied: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val displayId = hardwareId.ifBlank { "HI-0000-0000" }

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = CyberCard,
    border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.34f)),
    modifier = modifier.fillMaxWidth().testTag("hardware_id_card"),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
      Box(
        contentAlignment = Alignment.Center,
        modifier =
          Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(CyberCyan.copy(alpha = 0.14f)),
      ) {
        Icon(
          imageVector = Icons.Rounded.Fingerprint,
          contentDescription = "Hardware ID",
          tint = CyberCyan,
          modifier = Modifier.size(24.dp),
        )
      }

      Spacer(modifier = Modifier.width(12.dp))

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "Your Hardware ID",
          color = CyberTextSecondary,
          style = MaterialTheme.typography.labelMedium,
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
          text = displayId,
          color = CyberTextPrimary,
          style = MonoTelemetryStyle.copy(fontSize = 17.sp, letterSpacing = 0.8.sp),
          modifier = Modifier.testTag("hardware_id_value"),
        )
      }

      Spacer(modifier = Modifier.width(8.dp))

      OutlinedButton(
        onClick = {
          val clipboard =
            context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
          clipboard?.setPrimaryClip(ClipData.newPlainText("CyberVPN Hardware ID", displayId))
          onCopied("Copied Hardware ID: $displayId")
        },
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.55f)),
        colors =
          ButtonDefaults.outlinedButtonColors(
            containerColor = CyberPillSurface,
            contentColor = CyberCyan,
          ),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        modifier = Modifier.testTag("copy_hardware_id_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.ContentCopy,
          contentDescription = null,
          modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = "Copy ID",
          style = MaterialTheme.typography.labelMedium,
        )
      }
    }
  }
}
