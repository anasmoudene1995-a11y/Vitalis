package com.vitalis.protocols.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.vitalis.protocols.data.ThemeMode

private val DarkColorScheme =
  darkColorScheme(
    primary = AzureBlueDark,
    onPrimary = Color(0xFF082F49),
    primaryContainer = AzureTintDark,
    onPrimaryContainer = Color(0xFFE0F2FE),
    secondary = AzureBlueDark,
    onSecondary = Color(0xFF082F49),
    secondaryContainer = Color(0xFF1F2937),
    onSecondaryContainer = Color(0xFFBAE6FD),
    tertiary = UrgencesRed,
    onTertiary = Color.White,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceMuted,
    surfaceContainerLowest = Color(0xFF0B1120),
    surfaceContainerLow = Color(0xFF162033),
    surfaceContainer = DarkSurface,
    surfaceContainerHigh = Color(0xFF283548),
    surfaceContainerHighest = Color(0xFF374151),
    outline = DarkOutline,
    outlineVariant = DarkOutline,
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
  )

private val LightColorScheme =
  lightColorScheme(
    primary = AzureBlue,
    onPrimary = Color.White,
    primaryContainer = AzureTintLight,
    onPrimaryContainer = Color(0xFF0369A1),
    secondary = AzureBlue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F2FE),
    onSecondaryContainer = Color(0xFF0369A1),
    tertiary = UrgencesRed,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceMuted,
    surfaceContainerLowest = LightSurface,
    surfaceContainerLow = Color(0xFFF8FAFC),
    surfaceContainer = LightSurface,
    surfaceContainerHigh = Color(0xFFF1F5F9),
    surfaceContainerHighest = Color(0xFFE5E7EB),
    outline = LightOutline,
    outlineVariant = LightOutline,
    error = DangerRed,
    onError = Color.White,
  )

@Composable
fun isVitalisDark(themeMode: ThemeMode): Boolean =
  when (themeMode) {
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
  }

@Composable
fun VitalisTheme(
  themeMode: ThemeMode = ThemeMode.SYSTEM,
  content: @Composable () -> Unit,
) {
  val isDark = isVitalisDark(themeMode)
  MaterialTheme(
    colorScheme = if (isDark) DarkColorScheme else LightColorScheme,
    typography = Typography,
    content = content,
  )
}
