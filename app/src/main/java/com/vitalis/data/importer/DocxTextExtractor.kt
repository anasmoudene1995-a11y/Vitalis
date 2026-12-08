package com.vitalis.data.importer

import android.content.Context
import android.net.Uri
import android.util.Xml
import org.xmlpull.v1.XmlPullParser
import java.io.InputStream
import java.util.Locale
import java.util.zip.ZipInputStream

/**
 * Un .docx est une archive ZIP : on lit word/document.xml (corps) et
 * docProps/core.xml (titre). Aucun convertisseur externe n'est nécessaire.
 */
class DocxTextExtractor : DocumentExtractor {

    override fun supports(fileName: String, mimeType: String?): Boolean =
        FileTypes.isDocx(fileName, mimeType)

    override fun extract(context: Context, uri: Uri): ExtractedDocument {
        var body: List<Paragraph> = emptyList()
        var title = ""

        context.contentResolver.openInputStream(uri)?.use { input ->
            val zip = ZipInputStream(input)
            var entry = zip.nextEntry
            while (entry != null) {
                when (entry.name) {
                    "word/document.xml" -> body = readBody(zip)
                    "docProps/core.xml" -> title = readCoreTitle(zip)
                }
                zip.closeEntry()
                entry = zip.nextEntry
            }
        }

        val pages = ArrayList<ExtractedPage>()
        val buffer = StringBuilder()
        var section: String? = null
        var pageNumber = 0

        fun flush() {
            val text = TextCleaner.clean(buffer.toString())
            if (text.isNotBlank()) {
                pageNumber += 1
                pages.add(ExtractedPage(pageNumber, text, section))
            }
            buffer.setLength(0)
        }

        for (paragraph in body) {
            if (paragraph.headingLevel != null) {
                flush()
                section = paragraph.text
                buffer.append(paragraph.text).append("\n\n")
            } else {
                buffer.append(paragraph.text).append("\n\n")
                if (buffer.length > 2600) flush()
            }
        }
        flush()

        return ExtractedDocument(
            title = title,
            pages = pages,
            charCount = pages.sumOf { it.text.length },
        )
    }

    private data class Paragraph(val text: String, val headingLevel: Int?)

    private fun readBody(input: InputStream): List<Paragraph> {
        val parser = Xml.newPullParser()
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, true)
        parser.setInput(input, "UTF-8")

        val paragraphs = ArrayList<Paragraph>()
        val buffer = StringBuilder()
        var style: String? = null
        var inParagraph = false

        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> when (parser.name) {
                    "p" -> {
                        inParagraph = true
                        buffer.setLength(0)
                        style = null
                    }
                    "pStyle" -> style = attributeValue(parser, "val")
                    "t" -> if (inParagraph) buffer.append(readElementText(parser))
                    "tab" -> if (inParagraph) buffer.append(' ')
                    "br", "cr" -> if (inParagraph) buffer.append(' ')
                }
                XmlPullParser.END_TAG -> if (parser.name == "p" && inParagraph) {
                    val text = buffer.toString().trim()
                    if (text.isNotEmpty()) paragraphs.add(Paragraph(text, headingLevel(style)))
                    inParagraph = false
                }
            }
            event = parser.next()
        }
        return paragraphs
    }

    private fun readCoreTitle(input: InputStream): String {
        val parser = Xml.newPullParser()
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, true)
        parser.setInput(input, "UTF-8")
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG && parser.name == "title") {
                val value = readElementText(parser).trim()
                if (value.isNotEmpty()) return value
            }
            event = parser.next()
        }
        return ""
    }

    /** Lit le contenu texte d'un élément sans planter sur un élément vide. */
    private fun readElementText(parser: XmlPullParser): String {
        val depth = parser.depth
        val text = StringBuilder()
        var event = parser.next()
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.END_TAG && parser.depth == depth) break
            if (event == XmlPullParser.TEXT) text.append(parser.text)
            event = parser.next()
        }
        return text.toString()
    }

    private fun attributeValue(parser: XmlPullParser, localName: String): String? {
        // FEATURE_PROCESS_NAMESPACES : getAttributeName renvoie déjà le nom local
        for (index in 0 until parser.attributeCount) {
            if (parser.getAttributeName(index) == localName) {
                return parser.getAttributeValue(index)
            }
        }
        return null
    }

    private fun headingLevel(style: String?): Int? {
        if (style.isNullOrBlank()) return null
        val value = style.lowercase(Locale.ROOT).replace(" ", "")
        return when {
            value == "title" || value == "titre" || value == "heading1" || value == "titre1" -> 1
            value.startsWith("heading") || value.startsWith("titre") -> 2
            else -> null
        }
    }
}
