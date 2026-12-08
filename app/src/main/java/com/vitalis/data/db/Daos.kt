package com.vitalis.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DocumentDao {

    @Query("SELECT * FROM document ORDER BY importedAt DESC")
    fun observeAll(): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM document WHERE id = :id")
    suspend fun byId(id: String): DocumentEntity?

    @Query("SELECT * FROM document WHERE hash = :hash LIMIT 1")
    suspend fun byHash(hash: String): DocumentEntity?

    @Query("SELECT * FROM document WHERE isFavorite = 1 ORDER BY favoriteAt DESC")
    fun observeFavorites(): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM document WHERE lastOpenedAt > 0 ORDER BY lastOpenedAt DESC LIMIT :limit")
    fun observeRecent(limit: Int): Flow<List<DocumentEntity>>

    @Query("SELECT DISTINCT category FROM document WHERE category IS NOT NULL ORDER BY category")
    fun observeCategories(): Flow<List<String>>

    @Query("SELECT COUNT(*) FROM document")
    fun observeCount(): Flow<Int>

    @Query("SELECT * FROM document WHERE kind = :kind ORDER BY importedAt DESC")
    suspend fun byKind(kind: String): List<DocumentEntity>

    @Insert
    suspend fun insert(document: DocumentEntity)

    @Query("DELETE FROM document WHERE id = :id")
    suspend fun delete(id: String)

    @Query("UPDATE document SET lastOpenedAt = :at WHERE id = :id")
    suspend fun touch(id: String, at: Long)

    @Query("UPDATE document SET title = :title, source = :source, category = :category WHERE id = :id")
    suspend fun updateMetadata(id: String, title: String, source: String, category: String)

    @Query("UPDATE document SET isFavorite = :favorite, favoriteAt = :at WHERE id = :id")
    suspend fun setFavorite(id: String, favorite: Boolean, at: Long)
}

@Dao
interface PassageDao {

    @Insert
    suspend fun insertAll(passages: List<PassageEntity>): List<Long>

    @Query("SELECT * FROM passage WHERE documentId = :documentId ORDER BY ordinal ASC")
    suspend fun byDocument(documentId: String): List<PassageEntity>

    @Query("DELETE FROM passage WHERE documentId = :documentId")
    suspend fun deleteForDocument(documentId: String)
}

/** Ligne de résultat de recherche, jointe au document parent. */
data class SearchRow(
    val id: Long,
    val documentId: String,
    val pageNumber: Int,
    val sectionTitle: String?,
    val ordinal: Int,
    val text: String,
    val docTitle: String,
    val docSource: String,
    val docCategory: String,
)

@Dao
interface FtsDao {

    @Insert
    suspend fun insertAll(rows: List<PassageFtsEntity>)

    @Query(
        """
        DELETE FROM passage_fts
        WHERE rowid IN (SELECT id FROM passage WHERE documentId = :documentId)
        """,
    )
    suspend fun deleteForDocument(documentId: String)

    @Query(
        """
        SELECT p.id AS id, p.documentId AS documentId, p.pageNumber AS pageNumber,
               p.sectionTitle AS sectionTitle, p.ordinal AS ordinal, p.text AS text,
               d.title AS docTitle, d.source AS docSource, d.category AS docCategory
        FROM passage_fts
        INNER JOIN passage p ON p.id = passage_fts.rowid
        INNER JOIN document d ON d.id = p.documentId
        WHERE passage_fts MATCH :query
        ORDER BY d.importedAt DESC, p.ordinal ASC
        LIMIT :limit
        """,
    )
    suspend fun search(query: String, limit: Int): List<SearchRow>
}
