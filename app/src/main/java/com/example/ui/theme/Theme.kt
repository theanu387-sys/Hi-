package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val CyberDarkColorScheme =
  darkColorScheme(
    primary = CyberCyan,
    onPrimary = CyberNavyDeep,
    primaryContainer = CyberCard,
    onPrimaryContainer = CyberCyan,
    secondary = CyberCyanDim,
    onSecondary = CyberTextPrimary,
    secondaryContainer = CyberPillSurface,
    onSecondaryContainer = CyberTextPrimary,
    tertiary = CyberGreen,
    onTertiary = CyberNavyDeep,
    background = CyberNavy,
    onBackground = CyberTextPrimary,
    surface = CyberCard,
    onSurface = CyberTextPrimary,
    surfaceVariant = CyberPillSurface,
    onSurfaceVariant = CyberTextSecondary,
    outline = CyberCardBorder,
    outlineVariant = CyberDivider,
    error = CyberRed,
    onError = CyberTextPrimary,
  )

@Composable
fun CyberVpnTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = CyberDarkColorScheme,
    typography = CyberTypography,
    content = content,
  )
}
