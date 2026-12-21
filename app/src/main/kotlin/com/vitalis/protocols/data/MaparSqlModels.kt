package com.vitalis.protocols.data

import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import kotlinx.serialization.Serializable

// =====================================================================
// Modèles issus des tables SQLite MAPAR (édition 2022 par défaut)
// =====================================================================

@Serializable
data class Chapter(
  val id: Int,
  val parent: Int?,
  val ordre: Int,
  val nom: String,
)

@Serializable
data class ArticleRow(
  val id: Int,
  val idChapitre: Int?,
  val hashkey: String = "",
  val ordre: Int?,
  val titre: String?,
  val titreBrut: String? = null,
  val brut: String? = null,
  val texte: String? = null,
  val pre: Int? = null,
  val der: Int? = null,
)

@Serializable
data class TableRow(
  val id: Int,
  val nom: String?,
  val titre: String?,
  val contenu: String?,
)

@Serializable
data class FigureRow(
  val id: Int,
  val nom: String?,
  val contenu: String?,
)

@Serializable
data class AntiInfectieuxRow(
  val idAf: Int,
  val idMedcom: Int?,
  val adulteAf: String? = null,
  val enfantAf: String? = null,
  val priseAf: String? = null,
  val insurenalAf: String? = null,
  val dialysableAf: String? = null,
  val ir30_15Af: String? = null,
  val irInf15HdAf: String? = null,
  val irCvvHdAf: String? = null,
  val renvoisAf: String? = null,
)

@Serializable
data class MedRow(
  val idMed: Int,
  val dci: String?,
)

@Serializable
data class MedcomRow(
  val idMedcom: Int,
  val idMed: Int?,
  val nom: String?,
  val labo: String?,
  val forme: String?,
)

@Serializable
data class MotRow(
  val idMot: Int,
  val mot: String?,
  val designe: String?,
)

@Serializable
data class ArticleMotRow(
  val idArticle: Int,
  val idMot: Int,
  val precisionMot: String?,
)

@Serializable
data class ArticleMedRow(
  val idArticle: Int,
  val idMed: Int,
  val precisionMed: String?,
)

// =====================================================================
// Données MAPAR chargées depuis SQLite
// =====================================================================

@Serializable
data class MaparData(
  val chapters: List<Chapter>,
  val articles: List<ArticleRow>,
  val tables: List<TableRow>,
  val figures: List<FigureRow>,
  val antiinfectieux: List<AntiInfectieuxRow>,
  val meds: List<MedRow>,
  val medcoms: List<MedcomRow>,
  val articleMeds: List<ArticleMedRow>,
  val articleMots: List<ArticleMotRow>,
)

// =====================================================================
// Helpers de lecture Cursor robustes (gèrent les colonnes absentes selon l'édition)
// =====================================================================

private fun Cursor.optString(col: String): String? {
  val i = getColumnIndex(col)
  return if (i < 0 || isNull(i)) null else getString(i)
}

private fun Cursor.optInt(col: String): Int? {
  val i = getColumnIndex(col)
  return if (i < 0 || isNull(i)) null else getInt(i)
}

private inline fun <T> Cursor.mapRows(transform: (Cursor) -> T): List<T> {
  val out = ArrayList<T>(count.coerceAtLeast(0))
  while (moveToNext()) {
    out.add(transform(this))
  }
  return out
}

fun Cursor.mapChapter(): Chapter =
  Chapter(
    id = optInt("id_chapitre") ?: 0,
    parent = optInt("parent_chapitre")?.takeIf { it > 0 },
    ordre = optInt("ordre_chapitre") ?: 0,
    nom = optString("nom_chapitre") ?: "",
  )

fun Cursor.mapArticle(): ArticleRow =
  ArticleRow(
    id = optInt("id_article") ?: 0,
    idChapitre = optInt("id_chapitre")?.takeIf { it > 0 },
    hashkey = optString("hashkey_article") ?: "",
    ordre = optInt("ordre_article"),
    titre = optString("titre_article"),
    titreBrut = optString("titrebrut_article"),
    brut = optString("brut_article"),
    texte = optString("texte_article"),
    pre = optInt("prempage_article")?.takeIf { it > 0 },
    der = optInt("derpage_article")?.takeIf { it > 0 },
  )

fun Cursor.mapTable(): TableRow =
  TableRow(
    id = optInt("id_tableau") ?: 0,
    nom = optString("nom_tableau"),
    titre = optString("titre_tableau"),
    contenu = optString("contenu_tableau"),
  )

fun Cursor.mapFigure(): FigureRow =
  FigureRow(
    id = optInt("id_figure") ?: 0,
    nom = optString("nom_figure"),
    contenu = optString("contenu_figure"),
  )

fun Cursor.mapAntiInfectieux(): AntiInfectieuxRow =
  AntiInfectieuxRow(
    idAf = optInt("id_af") ?: 0,
    idMedcom = optInt("id_medcom")?.takeIf { it > 0 },
    adulteAf = optString("adulte_af"),
    enfantAf = optString("enfant_af"),
    priseAf = optString("prise_af"),
    insurenalAf = optString("insurenal_af"),
    dialysableAf = optString("dialysable_af"),
    ir30_15Af = optString("ir_30_15_af"),
    irInf15HdAf = optString("ir_inf15_hd_af"),
    irCvvHdAf = optString("ir_cvvhd_af"),
    renvoisAf = optString("renvois_af"),
  )

fun Cursor.mapMed(): MedRow =
  MedRow(
    idMed = optInt("id_med") ?: 0,
    dci = optString("dci_med"),
  )

fun Cursor.mapMedcom(): MedcomRow =
  MedcomRow(
    idMedcom = optInt("id_medcom") ?: 0,
    idMed = optInt("id_med")?.takeIf { it > 0 },
    nom = optString("nom_medcom"),
    labo = optString("labo_medcom"),
    forme = optString("forme_medcom"),
  )

fun Cursor.mapMot(): MotRow =
  MotRow(
    idMot = optInt("id_mot") ?: 0,
    mot = optString("mot_mot"),
    designe = optString("designe_mot"),
  )

fun Cursor.mapArticleMed(): ArticleMedRow =
  ArticleMedRow(
    idArticle = optInt("id_article") ?: 0,
    idMed = optInt("id_med") ?: 0,
    precisionMed = optString("precision_med"),
  )

fun Cursor.mapArticleMot(): ArticleMotRow =
  ArticleMotRow(
    idArticle = optInt("id_article") ?: 0,
    idMot = optInt("id_mot") ?: 0,
    precisionMot = optString("precision_mot"),
  )

// =====================================================================
// Requêtes SQL explicites (robustes selon les colonnes présentes par édition)
// =====================================================================

fun SQLiteDatabase.queryChapter(): List<Chapter> =
  rawQuery(
      "SELECT id_chapitre, parent_chapitre, ordre_chapitre, nom_chapitre FROM art_chapitre ORDER BY ordre_chapitre, id_chapitre",
      null,
    )
    .use { c -> c.mapRows { it.mapChapter() } }

fun SQLiteDatabase.queryArticle(): List<ArticleRow> {
  val cols =
    arrayOf(
      "id_article",
      "id_chapitre",
      "hashkey_article",
      "ordre_article",
      "titre_article",
      "titrebrut_article",
      "brut_article",
      "prempage_article",
      "derpage_article",
    )
  val present = cols.filter { columnExists(this, "art_article", it) }.joinToString(", ")
  return rawQuery(
      "SELECT $present FROM art_article ORDER BY id_chapitre, ordre_article, id_article",
      null,
    )
    .use { c -> c.mapRows { it.mapArticle() } }
}

fun SQLiteDatabase.queryTable(): List<TableRow> {
  val cols = arrayOf("id_tableau", "nom_tableau", "titre_tableau")
  val present = cols.filter { columnExists(this, "art_tableau", it) }.joinToString(", ")
  return rawQuery("SELECT $present FROM art_tableau ORDER BY id_tableau", null).use { c ->
    c.mapRows { it.mapTable() }
  }
}

fun SQLiteDatabase.queryFigure(): List<FigureRow> =
  rawQuery("SELECT id_figure, nom_figure FROM art_figure ORDER BY id_figure", null)
    .use { c -> c.mapRows { it.mapFigure() } }

fun SQLiteDatabase.queryArticleText(articleId: Int): String? =
  queryLargeTextChunked("art_article", "id_article", "texte_article", articleId)

fun SQLiteDatabase.queryTableContent(tableId: Int): String? =
  queryLargeTextChunked("art_tableau", "id_tableau", "contenu_tableau", tableId)

fun SQLiteDatabase.queryFigureContent(figureId: Int): String? =
  queryLargeTextChunked("art_figure", "id_figure", "contenu_figure", figureId)

private fun SQLiteDatabase.queryLargeTextChunked(
  table: String,
  idColumn: String,
  textColumn: String,
  id: Int,
  chunkSize: Int = 350_000,
): String? {
  if (!columnExists(this, table, textColumn)) return null
  val sb = StringBuilder()
  var offset = 1
  val idArg = id.toString()
  while (true) {
    val chunk =
      rawQuery(
          "SELECT substr($textColumn, ?, ?) FROM $table WHERE $idColumn = ?",
          arrayOf(offset.toString(), chunkSize.toString(), idArg),
        )
        .use { c ->
          if (!c.moveToFirst() || c.isNull(0)) null else c.getString(0)
        }
    if (chunk.isNullOrEmpty()) break
    sb.append(chunk)
    val cpCount = chunk.codePointCount(0, chunk.length)
    if (cpCount < chunkSize) break
    offset += cpCount
  }
  return sb.toString().takeIf { it.isNotEmpty() }
}

fun SQLiteDatabase.queryAntiInfectieux(): List<AntiInfectieuxRow> {
  val cols =
    arrayOf(
      "id_af",
      "id_medcom",
      "adulte_af",
      "enfant_af",
      "prise_af",
      "insurenal_af",
      "dialysable_af",
      "ir_30_15_af",
      "ir_inf15_hd_af",
      "ir_cvvhd_af",
      "renvois_af",
    )
  val present = cols.filter { columnExists(this, "antiinfectieux", it) }.joinToString(", ")
  return rawQuery("SELECT $present FROM antiinfectieux ORDER BY id_af", null).use { c ->
    c.mapRows { it.mapAntiInfectieux() }
  }
}

fun SQLiteDatabase.queryMed(): List<MedRow> =
  rawQuery("SELECT id_med, dci_med FROM idx_med ORDER BY dci_med", null).use { c ->
    c.mapRows { it.mapMed() }
  }

fun SQLiteDatabase.queryMedcom(): List<MedcomRow> =
  rawQuery(
      "SELECT id_medcom, id_med, nom_medcom, labo_medcom, forme_medcom FROM idx_medcom ORDER BY nom_medcom",
      null,
    )
    .use { c -> c.mapRows { it.mapMedcom() } }

fun SQLiteDatabase.queryMot(): List<MotRow> =
  rawQuery("SELECT id_mot, mot_mot, designe_mot FROM idx_mot ORDER BY mot_mot", null).use { c ->
    c.mapRows { it.mapMot() }
  }

fun SQLiteDatabase.queryArticleMed(): List<ArticleMedRow> =
  rawQuery(
      "SELECT id_article, id_med, precision_med FROM idx_articlemed ORDER BY id_article, id_med",
      null,
    )
    .use { c -> c.mapRows { it.mapArticleMed() } }

fun SQLiteDatabase.queryArticleMot(): List<ArticleMotRow> =
  rawQuery(
      "SELECT id_article, id_mot, precision_mot FROM idx_articlemot ORDER BY id_article, id_mot",
      null,
    )
    .use { c -> c.mapRows { it.mapArticleMot() } }

private fun columnExists(db: SQLiteDatabase, table: String, column: String): Boolean {
  return db.rawQuery("PRAGMA table_info($table)", null).use { c ->
    val nameCol = c.getColumnIndex("name")
    while (c.moveToNext()) {
      if (nameCol >= 0 && c.getString(nameCol) == column) return true
    }
    false
  }
}
