package com.vitalis.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.room.withTransaction
import com.vitalis.core.text.Snippet
import com.vitalis.core.text.TextNormalizer
import com.vitalis.data.db.DocumentEntity
import com.vitalis.data.db.PassageEntity
import com.vitalis.data.db.PassageFtsEntity
import com.vitalis.data.db.VitalisDatabase
import com.vitalis.data.importer.Chunker
import com.vitalis.data.importer.DocxTextExtractor
import com.vitalis.data.importer.DocumentExtractor
import com.vitalis.data.importer.ExtractedDocument
import com.vitalis.data.importer.FileTypes
import com.vitalis.data.importer.PackImporter
import com.vitalis.data.importer.PdfTextExtractor
import com.vitalis.data.importer.PlainTextExtractor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.security.MessageDigest
import java.util.UUID

data class SearchHit(
    val documentId: String,
    val docTitle: String,
    val docSource: String,
    val docCategory: String,
    val pageNumber: Int,
    val sectionTitle: String?,
    val ordinal: Int,
    val snippet: Snippet,
)

sealed interface ImportOutcome {
    data class Imported(val documentId: String, val title: String, val passages: Int) : ImportOutcome
    data class Duplicate(val title: String) : ImportOutcome
    data class Scanned(val title: String) : ImportOutcome
    data class Unsupported(val fileName: String) : ImportOutcome
    data class Failed(val fileName: String, val message: String) : ImportOutcome
}

sealed interface PackOutcome {
    data class Imported(
        val documents: Int,
        val passages: Int,
        val figures: Int,
        val edition: Int,
    ) : PackOutcome

    data class AlreadyImported(val source: String) : PackOutcome
    data class Failed(val message: String) : PackOutcome
}

/**
 * Point d'entrée unique pour la bibliothèque documentaire : import, indexation,
 * recherche plein texte et métadonnées. Tout est local, aucun réseau.
 */
class LibraryRepository(
    context: Context,
    private val db: VitalisDatabase,
) {
    private val appContext = context.applicationContext
    private val extractors: List<DocumentExtractor> = listOf(
        PdfTextExtractor(),
        DocxTextExtractor(),
        PlainTextExtractor(),
    )

    val documents: Flow<List<DocumentEntity>> = db.documentDao().observeAll()
    val favorites: Flow<List<DocumentEntity>> = db.documentDao().observeFavorites()
    val recent: Flow<List<DocumentEntity>> = db.documentDao().observeRecent(8)
    val categories: Flow<List<String>> = db.documentDao().observeCategories()
    val documentCount: Flow<Int> = db.documentDao().observeCount()

    // ---------------------------------------------------------------- lecture

    suspend fun document(id: String): DocumentEntity? = db.documentDao().byId(id)

    suspend fun passages(documentId: String): List<PassageEntity> =
        withContext(Dispatchers.IO) { db.passageDao().byDocument(documentId) }

    suspend fun markOpened(id: String) {
        db.documentDao().touch(id, System.currentTimeMillis())
    }

    suspend fun toggleFavorite(id: String) {
        val document = db.documentDao().byId(id) ?: return
        val now = System.currentTimeMillis()
        db.documentDao().setFavorite(id, !document.isFavorite, if (document.isFavorite) 0L else now)
    }

    suspend fun updateMetadata(id: String, title: String, source: String, category: String) {
        db.documentDao().updateMetadata(id, title.trim(), source.trim(), category.trim())
        db.ftsDao().deleteForDocument(id)
        reindex(id)
    }

    suspend fun delete(id: String) = withContext(Dispatchers.IO) {
        db.withTransaction {
            db.ftsDao().deleteForDocument(id)
            db.passageDao().deleteForDocument(id)
            db.documentDao().delete(id)
        }
    }

    // -------------------------------------------------------------- recherche

    suspend fun search(rawQuery: String, limit: Int = 80): List<SearchHit> {
        val match = TextNormalizer.toMatchQuery(rawQuery) ?: return emptyList()
        val tokens = TextNormalizer.tokens(rawQuery)
        return withContext(Dispatchers.IO) {
            db.ftsDao().search(match, limit).map { row ->
                SearchHit(
                    documentId = row.documentId,
                    docTitle = row.docTitle,
                    docSource = row.docSource,
                    docCategory = row.docCategory,
                    pageNumber = row.pageNumber,
                    sectionTitle = row.sectionTitle,
                    ordinal = row.ordinal,
                    snippet = TextNormalizer.snippet(row.text, tokens),
                )
            }
        }
    }

    // ----------------------------------------------------------------- import

    suspend fun import(
        uris: List<Uri>,
        onProgress: (index: Int, total: Int, fileName: String) -> Unit = { _, _, _ -> },
    ): List<ImportOutcome> = withContext(Dispatchers.IO) {
        val outcomes = ArrayList<ImportOutcome>(uris.size)
        uris.forEachIndexed { index, uri ->
            val fileName = displayName(uri) ?: "document-${index + 1}"
            onProgress(index, uris.size, fileName)
            outcomes.add(importSingle(uri, fileName))
        }
        outcomes
    }

    private suspend fun importSingle(uri: Uri, fileName: String): ImportOutcome {
        val mime = appContext.contentResolver.getType(uri)
        if (FileTypes.isLegacyDoc(fileName)) {
            return ImportOutcome.Failed(fileName, "Format .doc non pris en charge. Enregistrez le fichier en .docx ou .pdf.")
        }
        val extractor = extractors.firstOrNull { it.supports(fileName, mime) }
            ?: return ImportOutcome.Unsupported(fileName)

        val hash = runCatching { sha256(uri) }.getOrNull()
            ?: return ImportOutcome.Failed(fileName, "Fichier illisible")

        db.documentDao().byHash(hash)?.let { existing ->
            return ImportOutcome.Duplicate(existing.title)
        }

        val extracted: ExtractedDocument = runCatching { extractor.extract(appContext, uri) }
            .getOrElse { error ->
                return ImportOutcome.Failed(fileName, error.message ?: "Extraction impossible")
            }

        val chunks = Chunker.chunk(extracted.pages)
        val charCount = extracted.charCount
        val title = extracted.title.ifBlank { cleanTitle(fileName) }

        if (charCount < 60 || chunks.isEmpty()) {
            // PDF scanné : on garde une trace dans la bibliothèque pour prévenir l'utilisateur.
            val id = UUID.randomUUID().toString()
            db.documentDao().insert(
                DocumentEntity(
                    id = id,
                    title = title,
                    source = guessSource(fileName),
                    category = guessCategory(title),
                    fileName = fileName,
                    mimeType = mime.orEmpty(),
                    hash = hash,
                    pageCount = extracted.pages.size,
                    charCount = charCount,
                    passageCount = 0,
                    hasText = false,
                    importedAt = System.currentTimeMillis(),
                ),
            )
            return ImportOutcome.Scanned(title)
        }

        val id = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        val source = guessSource(fileName)
        val category = guessCategory(title)
        val ftsContext = TextNormalizer.fold(listOf(title, source, category).joinToString(" "))

        db.withTransaction {
            db.documentDao().insert(
                DocumentEntity(
                    id = id,
                    title = title,
                    source = source,
                    category = category,
                    fileName = fileName,
                    mimeType = mime.orEmpty(),
                    hash = hash,
                    pageCount = extracted.pages.count { it.text.isNotBlank() },
                    charCount = charCount,
                    passageCount = chunks.size,
                    hasText = true,
                    importedAt = now,
                ),
            )

            val passages = chunks.map { chunk ->
                PassageEntity(
                    documentId = id,
                    pageNumber = chunk.pageNumber,
                    sectionTitle = chunk.section,
                    ordinal = chunk.ordinal,
                    text = chunk.text,
                )
            }
            val ids = db.passageDao().insertAll(passages)

            val ftsRows = ids.mapIndexed { index, rowId ->
                val chunk = chunks[index]
                PassageFtsEntity(
                    rowId = rowId,
                    body = TextNormalizer.fold(chunk.text),
                    heading = TextNormalizer.fold(chunk.section.orEmpty()),
                    context = ftsContext,
                )
            }
            db.ftsDao().insertAll(ftsRows)
        }

        return ImportOutcome.Imported(id, title, chunks.size)
    }

    private suspend fun reindex(documentId: String) {
        val document = db.documentDao().byId(documentId) ?: return
        val passages = db.passageDao().byDocument(documentId)
        val context = TextNormalizer.fold(
            listOf(document.title, document.source, document.category).joinToString(" "),
        )
        db.ftsDao().insertAll(
            passages.map { passage ->
                PassageFtsEntity(
                    rowId = passage.id,
                    body = TextNormalizer.fold(passage.text),
                    heading = TextNormalizer.fold(passage.sectionTitle.orEmpty()),
                    context = context,
                )
            },
        )
    }

    // ------------------------------------------------------------------- pack

    /**
     * Import d'un pack de protocoles (zip, schema vitalis-pack/1).
     * Un seul pack : une seconde importation est refusee pour eviter les doublons.
     */
    suspend fun importPack(
        uri: Uri,
        onProgress: (current: Int, total: Int, label: String) -> Unit = { _, _, _ -> },
    ): PackOutcome = withContext(Dispatchers.IO) {
        val deja = db.documentDao().byKind("PROTOCOL")
        if (deja.isNotEmpty()) {
            return@withContext PackOutcome.AlreadyImported(deja.first().source)
        }

        onProgress(0, 1, "Lecture du pack…")
        val pack = runCatching { PackImporter(appContext).read(uri) }
            .getOrElse { error ->
                return@withContext PackOutcome.Failed(error.message ?: "Lecture impossible")
            }

        if (pack.docs.isEmpty()) {
            return@withContext PackOutcome.Failed("Pack vide : aucun chapitre trouvé")
        }

        val now = System.currentTimeMillis()
        var inserted = 0

        try {
            db.withTransaction {
                pack.docs.forEachIndexed { index, doc ->
                    onProgress(index + 1, pack.docs.size, doc.title)
                    val documentId = "pack-${pack.edition}-${doc.id}"
                    val hash = "pack-${pack.edition}-${doc.id}"

                    db.documentDao().insert(
                        DocumentEntity(
                            id = documentId,
                            title = doc.title,
                            source = pack.source,
                            category = doc.category,
                            year = pack.edition.takeIf { it > 0 },
                            fileName = "${doc.title}.pack",
                            mimeType = "application/vnd.vitalis.pack",
                            hash = hash,
                            pageCount = doc.chunks.size,
                            charCount = doc.chunks.sumOf { it.text.length },
                            passageCount = doc.chunks.size,
                            hasText = true,
                            kind = "PROTOCOL",
                            bodyHtml = doc.bodyHtml,
                            importedAt = now,
                        ),
                    )

                    val passages = doc.chunks.map { chunk ->
                        PassageEntity(
                            documentId = documentId,
                            pageNumber = 0,
                            sectionTitle = chunk.section,
                            ordinal = chunk.ord,
                            text = chunk.text.ifBlank { chunk.section },
                            indexText = chunk.indexText.ifBlank { chunk.text },
                        )
                    }
                    val ids = db.passageDao().insertAll(passages)
                    val contextLabel = TextNormalizer.fold(
                        listOf(doc.title, doc.section, pack.source).joinToString(" "),
                    )
                    db.ftsDao().insertAll(
                        ids.mapIndexed { i, rowId ->
                            val passage = passages[i]
                            PassageFtsEntity(
                                rowId = rowId,
                                body = TextNormalizer.fold(passage.indexText ?: passage.text),
                                heading = TextNormalizer.fold(passage.sectionTitle.orEmpty()),
                                context = contextLabel,
                            )
                        },
                    )
                    inserted += passages.size
                }
            }
        } catch (error: Throwable) {
            return@withContext PackOutcome.Failed(error.message ?: "Import interrompu")
        }

        PackOutcome.Imported(
            documents = pack.docs.size,
            passages = inserted,
            figures = pack.figureCount,
            edition = pack.edition,
        )
    }

    // ------------------------------------------------------------------ utils

    private fun displayName(uri: Uri): String? {
        val resolver = appContext.contentResolver
        val cursor = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
        if (cursor != null) {
            try {
                if (cursor.moveToFirst()) {
                    val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (index >= 0) {
                        val name = cursor.getString(index)
                        if (!name.isNullOrBlank()) return name
                    }
                }
            } finally {
                cursor.close()
            }
        }
        return uri.lastPathSegment?.substringAfterLast('/')
    }

    private fun sha256(uri: Uri): String {
        val digest = MessageDigest.getInstance("SHA-256")
        appContext.contentResolver.openInputStream(uri)?.use { input ->
            val buffer = ByteArray(16 * 1024)
            while (true) {
                val read = input.read(buffer)
                if (read <= 0) break
                digest.update(buffer, 0, read)
            }
        } ?: throw IllegalStateException("Flux illisible")
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    private fun cleanTitle(fileName: String): String =
        fileName.substringBeforeLast('.')
            .replace('_', ' ')
            .replace(Regex("\\s+"), " ")
            .trim()
            .ifBlank { "Document sans titre" }

    private fun guessSource(fileName: String): String {
        val upper = fileName.uppercase()
        val known = listOf("SFAR", "SRLF", "HAS", "ESA", "GIFREC", "SFMU", "SPLF", "SFC", "ANSM")
        return known.firstOrNull { upper.contains(it) } ?: "Perso"
    }

    private fun guessCategory(text: String): String {
        val value = text.lowercase()
        val rules = linkedMapOf(
            "Sepsis" to listOf("sepsis", "septique", "choc septique"),
            "SDRA" to listOf("sdra", "ards", "détresse respiratoire"),
            "Ventilation" to listOf("ventilation", "vni", "intubation", "extubation"),
            "Hémodynamique" to listOf("choc", "hémodynamique", "vasopresseur", "noradrénaline"),
            "Neurologie" to listOf("neuro", "avc", "coma", "sédation", "delirium"),
            "Arrêt cardiaque" to listOf("arrêt cardiaque", "rcp", "réanimation cardio"),
            "Infectiologie" to listOf("antibiotique", "antibiothérapie", "infection"),
            "Transfusion" to listOf("transfusion", "sang", "plaquette"),
            "Rein" to listOf("insuffisance rénale", "épuration", "dialyse"),
            "Métabolique" to listOf("natrémie", "kaliémie", "acidose", "glycémie"),
        )
        return rules.entries.firstOrNull { entry -> entry.value.any { value.contains(it) } }?.key
            ?: "Général"
    }
}
