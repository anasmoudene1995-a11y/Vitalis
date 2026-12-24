package com.vitalis.protocols.data

import android.content.Context
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// =====================================================================
// 1) Spectres d'activité ATB (antibiotics_spectrum.json)
// =====================================================================

@Serializable
data class SpectrumLegendItem(
  val level: String,
  val label: String,
  val color: String = "",
)

@Serializable
data class SpectrumGerm(
  val id: String,
  val name: String,
  val short: String = "",
)

@Serializable
data class SpectrumCell(
  val level: String,
  val label: String? = null,
  val note: String = "",
  val noteRef: String? = null,
)

@Serializable
data class SpectrumMolecule(
  val id: String,
  val name: String,
  val family: String,
  val spectra: Map<String, SpectrumCell>,
)

@Serializable
data class SpectrumClinicalNote(
  val marker: String,
  val title: String,
  val text: String,
)

@Serializable
data class AntibioticsSpectrumData(
  val title: String,
  val subtitle: String = "",
  val legend: List<SpectrumLegendItem> = emptyList(),
  val germs: List<SpectrumGerm> = emptyList(),
  val molecules: List<SpectrumMolecule> = emptyList(),
  val clinicalNotes: List<SpectrumClinicalNote> = emptyList(),
)

// =====================================================================
// 2) Antibioprophylaxie SFAR (antibioprophylaxie_sfar.json)
// =====================================================================

@Serializable
data class SfarGeneralRule(
  val label: String,
  val detail: String,
)

@Serializable
data class SfarProcedure(
  val act: String,
  val firstLine: String,
  val reinjection: String = "—",
  val duration: String = "—",
  val allergy: String = "—",
  val notes: String = "",
)

@Serializable
data class SfarSpecialtyGroup(
  val specialty: String,
  val procedures: List<SfarProcedure> = emptyList(),
)

@Serializable
data class AntibioprophylaxieSfarData(
  val title: String,
  val subtitle: String = "",
  val generalRules: List<SfarGeneralRule> = emptyList(),
  val specialties: List<SfarSpecialtyGroup> = emptyList(),
)

// =====================================================================
// 3) Antibiothérapie Probabiliste en Réa (atb_probabiliste_rea.json)
// =====================================================================

@Serializable
data class ReaFocusEntry(
  val id: String,
  val name: String,
  val category: String = "",
  val firstLine: String = "",
  val bmrOrShock: String = "",
  val allergy: String = "",
  val duration: String = "",
  val keyPoints: List<String> = emptyList(),
)

@Serializable
data class AtbProbabilisteReaData(
  val title: String,
  val subtitle: String = "",
  val universalRules: List<String> = emptyList(),
  val foci: List<ReaFocusEntry> = emptyList(),
)

// =====================================================================
// 4) Allergie aux Bêta-lactamines (allergie_betalactamines.json)
// =====================================================================

@Serializable
data class AllergyRiskLevel(
  val level: String,
  val color: String = "#EA580C",
  val action: String = "",
)

@Serializable
data class AllergyR1Group(
  val group: String,
  val molecules: List<String> = emptyList(),
  val warning: String = "",
)

@Serializable
data class AllergyQuickMatrixRow(
  val culprit: String,
  val safe: String = "",
  val caution: String = "",
  val avoid: String = "",
)

@Serializable
data class AllergieBetalactaminesData(
  val title: String,
  val subtitle: String = "",
  val keyFacts: List<String> = emptyList(),
  val riskStratification: List<AllergyRiskLevel> = emptyList(),
  val r1Groups: List<AllergyR1Group> = emptyList(),
  val quickMatrix: List<AllergyQuickMatrixRow> = emptyList(),
)

// =====================================================================
// 5) STP & Perfusions ATB (stp_perfusions_atb.json)
// =====================================================================

@Serializable
data class StpPrinciple(
  val title: String,
  val detail: String,
)

@Serializable
data class StpMolecule(
  val name: String,
  @kotlinx.serialization.SerialName("class") val drugClass: String = "",
  val loadingDose: String = "",
  val maintenance: String = "",
  val stability: String = "",
  val target: String = "",
  val specialNotes: String = "",
)

@Serializable
data class StpSpecialRule(
  val situation: String,
  val rule: String,
)

@Serializable
data class StpPerfusionsAtbData(
  val title: String,
  val subtitle: String = "",
  val pkpdPrinciples: List<StpPrinciple> = emptyList(),
  val molecules: List<StpMolecule> = emptyList(),
  val obesityAndCrrt: List<StpSpecialRule> = emptyList(),
)

// =====================================================================
// Métadonnées & Chargeurs d'assets
// =====================================================================

data class AntiInfectieuxModuleSpec(
  val id: String,
  val title: String,
  val subtitle: String,
  val assetFile: String,
  val colorHex: Long,
  val capabilities: List<String>,
)

object AntiInfectieuxAssets {
  private val json = Json { ignoreUnknownKeys = true }

  val upcomingModules: List<AntiInfectieuxModuleSpec> =
    listOf(
      AntiInfectieuxModuleSpec(
        id = "antibioprophylaxie_sfar",
        title = "Antibioprophylaxie (SFAR)",
        subtitle = "Par chirurgie, réinjection & allergie",
        assetFile = "antibioprophylaxie_sfar.json",
        colorHex = 0xFF00A0D2L,
        capabilities =
          listOf(
            "Recherche & filtres par spécialité chirurgicale",
            "Posologies d'induction, délais & réinjections peropératoires",
            "Alternatives dédiées en cas d'allergie aux bêta-lactamines",
          ),
      ),
      AntiInfectieuxModuleSpec(
        id = "atb_probabiliste_rea",
        title = "Probabiliste Réa",
        subtitle = "Par foyer infectieux & BMR",
        assetFile = "atb_probabiliste_rea.json",
        colorHex = 0xFF10B981L,
        capabilities =
          listOf(
            "Filtres par foyer infectieux (pulmonaire, abdominal, urinaire, méningé…)",
            "Badges d'alerte BMR / BHRe / Pseudomonas / SARM",
            "Schémas de 1re intention, désescalade & alternatives",
          ),
      ),
      AntiInfectieuxModuleSpec(
        id = "allergie_betalactamines",
        title = "Allergie Bêta-lactamines",
        subtitle = "Chaînes R1 & réactions croisées",
        assetFile = "allergie_betalactamines.json",
        colorHex = 0xFFDF8C1AL,
        capabilities =
          listOf(
            "Comparaison des chaînes latérales R1 et réactivités croisées",
            "Badges d'alerte contre-indication vs alternative sûre",
            "Conduite pratique selon la gravité de la réaction initiale",
          ),
      ),
      AntiInfectieuxModuleSpec(
        id = "stp_perfusions_atb",
        title = "STP & Perfusions",
        subtitle = "PSE continu, pics/résiduelles & obésité",
        assetFile = "stp_perfusions_atb.json",
        colorHex = 0xFF6366F1L,
        capabilities =
          listOf(
            "Modalités de perfusion continue (PSE) & stabilité",
            "Cibles PK/PD, pics, résiduelles & adaptation DFG / obésité",
            "Tableaux comparatifs lisibles en garde",
          ),
      ),
    )

  fun findModuleSpec(moduleId: String): AntiInfectieuxModuleSpec? =
    upcomingModules.firstOrNull { it.id == moduleId }

  private inline fun <reified T> loadJsonAsset(context: Context, fileName: String): T? =
    runCatching {
      context.assets.open(fileName).bufferedReader().use { reader ->
        json.decodeFromString<T>(reader.readText())
      }
    }.getOrNull()

  fun loadSpectrum(context: Context): AntibioticsSpectrumData? =
    loadJsonAsset(context, "antibiotics_spectrum.json")

  fun loadSfar(context: Context): AntibioprophylaxieSfarData? =
    loadJsonAsset(context, "antibioprophylaxie_sfar.json")

  fun loadRea(context: Context): AtbProbabilisteReaData? =
    loadJsonAsset(context, "atb_probabiliste_rea.json")

  fun loadAllergie(context: Context): AllergieBetalactaminesData? =
    loadJsonAsset(context, "allergie_betalactamines.json")

  fun loadStp(context: Context): StpPerfusionsAtbData? =
    loadJsonAsset(context, "stp_perfusions_atb.json")
}
