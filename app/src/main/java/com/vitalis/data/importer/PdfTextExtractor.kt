package com.vitalis.data.importer

import android.content.Context
import android.net.Uri
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import java.io.IOException

/**
 * Extraction du texte couche par couche, page par page.
 * Limite volontaire : un PDF scanné (image seule) ne rend aucun texte — on le signale
 * à l'utilisateur plutôt que d'indexer une page vide.
 */
class PdfTextExtractor : DocumentExtractor {

    override fun supports(fileName: String, mimeType: String?): Boolean =
        FileTypes.isPdf(fileName, mimeType)

    override fun extract(context: Context, uri: Uri): ExtractedDocument {
        PDFBoxResourceLoader.init(context.applicationContext)

        val stream = context.contentResolver.openInputStream(uri)
            ?: throw IOException("Flux illisible")

        return stream.use { input ->
            val pdf = PDDocument.load(input)
            try {
                val title = pdf.documentInformation?.title?.trim().orEmpty()
                val stripper = PDFTextStripper().apply { sortByPosition = true }

                val pages = ArrayList<ExtractedPage>(pdf.numberOfPages)
                var carriedSection: String? = null
                for (number in 1..pdf.numberOfPages) {
                    stripper.startPage = number
                    stripper.endPage = number
                    val raw = runCatching { stripper.getText(pdf) }.getOrDefault("")
                    val text = TextCleaner.clean(raw)
                    if (text.isBlank()) {
                        pages.add(ExtractedPage(number, "", carriedSection))
                        continue
                    }
                    val heading = TextCleaner.lastHeading(text) ?: carriedSection
                    carriedSection = heading
                    pages.add(ExtractedPage(number, text, heading))
                }

                ExtractedDocument(
                    title = title,
                    pages = pages,
                    charCount = pages.sumOf { it.text.length },
                )
            } finally {
                runCatching { pdf.close() }
            }
        }
    }
}
