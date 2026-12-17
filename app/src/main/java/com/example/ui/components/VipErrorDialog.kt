package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.GppBad
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.CyberCard
import com.example.ui.theme.CyberRed
import com.example.ui.theme.CyberTextPrimary

@Composable
fun VipErrorDialog(
  message: String,
  onDismiss: () -> Unit,
) {
  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = CyberCard,
      border = BorderStroke(1.5.dp, CyberRed.copy(alpha = 0.85f)),
      modifier = Modifier.fillMaxWidth().testTag("vip_error_dialog"),
    ) {
      Column(modifier = Modifier.padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            contentAlignment = Alignment.Center,
            modifier =
              Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(CyberRed.copy(alpha = 0.18f)),
          ) {
            Icon(
              imageVector = Icons.Rounded.GppBad,
              contentDescription = null,
              tint = CyberRed,
              modifier = Modifier.size(24.dp),
            )
          }
          Spacer(modifier = Modifier.width(12.dp))
          Text(
            text = "VIP Access Blocked",
            color = CyberTextPrimary,
            style = MaterialTheme.typography.titleLarge,
          )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Surface(
          shape = RoundedCornerShape(12.dp),
          color = CyberRed.copy(alpha = 0.12f),
          border = BorderStroke(1.dp, CyberRed.copy(alpha = 0.35f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = message,
            color = CyberRed,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(14.dp).testTag("vip_error_message"),
          )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(
          horizontalArrangement = Arrangement.End,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Button(
            onClick = onDismiss,
            shape = RoundedCornerShape(12.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = CyberRed,
                contentColor = CyberTextPrimary,
              ),
            modifier = Modifier.testTag("vip_error_dismiss"),
          ) {
            Text("OK")
          }
        }
      }
    }
  }
}
