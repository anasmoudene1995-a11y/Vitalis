package com.vitalis.protocols.data

import android.content.Context
import java.text.Normalizer
import kotlinx.serialization.json.Json

class VitalisRepository(private val context: Context) {
  private val json = Json {
    ignoreUnknownKeys = true
    isLenient = true
  }

  val catalog: VitalisCatalog by lazy {
    val raw = context.assets.open(ASSET_FILE).bufferedReader().use { it.readText() }
    json.decodeFromString<VitalisCatalog>(raw)
  }

  fun specialtyById(id: String): Specialty? = catalog.specialties.firstOrNull { it.id == id }

  fun protocolsForSpecialty(specialtyId: String): List<Protocol> =
    catalog.protocols.filter { it.specialtyId == specialtyId }

  fun protocolById(id: String): Protocol? =
    (catalog.protocols + catalog.techniques + catalog.antiInfectieux).firstOrNull { it.id == id }

  fun drugById(id: String): DrugMonograph? = catalog.drugs.firstOrNull { it.id == id }

  fun searchProtocols(query: String): List<Protocol> {
    val needle = normalize(query)
    if (needle.isBlank()) return catalog.protocols
    return catalog.protocols.filter { protocol ->
      normalize(protocol.title).contains(needle) ||
        normalize(protocol.subtitle).contains(needle) ||
        protocol.keywords.any { normalize(it).contains(needle) } ||
        protocol.sections.any { section ->
          normalize(section.heading).contains(needle) ||
            section.blocks.any { normalize(it.text).contains(needle) }
        }
    }
  }

  fun searchDrugs(query: String): List<DrugMonograph> {
    val needle = normalize(query)
    if (needle.isBlank()) return catalog.drugs.sortedBy { normalize(it.dci) }
    return catalog.drugs
      .filter { drug ->
        normalize(drug.dci).contains(needle) ||
          normalize(drug.therapeuticClass).contains(needle) ||
          drug.brandNames.any { normalize(it).contains(needle) } ||
          drug.keywords.any { normalize(it).contains(needle) }
      }
      .sortedBy { normalize(it.dci) }
  }

  companion object {
    private const val ASSET_FILE = "vitalis_content.json"
    private val DIACRITICS = Regex("\\p{InCombiningDiacriticalMarks}+")

    fun normalize(input: String): String {
      val decomposed = Normalizer.normalize(input.trim().lowercase(), Normalizer.Form.NFD)
      return DIACRITICS.replace(decomposed, "")
    }
  }
}
