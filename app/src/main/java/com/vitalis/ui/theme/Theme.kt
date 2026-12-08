package com.vitalis.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.vitalis.core.settings.ThemeMode

/**
 * Palette clinique : encre froide + sarcelle. Pas de couleur saturée par défaut —
 * la couleur est réservée aux niveaux d'alerte, pour qu'elle garde du sens
 * en situation d'urgence.
 */
private val Teal900 = Color(0xFF002B2F)
private val Teal800 = Color(0xFF0B4A52)
private val Teal600 = Color(0xFF0E6B73)
private val Teal200 = Color(0xFF8FE3DA)
private val Teal100 = Color(0xFFCBF0EC)

private val Ink = Color(0xFF191C1D)
private val Cloud = Color(0xFFF6F8F9)
private val Slate = Color(0xFF3F4849)

private val LightColors = lightColorScheme(
    primary = Teal800,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Teal100,
    onPrimaryContainer = Teal900,
    secondary = Color(0xFF4A6366),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD0E7E9),
    onSecondaryContainer = Color(0xFF051F21),
    tertiary = Color(0xFF52633F),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFD5E8BE),
    onTertiaryContainer = Color(0xFF141F03),
    background = Cloud,
    onBackground = Ink,
    surface = Cloud,
    onSurface = Ink,
    surfaceVariant = Color(0xFFE5E9EA),
    onSurfaceVariant = Color(0xFF404849),
    outline = Color(0xFF707879),
    outlineVariant = Color(0xFFC0C7C8),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410002),
    surfaceContainer = Color(0xFFEDF1F2),
)

private val DarkColors = darkColorScheme(
    primary = Teal200,
    onPrimary = Color(0xFF00373A),
    primaryContainer = Teal800,
    onPrimaryContainer = Teal100,
    secondary = Color(0xFFB2CBCE),
    onSecondary = Color(0xFF0C3436),
    secondaryContainer = Color(0xFF324B4D),
    onSecondaryContainer = Color(0xFFCFE7E9),
    tertiary = Color(0xFFB9CCAA),
    onTertiary = Color(0xFF253419),
    tertiaryContainer = Color(0xFF3A4B27),
    onTertiaryContainer = Color(0xFFD5E8BE),
    background = Color(0xFF0E1416),
    onBackground = Color(0xFFE1E3E3),
    surface = Color(0xFF141B1E),
    onSurface = Color(0xFFE1E3E3),
    surfaceVariant = Slate,
    onSurfaceVariant = Color(0xFFBEC8C9),
    outline = Color(0xFF899293),
    outlineVariant = Color(0xFF404849),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    surfaceContainer = Color(0xFF1A2326),
)

private val VitalisTypography = Typography(
    headlineMedium = TextStyle(fontSize = 26.sp, lineHeight = 32.sp, fontWeight = FontWeight.SemiBold),
    titleLarge = TextStyle(fontSize = 19.sp, lineHeight = 25.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
    titleSmall = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontSize = 14.5.sp, lineHeight = 21.sp),
    bodySmall = TextStyle(fontSize = 12.5.sp, lineHeight = 17.sp),
    labelLarge = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
    labelMedium = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium),
    labelSmall = TextStyle(fontSize = 11.sp, lineHeight = 15.sp, fontWeight = FontWeight.Medium),
)

@Composable
fun VitalisTheme(
    mode: ThemeMode,
    content: @Composable () -> Unit,
) {
    val dark = when (mode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        typography = VitalisTypography,
        content = content,
    )
}
