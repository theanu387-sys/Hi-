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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.CyberCard
import com.example.ui.theme.CyberCardBorder
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberNavy
import com.example.ui.theme.CyberNavyDeep
import com.example.ui.theme.CyberRed
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary

private const val ADMIN_PASSWORD = "HiInternetPAO28"

@Composable
fun AdminPasswordDialog(
  onDismiss: () -> Unit,
  onVerified: () -> Unit,
) {
  var password by remember { mutableStateOf("") }
  var passwordVisible by remember { mutableStateOf(false) }
  var showError by remember { mutableStateOf(false) }

  fun submit() {
    if (password == ADMIN_PASSWORD) {
      showError = false
      onVerified()
    } else {
      showError = true
    }
  }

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
            imageVector = Icons.Rounded.Lock,
            contentDescription = null,
            tint = CyberCyan,
            modifier = Modifier.size(22.dp),
          )
          Spacer(modifier = Modifier.width(10.dp))
          Text(
            text = "Admin Password",
            color = CyberTextPrimary,
            style = MaterialTheme.typography.titleLarge,
          )
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = "Enter the admin password to unlock custom configuration import.",
          color = CyberTextSecondary,
          style = MaterialTheme.typography.bodyMedium,
        )

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
          value = password,
          onValueChange = {
            password = it
            if (showError) showError = false
          },
          singleLine = true,
          isError = showError,
          label = { Text("Admin Password") },
          visualTransformation =
            if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
          keyboardOptions =
            KeyboardOptions(
              keyboardType = KeyboardType.Password,
              imeAction = ImeAction.Done,
            ),
          keyboardActions = KeyboardActions(onDone = { submit() }),
          trailingIcon = {
            IconButton(
              onClick = { passwordVisible = !passwordVisible },
              modifier = Modifier.testTag("toggle_password_visibility"),
            ) {
              Icon(
                imageVector =
                  if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                contentDescription = if (passwordVisible) "Hide password" else "Show password",
                tint = CyberTextSecondary,
              )
            }
          },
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
          modifier = Modifier.fillMaxWidth().testTag("admin_password_input"),
        )

        if (showError) {
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "Incorrect Password",
            color = CyberRed,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.testTag("admin_password_error"),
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
            onClick = { submit() },
            shape = RoundedCornerShape(12.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = CyberCyan,
                contentColor = CyberNavyDeep,
              ),
            modifier = Modifier.testTag("admin_password_submit"),
          ) {
            Text("Unlock")
          }
        }
      }
    }
  }
}
