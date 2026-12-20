package com.vitalis.protocols.ui.theme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Emergency
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.PregnantWoman
import androidx.compose.material.icons.rounded.SentimentDissatisfied
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

// Palette clinique sobre : Teal profond unique (#0F766E) + Rouge (#DC2626) réservé aux Urgences
val TealClinical = Color(0xFF0F766E)
val TealClinicalDark = Color(0xFF0D5C56)
val TealClinicalLight = Color(0xFF2DD4BF)
val TealTintLight = Color(0xFFF0FDFA)
val TealTintDark = Color(0xFF134E4A)

val UrgencesRed = Color(0xFFDC2626)
val UrgencesTintLight = Color(0xFFFEF2F2)
val UrgencesBorderLight = Color(0xFFFECACA)
val UrgencesTintDark = Color(0xFF2A1418)
val UrgencesBorderDark = Color(0xFF7F1D1D)

// Rétrocompatibilité des noms de palette pour les écrans existants
val NavyDeep = Color(0xFF0F172A)
val NavyPrimary = TealClinical
val NavySurface = Color(0xFF1E293B)
val NavyBorder = Color(0xFF334155)
val CyanAccent = TealClinical
val CyanBright = TealClinicalLight

val TechniquesYellow = Color(0xFFF5DA11)
val TechniquesOnYellow = Color(0xFF1E293B)

// Surfaces mode clair (#F5F7FA fond, #FFFFFF cartes, #E2E8F0 bordure)
val LightBackground = Color(0xFFF5F7FA)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFF1F5F9)
val LightOnSurface = Color(0xFF0F172A)
val LightOnSurfaceMuted = Color(0xFF64748B)
val LightOutline = Color(0xFFE2E8F0)

// Surfaces mode sombre (#0F172A ardoise foncé, #1E293B cartes, #334155 bordure)
val DarkBackground = Color(0xFF0F172A)
val DarkSurface = Color(0xFF1E293B)
val DarkSurfaceVariant = Color(0xFF263349)
val DarkOnSurface = Color(0xFFF8FAFC)
val DarkOnSurfaceMuted = Color(0xFF94A3B8)
val DarkOutline = Color(0xFF334155)

// Accents cliniques sémantiques
val AlertRedLight = UrgencesTintLight
val AlertRedBorderLight = UrgencesBorderLight
val AlertRedTextLight = Color(0xFF991B1B)
val AlertRedDark = UrgencesTintDark
val AlertRedBorderDark = UrgencesBorderDark
val AlertRedTextDark = Color(0xFFFCA5A5)

val HighlightAmberLight = Color(0xFFFEF3C7)
val HighlightAmberDark = Color(0xFF42300E)

val PositiveTeal = TealClinical
val WarningAmber = Color(0xFFD97706)
val DangerRed = UrgencesRed

fun parseHexColor(hex: String, fallback: Color = TealClinical): Color {
  val cleaned = hex.trim().removePrefix("#")
  val parsed = cleaned.toLongOrNull(16) ?: return fallback
  return when (cleaned.length) {
    6 -> Color(0xFF000000L or parsed)
    8 -> Color(parsed)
    else -> fallback
  }
}

fun isUrgencesChapter(id: String, name: String): Boolean {
  val low = name.lowercase()
  return id == "urgences" || ("urgence" in low && "reanim" !in low && "réanim" !in low)
}

fun chapterClinicalAccent(id: String, name: String): Color =
  if (isUrgencesChapter(id, name)) UrgencesRed else TealClinical

data class ChapterIconGradient(val start: Color, val end: Color)

fun chapterIconGradient(iconKey: String, name: String = ""): ChapterIconGradient {
  val low = name.lowercase()
  return when {
    iconKey == "emergency" || ("urgence" in low && "reanim" !in low && "réanim" !in low) ->
      ChapterIconGradient(Color(0xFFDC2626), Color(0xFF991B1B))
    iconKey == "nerve" || "locorég" in low || "locoreg" in low ->
      ChapterIconGradient(Color(0xFF6366F1), Color(0xFF4F46E5))
    iconKey == "airway" || "anesth" in low ->
      ChapterIconGradient(Color(0xFF0284C7), Color(0xFF0369A1))
    iconKey == "icu" || "réanim" in low || "reanim" in low ->
      ChapterIconGradient(Color(0xFF059669), Color(0xFF047857))
    iconKey == "obstetrics" || "obst" in low || "matern" in low ->
      ChapterIconGradient(Color(0xFFD97706), Color(0xFFB45309))
    iconKey == "pain" || "douleur" in low ->
      ChapterIconGradient(Color(0xFFEA580C), Color(0xFFC2410C))
    iconKey == "pediatrics" || "péd" in low || "ped" in low ->
      ChapterIconGradient(Color(0xFFDB2777), Color(0xFFBE185D))
    else -> ChapterIconGradient(TealClinical, TealClinicalDark)
  }
}

fun specialtyIcon(iconKey: String): ImageVector =
  when (iconKey) {
    "emergency" -> Icons.Rounded.Emergency
    "airway" -> Icons.Rounded.Air
    "nerve" -> Icons.Rounded.Hub
    "obstetrics" -> Icons.Rounded.PregnantWoman
    "icu" -> Icons.Rounded.MonitorHeart
    "pain" -> Icons.Rounded.SentimentDissatisfied
    "pediatrics" -> Icons.Rounded.ChildCare
    else -> Icons.Rounded.LocalHospital
  }
