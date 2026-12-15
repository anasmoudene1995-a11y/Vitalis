package com.vitalis.protocols.ui.theme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Emergency
import androidx.compose.material.icons.rounded.Healing
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.PregnantWoman
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

// Brand & Chrome — Emerald-Teal harmonized with Vitalis V-logo + White Dashboard Canvas
val NavyDeep = Color(0xFF016A5E)
val NavyPrimary = Color(0xFF028A78)
val NavySurface = Color(0xFF037D6E)
val NavyBorder = Color(0xFF1A9E8D)
val CyanAccent = Color(0xFF029582)
val CyanBright = Color(0xFF6EE7C8)

val TechniquesYellow = Color(0xFFF5DA11)
val TechniquesOnYellow = Color(0xFF1E293B)

// Light mode surfaces (high contrast for bright clinical rooms)
val LightBackground = Color(0xFFFFFFFF)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFF3F6FA)
val LightOnSurface = Color(0xFF0F172A)
val LightOnSurfaceMuted = Color(0xFF475569)
val LightOutline = Color(0xFFD5DDE8)

// Dark mode surfaces (low-glare deep emerald-slate for night shifts)
val DarkBackground = Color(0xFF081A18)
val DarkSurface = Color(0xFF0E2623)
val DarkSurfaceVariant = Color(0xFF163531)
val DarkOnSurface = Color(0xFFF1F5F9)
val DarkOnSurfaceMuted = Color(0xFFA7C7C1)
val DarkOutline = Color(0xFF224B45)

// Clinical semantic accents
val AlertRedLight = Color(0xFFFEF2F2)
val AlertRedBorderLight = Color(0xFFFCA5A5)
val AlertRedTextLight = Color(0xFF991B1B)
val AlertRedDark = Color(0xFF2D1219)
val AlertRedBorderDark = Color(0xFF7F1D1D)
val AlertRedTextDark = Color(0xFFFCA5A5)

val HighlightAmberLight = Color(0xFFFEF3C7)
val HighlightAmberDark = Color(0xFF42300E)

val PositiveTeal = Color(0xFF0D9488)
val WarningAmber = Color(0xFFD97706)
val DangerRed = Color(0xFFDC2626)

fun parseHexColor(hex: String, fallback: Color = NavyPrimary): Color {
  val cleaned = hex.trim().removePrefix("#")
  val parsed = cleaned.toLongOrNull(16) ?: return fallback
  return when (cleaned.length) {
    6 -> Color(0xFF000000L or parsed)
    8 -> Color(parsed)
    else -> fallback
  }
}

fun specialtyIcon(iconKey: String): ImageVector =
  when (iconKey) {
    "emergency" -> Icons.Rounded.Emergency
    "airway" -> Icons.Rounded.Air
    "nerve" -> Icons.Rounded.MedicalServices
    "obstetrics" -> Icons.Rounded.PregnantWoman
    "icu" -> Icons.Rounded.MonitorHeart
    "pain" -> Icons.Rounded.Healing
    "pediatrics" -> Icons.Rounded.ChildCare
    else -> Icons.Rounded.LocalHospital
  }
