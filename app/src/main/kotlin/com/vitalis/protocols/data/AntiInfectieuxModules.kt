package com.vitalis.protocols.data

import android.content.Context
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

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

data class AntiInfectieuxModuleSpec(
  val id: String,
  val title: String,
  val subtitle: String,
  val assetFile: String,
  val colorHex: Long,
  val capabilities: List<String>,
)

data class ModularAlertBadge(
  val label: String,
  val severity: String = "warning", // "danger", "warning", "info"
)

data class ModularTableData(
  val title: String = "",
  val headers: List<String> = emptyList(),
  val rows: List<List<String>> = emptyList(),
)

data class ModularProtocolEntry(
  val id: String,
  val title: String,
  val category: String,
  val summary: String = "",
  val details: List<Pair<String, String>> = emptyList(),
  val badges: List<ModularAlertBadge> = emptyList(),
  val table: ModularTableData? = null,
)

data class ModularAntiInfectieuxPayload(
  val title: String,
  val subtitle: String = "",
  val categories: List<String> = emptyList(),
  val entries: List<ModularProtocolEntry> = emptyList(),
  val tables: List<ModularTableData> = emptyList(),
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

  fun loadSpectrum(context: Context): AntibioticsSpectrumData? =
    runCatching {
      context.assets.open("antibiotics_spectrum.json").bufferedReader().use { reader ->
        json.decodeFromString<AntibioticsSpectrumData>(reader.readText())
      }
    }.getOrNull()

  fun loadModularJson(context: Context, spec: AntiInfectieuxModuleSpec): ModularAntiInfectieuxPayload? {
    val raw =
      runCatching {
        context.assets.open(spec.assetFile).bufferedReader().use { it.readText() }
      }.getOrNull()
        ?: return null

    return runCatching {
      val root = json.parseToJsonElement(raw).jsonObject
      val title = root.str("title", "titre") ?: spec.title
      val subtitle = root.str("subtitle", "sousTitre", "source") ?: spec.subtitle
      val itemArray =
        root.arr("entries", "items", "protocols", "rules", "chirurgies", "foyers", "molecules")
      val entries =
        itemArray.mapIndexed { idx, el -> parseEntry(idx, el) }
      val tables =
        root.arr("tables", "tableaux").mapNotNull { parseTable(it) }
      val categories =
        entries.map { it.category }.filter { it.isNotBlank() }.distinct()
      ModularAntiInfectieuxPayload(
        title = title,
        subtitle = subtitle,
        categories = categories,
        entries = entries,
        tables = tables,
      )
    }.getOrNull()
  }

  private fun parseEntry(idx: Int, el: JsonElement): ModularProtocolEntry {
    val obj = el as? JsonObject ?: return ModularProtocolEntry("e_$idx", el.toString(), "Général")
    val id = obj.str("id") ?: "e_$idx"
    val title = obj.str("title", "titre", "name", "nom", "acte", "foyer", "molecule") ?: "Entrée ${idx + 1}"
    val category =
      obj.str("category", "categorie", "specialty", "specialite", "foyer", "group", "famille")
        ?: "Général"
    val summary = obj.str("summary", "resume", "conduite", "description", "recommendation") ?: ""
    val ignoredKeys =
      setOf(
        "id",
        "title",
        "titre",
        "name",
        "nom",
        "acte",
        "category",
        "categorie",
        "specialty",
        "specialite",
        "group",
        "famille",
        "summary",
        "resume",
        "description",
        "badges",
        "alerts",
        "alertes",
        "table",
        "tableau",
      )
    val details =
      obj.entries.mapNotNull { (k, v) ->
        if (k in ignoredKeys) null
        else {
          val text = flattenElement(v)
          if (text.isBlank()) null else prettifyKey(k) to text
        }
      }
    val badges =
      obj.arr("badges", "alerts", "alertes").mapNotNull { b ->
        when (b) {
          is JsonPrimitive -> ModularAlertBadge(b.content)
          is JsonObject -> {
            val lbl = b.str("label", "title", "text") ?: return@mapNotNull null
            ModularAlertBadge(lbl, b.str("severity", "level") ?: "warning")
          }
          else -> null
        }
      }
    val table = (obj["table"] ?: obj["tableau"])?.let { parseTable(it) }
    return ModularProtocolEntry(
      id = id,
      title = title,
      category = category,
      summary = summary,
      details = details,
      badges = badges,
      table = table,
    )
  }

  private fun parseTable(el: JsonElement): ModularTableData? {
    val obj = el as? JsonObject ?: return null
    val title = obj.str("title", "titre") ?: ""
    val headers = obj.arr("headers", "columns", "colonnes").map { flattenElement(it) }
    val rows =
      obj.arr("rows", "lignes").mapNotNull { rowEl ->
        (rowEl as? JsonArray)?.map { flattenElement(it) }
      }
    if (headers.isEmpty() && rows.isEmpty()) return null
    return ModularTableData(title = title, headers = headers, rows = rows)
  }

  private fun JsonObject.str(vararg keys: String): String? =
    keys.firstNotNullOfOrNull { k -> (this[k] as? JsonPrimitive)?.contentOrNull?.takeIf(String::isNotBlank) }

  private fun JsonObject.arr(vararg keys: String): List<JsonElement> =
    keys.firstNotNullOfOrNull { k -> this[k] as? JsonArray } ?: emptyList()

  private fun flattenElement(el: JsonElement): String =
    when (el) {
      is JsonPrimitive -> el.contentOrNull ?: ""
      is JsonArray -> el.joinToString(" • ") { flattenElement(it) }
      is JsonObject ->
        el.entries.joinToString("\n") { (k, v) -> "${prettifyKey(k)} : ${flattenElement(v)}" }
    }

  private fun prettifyKey(raw: String): String =
    raw.replace('_', ' ').replaceFirstChar { it.uppercaseChar() }
}
