package com.vitalis.protocols.ui.theme

import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.PregnantWoman
import androidx.compose.material.icons.rounded.SentimentDissatisfied
import androidx.compose.material.icons.rounded.Vaccines
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.vitalis.protocols.R

// Palette vive eICU : Bleu azur #0088E8 + fond blanc pur (#FFFFFF) / sombre (#111827)
val AzureBlue = Color(0xFF0088E8)
val AzureBlueDark = Color(0xFF38BDF8)
val AzureTintLight = Color(0xFFE0F2FE)
val AzureTintDark = Color(0xFF0C4A6E)

val TealClinical = AzureBlue
val TealClinicalDark = Color(0xFF026EC0)
val TealClinicalLight = AzureBlueDark
val TealTintLight = AzureTintLight
val TealTintDark = AzureTintDark

val UrgencesRed = Color(0xFFEF4468)
val UrgencesTintLight = Color(0xFFFFF1F2)
val UrgencesBorderLight = Color(0xFFFECDD3)
val UrgencesTintDark = Color(0xFF2A1418)
val UrgencesBorderDark = Color(0xFF7F1D1D)

// Rétrocompatibilité des noms de palette pour les écrans existants
val NavyDeep = Color(0xFF111827)
val NavyPrimary = AzureBlue
val NavySurface = Color(0xFF1F2937)
val NavyBorder = Color(0xFF374151)
val CyanAccent = AzureBlue
val CyanBright = AzureBlueDark

val TechniquesYellow = AzureBlue
val TechniquesOnYellow = Color.White

// Surfaces mode clair (#FFFFFF fond pur, #F1F5F9 recherche compacte, #E5E7EB bordure fine)
val LightBackground = Color(0xFFFFFFFF)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFF1F5F9)
val LightOnSurface = Color(0xFF0F172A)
val LightOnSurfaceMuted = Color(0xFF64748B)
val LightOutline = Color(0xFFE5E7EB)

// Surfaces mode sombre (#111827 fond, #1F2937 cartes, #374151 bordure)
val DarkBackground = Color(0xFF111827)
val DarkSurface = Color(0xFF1F2937)
val DarkSurfaceVariant = Color(0xFF283548)
val DarkOnSurface = Color(0xFFF8FAFC)
val DarkOnSurfaceMuted = Color(0xFF94A3B8)
val DarkOutline = Color(0xFF374151)

// Accents cliniques sémantiques
val AlertRedLight = UrgencesTintLight
val AlertRedBorderLight = UrgencesBorderLight
val AlertRedTextLight = Color(0xFF9F1239)
val AlertRedDark = UrgencesTintDark
val AlertRedBorderDark = UrgencesBorderDark
val AlertRedTextDark = Color(0xFFFCA5A5)

val HighlightAmberLight = Color(0xFFFEF3C7)
val HighlightAmberDark = Color(0xFF42300E)

val PositiveTeal = Color(0xFF0D9488)
val WarningAmber = Color(0xFFDF8C1A)
val DangerRed = UrgencesRed

fun parseHexColor(hex: String, fallback: Color = AzureBlue): Color {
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

fun chapterClinicalAccent(id: String, name: String): Color = AzureBlue

fun chapterTileColor(iconKey: String, name: String = ""): Color {
  val low = name.lowercase()
  return when {
    iconKey == "emergency" || ("urgence" in low && "reanim" !in low && "réanim" !in low) ->
      Color(0xFFEF4468)
    iconKey == "icu" || "réanim" in low || "reanim" in low ->
      Color(0xFF1FD183)
    iconKey == "nerve" || "locorég" in low || "locoreg" in low ->
      Color(0xFFB54596)
    iconKey == "airway" || "anesth" in low ->
      Color(0xFF00A0D2)
    iconKey == "obstetrics" || "obst" in low || "matern" in low ->
      Color(0xFFDF8C1A)
    iconKey == "pediatrics" || "péd" in low || "ped" in low ->
      Color(0xFF3B82F6)
    iconKey == "pain" || "douleur" in low ->
      Color(0xFFE5B80B)
    iconKey == "antiinf" || "anti-inf" in low ->
      Color(0xFF0D9488)
    else -> AzureBlue
  }
}

fun chapterTileOrder(iconKey: String, name: String = ""): Int {
  val low = name.lowercase()
  return when {
    iconKey == "emergency" || ("urgence" in low && "reanim" !in low && "réanim" !in low) -> 0
    iconKey == "icu" || "réanim" in low || "reanim" in low -> 1
    iconKey == "nerve" || "locorég" in low || "locoreg" in low -> 3
    iconKey == "airway" || "anesth" in low -> 2
    iconKey == "obstetrics" || "obst" in low || "matern" in low -> 4
    iconKey == "pediatrics" || "péd" in low || "ped" in low -> 5
    iconKey == "pain" || "douleur" in low -> 6
    else -> 7
  }
}

@DrawableRes
fun specialtyDrawableRes(iconKey: String, name: String = ""): Int {
  val low = name.lowercase()
  return when {
    iconKey == "emergency" || ("urgence" in low && "reanim" !in low && "réanim" !in low) ->
      R.drawable.ic_urgences
    iconKey == "icu" || "réanim" in low || "reanim" in low ->
      R.drawable.ic_reanimation
    iconKey == "nerve" || "locorég" in low || "locoreg" in low ->
      R.drawable.ic_alr
    iconKey == "airway" || "anesth" in low ->
      R.drawable.ic_anesthesie
    iconKey == "obstetrics" || "obst" in low || "matern" in low ->
      R.drawable.ic_obstetrique
    iconKey == "pediatrics" || "péd" in low || "ped" in low ->
      R.drawable.ic_pediatrie
    iconKey == "pain" || "douleur" in low ->
      R.drawable.ic_douleur
    iconKey == "antiinf" || "anti-inf" in low ->
      R.drawable.ic_anti_infectieux
    else -> R.drawable.ic_urgences
  }
}

fun specialtyIcon(iconKey: String): ImageVector =
  when (iconKey) {
    "emergency" -> Icons.Rounded.LocalHospital
    "airway" -> Icons.Rounded.Vaccines
    "nerve" -> Icons.Rounded.Hub
    "obstetrics" -> Icons.Rounded.PregnantWoman
    "icu" -> Icons.Rounded.MonitorHeart
    "pain" -> Icons.Rounded.SentimentDissatisfied
    "pediatrics" -> Icons.Rounded.ChildCare
    "antiinf" -> Icons.Rounded.Biotech
    else -> Icons.Rounded.LocalHospital
  }
