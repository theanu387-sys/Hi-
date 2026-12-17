package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.CyberCard
import com.example.ui.theme.CyberCardBorder
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberNavy
import com.example.ui.theme.CyberNavyDeep
import com.example.ui.theme.CyberRed
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun PasteConfigDialog(
  onDismiss: () -> Unit,
  onSave: (serverName: String, configText: String) -> Boolean,
  onPickFileClick: (() -> Unit)? = null,
) {
  var serverName by remember { mutableStateOf("") }
  var configText by remember { mutableStateOf("") }
  var showError by remember { mutableStateOf(false) }

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = CyberCard,
      border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.35f)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Rounded.VpnKey,
            contentDescription = null,
            tint = CyberCyan,
            modifier = Modifier.size(22.dp),
          )
          Spacer(modifier = Modifier.width(10.dp))
          Text(
            text = "Paste Config / Key",
            color = CyberTextPrimary,
            style = MaterialTheme.typography.titleLarge,
          )
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = "Paste a WireGuard config, OpenVPN profile, or VMess/VLESS link.",
          color = CyberTextSecondary,
          style = MaterialTheme.typography.bodyMedium,
        )

        if (onPickFileClick != null) {
          Spacer(modifier = Modifier.height(12.dp))
          OutlinedButton(
            onClick = {
              onDismiss()
              onPickFileClick()
            },
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.4f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberCyan),
            modifier = Modifier.fillMaxWidth().testTag("dialog_import_file_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.UploadFile,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Or Import .conf / .ovpn / .json File")
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
          value = serverName,
          onValueChange = { serverName = it },
          singleLine = true,
          label = { Text("Server Name") },
          placeholder = { Text("e.g. My Singapore WireGuard") },
          shape = RoundedCornerShape(12.dp),
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedBorderColor = CyberCyan,
              unfocusedBorderColor = CyberCardBorder,
              focusedContainerColor = CyberNavy,
              unfocusedContainerColor = CyberNavy,
              focusedTextColor = CyberTextPrimary,
              unfocusedTextColor = CyberTextPrimary,
              focusedLabelColor = CyberCyan,
              unfocusedLabelColor = CyberTextSecondary,
              cursorColor = CyberCyan,
            ),
          modifier = Modifier.fillMaxWidth().testTag("paste_server_name_input"),
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
          value = configText,
          onValueChange = {
            configText = it
            if (showError && it.isNotBlank()) showError = false
          },
          minLines = 5,
          maxLines = 8,
          isError = showError,
          label = { Text("Config / Key") },
          placeholder = { Text("[Interface]\nPrivateKey = ...\n[Peer]\nEndpoint = ...") },
          textStyle =
            MaterialTheme.typography.bodyMedium.copy(
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 12.sp,
            ),
          shape = RoundedCornerShape(12.dp),
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedBorderColor = CyberCyan,
              unfocusedBorderColor = CyberCardBorder,
              errorBorderColor = CyberRed,
              focusedContainerColor = CyberNavy,
              unfocusedContainerColor = CyberNavy,
              focusedTextColor = CyberTextPrimary,
              unfocusedTextColor = CyberTextPrimary,
              focusedLabelColor = CyberCyan,
              unfocusedLabelColor = CyberTextSecondary,
              cursorColor = CyberCyan,
            ),
          modifier = Modifier.fillMaxWidth().testTag("paste_config_body_input"),
        )

        if (showError) {
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "Please paste a valid configuration or key.",
            color = CyberRed,
            style = MaterialTheme.typography.labelMedium,
          )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(
          horizontalArrangement = Arrangement.End,
          modifier = Modifier.fillMaxWidth(),
        ) {
          TextButton(
            onClick = onDismiss,
            colors = ButtonDefaults.textButtonColors(contentColor = CyberTextSecondary),
          ) {
            Text("Cancel")
          }
          Spacer(modifier = Modifier.width(8.dp))
          Button(
            onClick = {
              if (configText.isBlank()) {
                showError = true
              } else if (onSave(serverName, configText)) {
                onDismiss()
              }
            },
            shape = RoundedCornerShape(12.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = CyberCyan,
                contentColor = CyberNavyDeep,
              ),
            modifier = Modifier.testTag("paste_config_save_button"),
          ) {
            Text("Save Server")
          }
        }
      }
    }
  }
}
