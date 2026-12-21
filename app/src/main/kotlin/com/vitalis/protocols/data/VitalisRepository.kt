package com.vitalis.protocols.data

import android.content.Context
import java.text.Normalizer
import java.util.regex.Pattern

data class KeywordIndexEntry(
  val idMot: Int,
  val label: String,
  val articleIds: List<String>,
)

data class AntiInfectieuxEntry(
  val idAf: Int,
  val molecule: String,
  val brandNames: String,
  val adultDose: String,
  val pediatricDose: String,
  val renal30to15: String,
  val renalUnder15OrHd: String,
  val renalCvvHd: String,
  val notes: String,
  val linkedDrugId: String?,
)

/**
 * Repository MAPAR natif : lit directement les tables SQLite de protoc2022.db (éd. 2022)
 * et expose les données sous les modèles d'interface Vitalis.
 */
class VitalisRepository(private val context: Context) {

  private val helper = MaparDatabaseHelper.getInstance(context, "protoc2022.db")

  val data: MaparData by lazy {
    helper.openReadOnly().use { db ->
      MaparData(
        chapters = db.queryChapter(),
        articles = db.queryArticle(),
        tables = db.queryTable(),
        figures = db.queryFigure(),
        antiinfectieux = db.queryAntiInfectieux(),
        meds = db.queryMed(),
        medcoms = db.queryMedcom(),
        articleMeds = db.queryArticleMed(),
        articleMots = db.queryArticleMot(),
      )
    }
  }

  private val mots: List<MotRow> by lazy {
    helper.openReadOnly().use { db -> db.queryMot() }
  }

  fun articleCount(): Int = data.articles.size

  fun tableCount(): Int = data.tables.size

  fun figureCount(): Int = data.figures.size

  fun articleHtml(articleId: Int): String? =
    helper.openReadOnly().use { db -> db.queryArticleText(articleId) }

  /**
   * Retourne le HTML de l'article en remplaçant les éventuels PNG absents des assets
   * par le HTML structuré contenu_tableau d'art_tableau (ex. art. 291 EME).
   */
  fun articleHtmlResolved(articleId: Int): String? {
    val html = articleHtml(articleId) ?: return null
    val tablePattern =
      Regex("""<img\b[^>]*\bsrc=["'](assets/2022/table/([^/"']+)\.png)["'][^>]*>""", RegexOption.IGNORE_CASE)
    return tablePattern.replace(html) { match ->
      val assetRel = match.groupValues[1]
      val tableNom = match.groupValues[2]
      if (assetExists("html/$assetRel")) {
        match.value
      } else {
        val fallbackHtml = tableByNom(tableNom)?.contenu
        if (!fallbackHtml.isNullOrBlank()) {
          extractBodyInner(fallbackHtml)
        } else {
          match.value
        }
      }
    }
  }

  /** Extrait à la volée les références de schémas/tableaux présentes dans le HTML de l'article. */
  fun diagramsForHtml(html: String?): List<ProtocolDiagram> {
    if (html.isNullOrBlank()) return emptyList()
    val tableDiagrams =
      data.tables.mapNotNull { t ->
        val nom = t.nom
        val matched =
          (!nom.isNullOrBlank() && html.contains(nom)) || html.contains("table/${t.id}.png")
        if (!matched) return@mapNotNull null
        val assetName = nom ?: t.id.toString()
        ProtocolDiagram(
          id = "tbl_${t.id}",
          title = t.titre ?: nom ?: "Tableau ${t.id}",
          asset = "assets/2022/table/$assetName.png",
        )
      }
    val figureDiagrams =
      data.figures.mapNotNull { f ->
        val nom = f.nom
        if (nom.isNullOrBlank() || (!html.contains("figure/$nom") && !html.contains(nom))) {
          return@mapNotNull null
        }
        ProtocolDiagram(
          id = "fig_${f.id}",
          title = nom,
          asset = nom,
        )
      }
    return tableDiagrams + figureDiagrams
  }

  private fun assetExists(path: String): Boolean =
    runCatching {
      context.assets.open(path).close()
      true
    }.getOrDefault(false)

  private fun extractBodyInner(fullHtml: String): String {
    val bodyMatch = Regex("""<body[^>]*>([\s\S]*?)</body>""", RegexOption.IGNORE_CASE).find(fullHtml)
    return bodyMatch?.groupValues?.get(1) ?: fullHtml
  }

  fun tableList(): List<TableRow> = data.tables

  fun figureList(): List<FigureRow> = data.figures

  fun figureByNom(nom: String): FigureRow? {
    val row = data.figures.firstOrNull { it.nom.equals(nom, ignoreCase = true) } ?: return null
    val svg = row.contenu ?: helper.openReadOnly().use { db -> db.queryFigureContent(row.id) }
    return row.copy(contenu = svg)
  }

  fun tableByNom(nom: String): TableRow? {
    val row =
      data.tables.firstOrNull { it.nom.equals(nom, ignoreCase = true) || it.id.toString() == nom }
        ?: return null
    val content = row.contenu ?: helper.openReadOnly().use { db -> db.queryTableContent(row.id) }
    return row.copy(contenu = content)
  }

  val catalog: VitalisCatalog by lazy {
    VitalisCatalog(
      edition = "MAPAR 2022",
      disclaimer =
        "Données médicales issues de la base hors-ligne protoc2022.db. À valider selon les protocoles de votre établissement.",
      specialties = specialties,
      protocols = protocols,
      drugs = drugs,
      techniques = emptyList(),
      antiInfectieux = antiInfectieux(),
      news = emptyList(),
      helpTopics = emptyList(),
    )
  }

  fun specialtyById(id: String): Specialty? = catalog.specialties.firstOrNull { it.id == id }

  fun protocolsForSpecialty(specialtyId: String): List<Protocol> =
    catalog.protocols.filter { it.specialtyId == specialtyId }

  fun protocolById(id: String): Protocol? =
    (catalog.protocols + catalog.techniques + catalog.antiInfectieux).firstOrNull { it.id == id }

  fun drugById(id: String): DrugMonograph? = catalog.drugs.firstOrNull { it.id == id }

  private fun buildSpecialties(): List<Specialty> {
    val roots = data.chapters.filter { it.parent == null }
    return roots.mapIndexed { index, chapter ->
      val childNames =
        data.chapters
          .filter { it.parent == chapter.id }
          .map { it.nom }
      Specialty(
        id = "ch_${chapter.id}",
        name = chapter.nom,
        shortName = chapter.nom,
        colorHex = SPECIALTY_COLORS[index % SPECIALTY_COLORS.size],
        icon = iconForChapterName(chapter.nom, index),
        description = "Chapitre ${chapter.nom} · ${childNames.size} sous-rubriques",
        subchapters = childNames,
      )
    }
  }

  private val specialties: List<Specialty> by lazy { buildSpecialties() }

  private fun buildProtocols(): List<Protocol> {
    val chapterById = data.chapters.associateBy { it.id }
    val rootSpecialtyById = specialties.associateBy { it.id }
    val motsById = mots.associateBy { it.idMot }
    val articleMotsByArticle = data.articleMots.groupBy { it.idArticle }
    val articleMedsByArticle = data.articleMeds.groupBy { it.idArticle }

    fun findRootChapter(chap: Chapter?): Chapter? {
      var cur = chap ?: return null
      var guard = 0
      while (cur.parent != null && guard < 10) {
        val next = chapterById[cur.parent] ?: break
        cur = next
        guard++
      }
      return cur
    }

    return data.articles.map { article ->
      val chapitre = article.idChapitre?.let { chapterById[it] }
      val rootChap = findRootChapter(chapitre)
      val specialtyId =
        rootChap?.let { "ch_${it.id}" }?.takeIf { rootSpecialtyById.containsKey(it) }
          ?: specialties.firstOrNull()?.id
          ?: ""
      val subChapterName =
        if (chapitre != null && rootChap != null && chapitre.id != rootChap.id) chapitre.nom else ""

      val titre = article.titre?.takeIf { it.isNotBlank() } ?: "Article ${article.id}"
      val pages =
        when {
          article.pre != null && article.der != null && article.pre == article.der -> "${article.pre}"
          article.pre != null && article.der != null -> "${article.pre}-${article.der}"
          article.pre != null -> "${article.pre}"
          else -> ""
        }

      val plainBlocks =
        (article.brut ?: "")
          .lineSequence()
          .map { it.trim() }
          .filter { it.isNotBlank() }
          .take(10)
          .mapIndexed { idx, line -> ProtocolBlock(id = "b_${article.id}_$idx", text = line) }
          .toList()

      val keywords =
        articleMotsByArticle[article.id]
          .orEmpty()
          .mapNotNull { am ->
            val base = motsById[am.idMot]?.let { it.designe?.takeIf(String::isNotBlank) ?: it.mot }
            listOfNotNull(base, am.precisionMot?.takeIf { it.isNotBlank() && !it.equals("none", true) })
              .joinToString(" ")
              .takeIf { it.isNotBlank() }
          }
          .distinct()

      val subtitle =
        buildString {
          if (subChapterName.isNotBlank()) append(subChapterName)
          else if (rootChap != null) append(rootChap.nom)
          if (pages.isNotEmpty()) {
            if (isNotEmpty()) append(" · ")
            append("p. $pages")
          }
        }

      Protocol(
        id = "art_${article.id}",
        specialtyId = specialtyId,
        subchapter = subChapterName,
        title = titre,
        subtitle = subtitle,
        updatedTag = if (pages.isNotEmpty()) "MAPAR 2022 · p. $pages" else "MAPAR 2022",
        sources = listOf("MAPAR 2022" + if (pages.isNotEmpty()) ", p. $pages" else ""),
        keywords = keywords,
        alerts = emptyList(),
        sections =
          if (plainBlocks.isNotEmpty()) listOf(ProtocolSection(id = "s_${article.id}", heading = titre, blocks = plainBlocks))
          else emptyList(),
        diagrams = emptyList(),
        dosageTable = emptyList(),
        linkedDrugIds =
          articleMedsByArticle[article.id]
            .orEmpty()
            .map { "med_${it.idMed}" }
            .distinct(),
        sourceArticleId = article.id,
      )
    }
  }

  val protocols: List<Protocol> by lazy { buildProtocols() }

  private val rawSearchTextByArticleId: Map<Int, String> by lazy {
    data.articles.associate { a ->
      a.id to normalize("${a.titreBrut ?: a.titre ?: ""} ${a.brut ?: ""}")
    }
  }

  private fun buildDrugs(): List<DrugMonograph> {
    val medcomsByMed = data.medcoms.groupBy { it.idMed }
    val articleMedsByMed = data.articleMeds.groupBy { it.idMed }

    return data.meds
      .map { med ->
        val medcomsForMed = medcomsByMed[med.idMed].orEmpty()
        val brandNames = medcomsForMed.mapNotNull { it.nom?.takeIf(String::isNotBlank) }.distinct()
        val medcomIds = medcomsForMed.map { it.idMedcom }.toSet()
        val linkedArticleIds =
          articleMedsByMed[med.idMed]
            .orEmpty()
            .map { "art_${it.idArticle}" }
            .distinct()
        val infRow =
          data.antiinfectieux.firstOrNull {
            it.idMedcom != null && (it.idMedcom in medcomIds || it.idMedcom == med.idMed)
          }
        DrugMonograph(
          id = "med_${med.idMed}",
          dci = med.dci?.takeIf(String::isNotBlank) ?: "Médicament ${med.idMed}",
          brandNames = brandNames,
          therapeuticClass =
            if (infRow != null) "Anti-infectieux"
            else medcomsForMed.mapNotNull { it.labo?.takeIf(String::isNotBlank) }.firstOrNull() ?: "Médicament",
          adultDose = infRow?.adulteAf ?: "",
          adultMax24h = "",
          pediatricDose = infRow?.enfantAf ?: "",
          renal30to15 = infRow?.ir30_15Af ?: "",
          renalUnder15OrHd = infRow?.irInf15HdAf ?: "",
          renalCvvHd = infRow?.irCvvHdAf ?: "",
          dialysable = null,
          dialysableNote = infRow?.renvoisAf ?: "",
          legends = infRow?.priseAf?.let { "Prise : $it" } ?: "",
          sources = linkedArticleIds,
          keywords = emptyList(),
        )
      }
      .sortedBy { normalize(it.dci) }
  }

  val drugs: List<DrugMonograph> by lazy { buildDrugs() }

  private val keywordList: List<KeywordIndexEntry> by lazy {
    val grouped = data.articleMots.groupBy { it.idMot }
    mots
      .mapNotNull { motRow ->
        val links = grouped[motRow.idMot].orEmpty().map { "art_${it.idArticle}" }.distinct()
        if (links.isEmpty()) return@mapNotNull null
        val lbl =
          motRow.designe?.takeIf(String::isNotBlank)
            ?: motRow.mot?.takeIf(String::isNotBlank)
            ?: return@mapNotNull null
        KeywordIndexEntry(idMot = motRow.idMot, label = lbl, articleIds = links)
      }
      .sortedBy { normalize(it.label) }
  }

  fun searchKeywords(query: String): List<KeywordIndexEntry> {
    val needle = normalize(query)
    if (needle.isBlank()) return keywordList
    return keywordList.filter { normalize(it.label).contains(needle) }
  }

  private val antiInfectieuxList: List<AntiInfectieuxEntry> by lazy {
    val medById = data.meds.associateBy { it.idMed }
    val medcomById = data.medcoms.associateBy { it.idMedcom }
    data.antiinfectieux
      .map { row ->
        val mc = row.idMedcom?.let { medcomById[it] }
        val med = mc?.idMed?.let { medById[it] } ?: row.idMedcom?.let { medById[it] }
        val dci = med?.dci?.takeIf(String::isNotBlank) ?: mc?.nom?.takeIf(String::isNotBlank) ?: "Molécule ${row.idAf}"
        val brand = mc?.nom?.takeIf { it.isNotBlank() && !it.equals(dci, ignoreCase = true) } ?: ""
        AntiInfectieuxEntry(
          idAf = row.idAf,
          molecule = dci,
          brandNames = brand,
          adultDose = row.adulteAf?.takeIf(String::isNotBlank) ?: "—",
          pediatricDose = row.enfantAf?.takeIf(String::isNotBlank) ?: "—",
          renal30to15 = row.ir30_15Af?.takeIf(String::isNotBlank) ?: row.insurenalAf?.takeIf(String::isNotBlank) ?: "—",
          renalUnder15OrHd = row.irInf15HdAf?.takeIf(String::isNotBlank) ?: row.dialysableAf?.takeIf(String::isNotBlank) ?: "—",
          renalCvvHd = row.irCvvHdAf?.takeIf(String::isNotBlank) ?: "—",
          notes = row.renvoisAf?.takeIf(String::isNotBlank) ?: "",
          linkedDrugId = med?.let { "med_${it.idMed}" },
        )
      }
      .sortedBy { normalize(it.molecule) }
  }

  fun antiInfectieuxEntries(): List<AntiInfectieuxEntry> = antiInfectieuxList

  fun searchProtocols(query: String): List<Protocol> {
    val needle = normalize(query)
    if (needle.isBlank()) return catalog.protocols
    return catalog.protocols.filter { p ->
      normalize(p.title).contains(needle) ||
        normalize(p.subtitle).contains(needle) ||
        p.keywords.any { normalize(it).contains(needle) } ||
        (p.sourceArticleId != null && rawSearchTextByArticleId[p.sourceArticleId].orEmpty().contains(needle))
    }
  }

  fun searchDrugs(query: String): List<DrugMonograph> {
    val needle = normalize(query)
    if (needle.isBlank()) return catalog.drugs
    return catalog.drugs.filter { drug ->
      normalize(drug.dci).contains(needle) ||
        normalize(drug.therapeuticClass).contains(needle) ||
        drug.brandNames.any { normalize(it).contains(needle) }
    }
  }

  fun antiInfectieux(): List<Protocol> {
    return antiInfectieuxList.map { entry ->
      Protocol(
        id = "af_${entry.idAf}",
        specialtyId = specialties.firstOrNull()?.id ?: "",
        subchapter = "Anti-infectieux",
        title = if (entry.brandNames.isNotBlank()) "${entry.molecule} (${entry.brandNames})" else entry.molecule,
        subtitle = "Adulte : ${entry.adultDose} | Enfant : ${entry.pediatricDose}",
        updatedTag = "MAPAR 2022",
        sources = listOf("MAPAR 2022 · Anti-infectieux"),
        keywords = listOf(entry.molecule, entry.brandNames).filter { it.isNotBlank() },
        alerts = emptyList(),
        sections =
          listOf(
            ProtocolSection(
              id = "af_${entry.idAf}_s",
              heading = entry.molecule,
              blocks =
                listOf(
                  ProtocolBlock(id = "af_${entry.idAf}_b1", text = "Adulte : ${entry.adultDose}"),
                  ProtocolBlock(id = "af_${entry.idAf}_b2", text = "Enfant : ${entry.pediatricDose}"),
                  ProtocolBlock(id = "af_${entry.idAf}_b3", text = "IR 30–15 mL/min : ${entry.renal30to15}"),
                  ProtocolBlock(id = "af_${entry.idAf}_b4", text = "IR < 15 / HD : ${entry.renalUnder15OrHd}"),
                  ProtocolBlock(id = "af_${entry.idAf}_b5", text = "CVVHD : ${entry.renalCvvHd}"),
                  ProtocolBlock(id = "af_${entry.idAf}_b6", text = "Renvois : ${entry.notes.ifBlank { "—" }}"),
                ),
            )
          ),
        diagrams = emptyList(),
        dosageTable = emptyList(),
        linkedDrugIds = listOfNotNull(entry.linkedDrugId),
      )
    }
  }

  private fun iconForChapterName(name: String, index: Int): String {
    val n = normalize(name)
    return when {
      "urgence" in n && "reanim" !in n -> "emergency"
      "locoregion" in n || "alr" in n -> "nerve"
      "obstetr" in n -> "obstetrics"
      "reanim" in n -> "icu"
      "douleur" in n -> "pain"
      "pediatr" in n -> "pediatrics"
      "anesthes" in n -> "airway"
      else -> SPECIALTY_ICONS[index % SPECIALTY_ICONS.size]
    }
  }

  private fun normalize(input: String): String {
    val decomposed = Normalizer.normalize(input.trim().lowercase(), Normalizer.Form.NFD)
    return Pattern.compile("\\p{InCombiningDiacriticalMarks}+").matcher(decomposed).replaceAll("")
  }

  companion object {
    private val SPECIALTY_COLORS = listOf("#F34A6B", "#129FCA", "#B15594", "#E28921", "#22B87A", "#6C63D9", "#EC6B56")
    private val SPECIALTY_ICONS = listOf("emergency", "airway", "nerve", "obstetrics", "icu", "pain", "pediatrics")
  }
}
