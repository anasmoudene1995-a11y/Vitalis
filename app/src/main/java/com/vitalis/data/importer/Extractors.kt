package com.vitalis.data.importer

import android.content.Context
import android.net.Uri
import java.io.InputStream

data class ExtractedPage(
    /** 1-based pour les PDF, 0 quand la pagination n'existe pas (DOCX, texte brut). */
    val number: Int,
    val text: String,
    val section: String?,
)

data class ExtractedDocument(
    val title: String,
    val pages: List<ExtractedPage>,
    val charCount: Int,
)

interface DocumentExtractor {
    fun supports(fileName: String, mimeType: String?): Boolean
    fun extract(context: Context, uri: Uri): ExtractedDocument
}

object FileTypes {
    fun extensionOf(fileName: String): String =
        fileName.substringAfterLast('.', "").lowercase()

    fun isPdf(name: String, mime: String?) =
        extensionOf(name) == "pdf" || mime == "application/pdf"

    fun isDocx(name: String, mime: String?) =
        extensionOf(name) == "docx" ||
            mime == "application/vnd.openxmlformats-officedocument.wordprocessingml.document"

    fun isText(name: String, mime: String?) =
        extensionOf(name) in setOf("txt", "md", "markdown") || mime?.startsWith("text/") == true

    fun isLegacyDoc(name: String) = extensionOf(name) == "doc"
}

/** Nettoyage commun : césures de fin de ligne, espaces multiples, lignes vides en excès. */
internal object TextCleaner {

    fun clean(raw: String): String {
        var text = raw.replace("\r\n", "\n").replace('\r', '\n')
        text = text.replace(Regex("(?<=\\p{L})-\\n(?=\\p{Ll})"), "")
        text = text.replace('\u00A0', ' ')
        text = text.replace(Regex("[ \\t]{2,}"), " ")
        text = text.replace(Regex(" *\\n *"), "\n")
        text = text.replace(Regex("\\n{3,}"), "\n\n")
        return text.trim()
    }

    /**
     * Repère des titres de section dans une page PDF.
     * Heuristique volontairement stricte : ligne courte, sans ponctuation finale,
     * et séparée du reste par une ligne vide.
     */
    fun lastHeading(pageText: String): String? {
        val lines = pageText.split('\n')
        var heading: String? = null
        for (index in lines.indices) {
            val candidate = lines[index].trim()
            if (candidate.length !in 3..70) continue
            if (candidate.last() in ".…;:,") continue
            if (candidate.first().isLowerCase()) continue
            if (candidate.none { it.isLetter() }) continue
            if (candidate.count { it == ' ' } > 12) continue
            if (candidate.contains("  ")) continue
            val previousBlank = index == 0 || lines[index - 1].isBlank()
            val nextBlank = index == lines.lastIndex || lines[index + 1].isBlank()
            if (previousBlank || nextBlank) heading = candidate
        }
        return heading
    }
}

class PlainTextExtractor : DocumentExtractor {

    override fun supports(fileName: String, mimeType: String?): Boolean =
        FileTypes.isText(fileName, mimeType)

    override fun extract(context: Context, uri: Uri): ExtractedDocument {
        val raw = context.contentResolver.openInputStream(uri)?.use { stream: InputStream ->
            stream.bufferedReader().use { it.readText() }
        }.orEmpty()

        val cleaned = TextCleaner.clean(raw)
        // Un saut de page explicite (\f) découpe le document en pages.
        val parts = if (cleaned.contains('\u000C')) cleaned.split('\u000C') else listOf(cleaned)
        val pages = parts.mapIndexed { index, part ->
            val text = part.trim()
            ExtractedPage(
                number = if (parts.size > 1) index + 1 else 0,
                text = text,
                section = TextCleaner.lastHeading(text),
            )
        }.filter { it.text.isNotBlank() }

        return ExtractedDocument(
            title = "",
            pages = pages,
            charCount = pages.sumOf { it.text.length },
        )
    }
}
