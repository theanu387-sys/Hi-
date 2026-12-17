package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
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
import com.example.ui.theme.CyberPillSurface
import com.example.ui.theme.CyberRed
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import com.example.ui.theme.JetBrainsMonoFontFamily
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

private enum class ExpiryPreset(val label: String, val days: Int?) {
  DAYS_7("7 Days", 7),
  DAYS_15("15 Days", 15),
  DAYS_30("30 Days", 30),
  CUSTOM("Custom Date", null),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateVipFileDialog(
  currentHardwareId: String,
  onDismiss: () -> Unit,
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
) {
  var configName by remember { mutableStateOf("") }
  var rawKey by remember { mutableStateOf("") }
  var lockedHardwareId by remember { mutableStateOf("") }
  var selectedPreset by remember { mutableStateOf(ExpiryPreset.DAYS_30) }
  var expiryTimestamp by remember {
    mutableLongStateOf(System.currentTimeMillis() + TimeUnit.DAYS.toMillis(30))
  }
  var showDatePicker by remember { mutableStateOf(false) }
  var errorText by remember { mutableStateOf<String?>(null) }

  fun validateInputs(): Boolean {
    return when {
      configName.isBlank() -> {
        errorText = "Please enter a Server / Config Name."
        false
      }
      rawKey.isBlank() -> {
        errorText = "Please paste a V2Ray / VLESS / VMess / Trojan key."
        false
      }
      else -> true
    }
  }

  if (showDatePicker) {
    val todayUtcStart = remember {
      val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
      cal.set(Calendar.HOUR_OF_DAY, 0)
      cal.set(Calendar.MINUTE, 0)
      cal.set(Calendar.SECOND, 0)
      cal.set(Calendar.MILLISECOND, 0)
      cal.timeInMillis
    }
    val datePickerState =
      rememberDatePickerState(
        initialSelectedDateMillis = expiryTimestamp,
        selectableDates =
          object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
              return utcTimeMillis >= todayUtcStart
            }
          },
      )

    DatePickerDialog(
      onDismissRequest = { showDatePicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            val picked = datePickerState.selectedDateMillis
            if (picked != null) {
              val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
              utcCal.timeInMillis = picked
              val localCal = Calendar.getInstance()
              localCal.set(
                utcCal.get(Calendar.YEAR),
                utcCal.get(Calendar.MONTH),
                utcCal.get(Calendar.DAY_OF_MONTH),
                23,
                59,
                59,
              )
              localCal.set(Calendar.MILLISECOND, 999)
              expiryTimestamp = localCal.timeInMillis
              selectedPreset = ExpiryPreset.CUSTOM
            }
            showDatePicker = false
          },
        ) {
          Text("Apply", color = CyberCyan)
        }
      },
      dismissButton = {
        TextButton(onClick = { showDatePicker = false }) {
          Text("Cancel", color = CyberTextSecondary)
        }
      },
      colors = DatePickerDefaults.colors(containerColor = CyberCard),
    ) {
      DatePicker(
        state = datePickerState,
        colors =
          DatePickerDefaults.colors(
            containerColor = CyberCard,
            titleContentColor = CyberTextPrimary,
            headlineContentColor = CyberCyan,
            weekdayContentColor = CyberTextSecondary,
            dayContentColor = CyberTextPrimary,
            selectedDayContainerColor = CyberCyan,
            selectedDayContentColor = CyberNavyDeep,
            todayDateBorderColor = CyberCyan,
            todayContentColor = CyberCyan,
          ),
      )
    }
  }

  val formattedExpiry =
    remember(expiryTimestamp) {
      val dateStr = SimpleDateFormat("MMM dd, yyyy", Locale.US).format(Date(expiryTimestamp))
      val daysLeft =
        ((expiryTimestamp - System.currentTimeMillis()).coerceAtLeast(0L) /
            TimeUnit.DAYS.toMillis(1))
          .toInt()
      "Expires $dateStr ($daysLeft days)"
    }

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = CyberCard,
      border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.35f)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier =
          Modifier
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Rounded.AdminPanelSettings,
            contentDescription = null,
            tint = CyberCyan,
            modifier = Modifier.size(24.dp),
          )
          Spacer(modifier = Modifier.width(10.dp))
          Text(
            text = "Create VIP Key / File",
            color = CyberTextPrimary,
            style = MaterialTheme.typography.titleLarge,
          )
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = "Generate an AES-256 HiVPN:// text token or .vless file locked to a Hardware ID.",
          color = CyberTextSecondary,
          style = MaterialTheme.typography.bodyMedium,
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Server / Config Name
        OutlinedTextField(
          value = configName,
          onValueChange = {
            configName = it
            errorText = null
          },
          singleLine = true,
          label = { Text("Server / Config Name") },
          placeholder = { Text("e.g. Hi (exports as Hi.vless)") },
          shape = RoundedCornerShape(12.dp),
          colors = cyberTextFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("vip_config_name_input"),
        )

        Spacer(modifier = Modifier.height(12.dp))

        // V2Ray / VLESS / VMess / Trojan Key
        OutlinedTextField(
          value = rawKey,
          onValueChange = {
            rawKey = it
            errorText = null
          },
          minLines = 3,
          maxLines = 5,
          label = { Text("VLESS / VMess / Trojan Key") },
          placeholder = { Text("vless://... or vmess://... or trojan://...") },
          textStyle =
            MaterialTheme.typography.bodyMedium.copy(
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 12.sp,
            ),
          shape = RoundedCornerShape(12.dp),
          colors = cyberTextFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("vip_key_input"),
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Expiration Date Selector
        Text(
          text = "EXPIRATION DAYS",
          color = CyberCyan,
          style = MaterialTheme.typography.labelSmall,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        ) {
          ExpiryPreset.entries.forEach { preset ->
            val selected = selectedPreset == preset
            FilterChip(
              selected = selected,
              onClick = {
                if (preset.days != null) {
                  selectedPreset = preset
                  expiryTimestamp =
                    System.currentTimeMillis() + TimeUnit.DAYS.toMillis(preset.days.toLong())
                } else {
                  showDatePicker = true
                }
              },
              leadingIcon =
                if (preset == ExpiryPreset.CUSTOM) {
                  {
                    Icon(
                      imageVector = Icons.Rounded.CalendarMonth,
                      contentDescription = null,
                      modifier = Modifier.size(16.dp),
                    )
                  }
                } else null,
              label = { Text(preset.label) },
              colors =
                FilterChipDefaults.filterChipColors(
                  containerColor = CyberPillSurface,
                  labelColor = CyberTextSecondary,
                  selectedContainerColor = CyberCyan.copy(alpha = 0.16f),
                  selectedLabelColor = CyberCyan,
                  selectedLeadingIconColor = CyberCyan,
                ),
              border =
                FilterChipDefaults.filterChipBorder(
                  enabled = true,
                  selected = selected,
                  borderColor = CyberCardBorder,
                  selectedBorderColor = CyberCyan,
                ),
              modifier = Modifier.testTag("expiry_chip_${preset.name.lowercase()}"),
            )
          }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = formattedExpiry,
          color = CyberTextSecondary,
          style = MaterialTheme.typography.labelMedium,
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Lock to Hardware ID + Use My ID button
        Text(
          text = "HARDWARE ID LOCK (OPTIONAL)",
          color = CyberCyan,
          style = MaterialTheme.typography.labelSmall,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.fillMaxWidth(),
        ) {
          OutlinedTextField(
            value = lockedHardwareId,
            onValueChange = { lockedHardwareId = it.uppercase(Locale.US) },
            singleLine = true,
            placeholder = { Text("HI-XXXX-XXXX") },
            textStyle =
              MaterialTheme.typography.bodyMedium.copy(
                fontFamily = JetBrainsMonoFontFamily,
              ),
            shape = RoundedCornerShape(12.dp),
            colors = cyberTextFieldColors(),
            modifier = Modifier.weight(1f).testTag("vip_hwid_input"),
          )
          Spacer(modifier = Modifier.width(8.dp))
          OutlinedButton(
            onClick = { lockedHardwareId = currentHardwareId },
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.55f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberCyan),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 14.dp),
            modifier = Modifier.testTag("vip_use_my_id_button"),
          ) {
            Text(
              text = "Use My ID",
              style = MaterialTheme.typography.labelMedium,
            )
          }
        }

        if (errorText != null) {
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = errorText!!,
            color = CyberRed,
            style = MaterialTheme.typography.labelMedium,
          )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Three clean dark-cyber action buttons
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Button(
            onClick = {
              if (validateInputs()) {
                onCopyVipKey(
                  configName.trim(),
                  rawKey.trim(),
                  expiryTimestamp,
                  lockedHardwareId.trim(),
                )
              }
            },
            shape = RoundedCornerShape(12.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = CyberCyan,
                contentColor = CyberNavyDeep,
              ),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
            modifier = Modifier.weight(1f).testTag("vip_copy_key_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.ContentCopy,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Copy VIP Key", style = MaterialTheme.typography.labelMedium)
          }

          OutlinedButton(
            onClick = {
              if (validateInputs()) {
                onShareVipKey(
                  configName.trim(),
                  rawKey.trim(),
                  expiryTimestamp,
                  lockedHardwareId.trim(),
                )
              }
            },
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.55f)),
            colors =
              ButtonDefaults.outlinedButtonColors(
                containerColor = CyberPillSurface,
                contentColor = CyberCyan,
              ),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
            modifier = Modifier.weight(1f).testTag("vip_share_key_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Share,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Share VIP Key", style = MaterialTheme.typography.labelMedium)
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
          onClick = {
            if (validateInputs()) {
              onExportVipFile(
                configName.trim(),
                rawKey.trim(),
                expiryTimestamp,
                lockedHardwareId.trim(),
              )
            }
          },
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, CyberCardBorder),
          colors =
            ButtonDefaults.outlinedButtonColors(
              containerColor = CyberNavy,
              contentColor = CyberTextPrimary,
            ),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
          modifier = Modifier.fillMaxWidth().testTag("vip_export_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.FileUpload,
            contentDescription = null,
            tint = CyberCyan,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text("Export .vless File")
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
          horizontalArrangement = Arrangement.End,
          modifier = Modifier.fillMaxWidth(),
        ) {
          TextButton(
            onClick = onDismiss,
            colors = ButtonDefaults.textButtonColors(contentColor = CyberTextSecondary),
          ) {
            Text("Close")
          }
        }
      }
    }
  }
}

@Composable
private fun cyberTextFieldColors() =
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
  )
