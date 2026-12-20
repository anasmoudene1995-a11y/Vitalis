package com.vitalis.protocols.data

import kotlinx.serialization.Serializable

@Serializable
data class VitalisCatalog(
  val edition: String,
  val disclaimer: String,
  val specialties: List<Specialty>,
  val protocols: List<Protocol>,
  val drugs: List<DrugMonograph>,
  val techniques: List<Protocol> = emptyList(),
  val antiInfectieux: List<Protocol> = emptyList(),
  val news: List<NewsArticle> = emptyList(),
  val helpTopics: List<HelpTopic> = emptyList(),
)

@Serializable
data class NewsArticle(
  val id: String,
  val date: String,
  val category: String,
  val title: String,
  val summary: String,
  val body: String,
)

@Serializable
data class HelpTopic(
  val id: String,
  val title: String,
  val body: String,
)

@Serializable
data class Specialty(
  val id: String,
  val name: String,
  val shortName: String,
  val colorHex: String,
  val icon: String,
  val description: String,
  val subchapters: List<String> = emptyList(),
)

@Serializable
data class ProtocolDiagram(
  val id: String,
  val title: String,
  val asset: String,
)

@Serializable
data class Protocol(
  val id: String,
  val specialtyId: String,
  val subchapter: String = "",
  val title: String,
  val subtitle: String,
  val updatedTag: String,
  val sources: List<String> = emptyList(),
  val keywords: List<String> = emptyList(),
  val alerts: List<String> = emptyList(),
  val sections: List<ProtocolSection> = emptyList(),
  val diagrams: List<ProtocolDiagram> = emptyList(),
  val dosageTable: List<DosageRow> = emptyList(),
  val linkedDrugIds: List<String> = emptyList(),
  val sourceArticleId: Int? = null,
)

@Serializable
data class ProtocolSection(
  val id: String,
  val heading: String,
  val blocks: List<ProtocolBlock> = emptyList(),
)

@Serializable
data class ProtocolBlock(
  val id: String,
  val text: String,
)

@Serializable
data class DosageRow(
  val drug: String,
  val dose: String,
  val route: String,
  val notes: String,
)

@Serializable
data class DrugMonograph(
  val id: String,
  val dci: String,
  val brandNames: List<String> = emptyList(),
  val therapeuticClass: String,
  val adultDose: String,
  val adultMax24h: String,
  val pediatricDose: String,
  val renal30to15: String,
  val renalUnder15OrHd: String,
  val renalCvvHd: String,
  val dialysable: Boolean? = null,
  val dialysableNote: String = "",
  val legends: String = "",
  val sources: List<String> = emptyList(),
  val keywords: List<String> = emptyList(),
)

@Serializable
enum class HistoryItemKind {
  PROTOCOL,
  DRUG,
}

@Serializable
data class HistoryEntry(
  val kind: HistoryItemKind,
  val itemId: String,
  val title: String,
  val subtitle: String,
  val timestampMs: Long,
)

enum class ThemeMode {
  SYSTEM,
  LIGHT,
  DARK,
}
