package com.vitalis.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Fts4
import androidx.room.FtsOptions
import androidx.room.PrimaryKey

@Entity(tableName = "document")
data class DocumentEntity(
    @PrimaryKey val id: String,
    val title: String,
    /** Société savante ou origine : "SFAR", "SRLF", "ESA", "HAS", "Perso"… */
    val source: String = "",
    /** Thème clinique : "Sepsis", "SDRA", "Ventilation"… */
    val category: String = "Général",
    val year: Int? = null,
    val fileName: String,
    val mimeType: String = "",
    val hash: String,
    val pageCount: Int = 0,
    val charCount: Int = 0,
    val passageCount: Int = 0,
    /** false = PDF scanné sans couche texte (non indexable). */
    val hasText: Boolean = true,
    /** "DOC" = import PDF/DOCX, "PROTOCOL" = pack de protocoles. */
    val kind: String = "DOC",
    /** HTML complet d'un chapitre de protocole (figures référencées sur disque). */
    val bodyHtml: String? = null,
    val importedAt: Long = 0L,
    val lastOpenedAt: Long = 0L,
    val isFavorite: Boolean = false,
    val favoriteAt: Long = 0L,
)

@Entity(tableName = "passage")
data class PassageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    @ColumnInfo(index = true) val documentId: String,
    /** 0 = pagination inconnue (DOCX, texte). */
    val pageNumber: Int = 0,
    val sectionTitle: String? = null,
    val ordinal: Int = 0,
    val text: String,
    /** Texte enrichi (mots-clés, molécules) utilisé uniquement par l'index de recherche. */
    val indexText: String? = null,
)

/**
 * Index plein texte autonome (hors "content entity") : on maîtrise le contenu
 * normalisé, ce qui permet une recherche insensible aux accents sans dépendre
 * du tokenizer SQLite.
 */
@Entity(tableName = "passage_fts")
@Fts4(tokenizer = FtsOptions.TOKENIZER_UNICODE61)
data class PassageFtsEntity(
    @PrimaryKey @ColumnInfo(name = "rowid") val rowId: Long,
    val body: String,
    val heading: String,
    val context: String,
)
