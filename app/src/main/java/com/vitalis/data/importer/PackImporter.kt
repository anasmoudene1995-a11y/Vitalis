package com.vitalis.data.importer

import android.content.Context
import android.net.Uri
import android.util.JsonReader
import android.util.JsonToken
import java.io.BufferedInputStream
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.InputStreamReader
import java.nio.charset.StandardCharsets
import java.util.zip.ZipInputStream

/**
 * Import d'un pack de protocoles (schema vitalis-pack/1).
 *
 * Lecture en flux via [JsonReader] : un pack de 40 Mo ne consomme que quelques Mo de RAM.
 * Les figures SVG sont ecrites sur disque au fil de l'eau, les tableaux (2 Mo) restent en memoire.
 *
 * Cette classe ne fait que lire des donnees ; elle n'interprete aucune instruction
 * embarquee dans le fichier.
 */
class PackImporter(private val context: Context) {

    data class ChunkInput(
        val ord: Int,
        val section: String,
        val articleId: Int,
        val html: String,
        val text: String,
        val indexText: String,
        val figureCount: Int,
    )

    data class DocInput(
        val id: String,
        val title: String,
        val section: String,
        val category: String,
        val chunks: List<ChunkInput>,
        val bodyHtml: String,
    )

    data class PackInput(
        val edition: Int,
        val source: String,
        val docs: List<DocInput>,
        val figureCount: Int,
    )

    @Throws(IOException::class, IllegalArgumentException::class)
    fun read(uri: Uri): PackInput {
        val input = context.contentResolver.openInputStream(uri)
            ?: throw IllegalArgumentException("Fichier illisible")

        val figuresDir = File(context.filesDir, "pack/figures").apply {
            mkdirs()
            listFiles()?.forEach { it.delete() }
        }

        val pack = BufferedInputStream(input).use { buffered ->
            ZipInputStream(buffered).use { zip ->
                var entry = zip.nextEntry
                while (entry != null) {
                    if (entry.name == "pack.json") {
                        return@use readJson(zip, figuresDir)
                    }
                    zip.closeEntry()
                    entry = zip.nextEntry
                }
                null
            }
        }
        return pack ?: throw IllegalArgumentException(
            "Zip invalide : aucun pack.json dedans (format vitalis-pack/1 attendu)",
        )
    }

    private fun readJson(stream: InputStream, figuresDir: File): PackInput {
        val json = JsonReader(InputStreamReader(stream, StandardCharsets.UTF_8))
        val tables = mutableMapOf<String, String>()
        val docs = mutableListOf<DocInput>()
        var edition = 0
        var source = ""

        try {
            json.isLenient = true
            json.beginObject()
            while (json.hasNext()) {
                when (json.nextName()) {
                    "edition" -> edition = nextIntOrString(json)
                    "source" -> source = json.nextString()
                    "figures" -> readFigures(json, figuresDir)
                    "tables" -> readTables(json, tables)
                    "documents" -> {
                        json.beginArray()
                        while (json.hasNext()) docs.add(readDoc(json, tables))
                        json.endArray()
                    }
                    else -> json.skipValue()
                }
            }
            json.endObject()
        } finally {
            runCatching { json.close() }
        }

        return PackInput(
            edition = edition,
            source = source,
            docs = docs,
            figureCount = figuresDir.listFiles()?.size ?: 0,
        )
    }

    private fun nextIntOrString(json: JsonReader): Int =
        if (json.peek() == JsonToken.NUMBER) {
            json.nextLong().toInt()
        } else {
            json.nextString().toIntOrNull() ?: 0
        }

    private fun readFigures(json: JsonReader, figuresDir: File) {
        json.beginObject()
        while (json.hasNext()) {
            val name = sanitizeName(json.nextName())
            val svg = json.nextString()
            if (name.isNotEmpty()) {
                File(figuresDir, "$name.svg").writeText(svg, StandardCharsets.UTF_8)
            } else {
                json.skipValue()
            }
        }
        json.endObject()
    }

    private fun readTables(json: JsonReader, tables: MutableMap<String, String>) {
        json.beginObject()
        while (json.hasNext()) {
            tables[sanitizeName(json.nextName())] = json.nextString()
        }
        json.endObject()
    }

    private fun readDoc(json: JsonReader, tables: Map<String, String>): DocInput {
        var id = ""
        var title = ""
        var section = ""
        var category = ""
        val chunks = mutableListOf<ChunkInput>()
        val body = StringBuilder()

        json.beginObject()
        while (json.hasNext()) {
            when (json.nextName()) {
                "id" -> id = json.nextString()
                "title" -> title = json.nextString()
                "section" -> section = json.nextString()
                "category" -> category = json.nextString()
                "chunks" -> {
                    json.beginArray()
                    while (json.hasNext()) chunks.add(readChunk(json, tables))
                    json.endArray()
                }
                else -> json.skipValue()
            }
        }
        json.endObject()

        chunks.forEach { c ->
            body.append("<h2 id=\"a").append(c.articleId).append("\">")
                .append(escapeHtml(c.section)).append("</h2>\n")
                .append(c.html).append("\n<hr/>\n")
        }

        return DocInput(
            id = id,
            title = title,
            section = section,
            category = category,
            chunks = chunks,
            bodyHtml = body.toString(),
        )
    }

    private fun readChunk(json: JsonReader, tables: Map<String, String>): ChunkInput {
        var ord = 0
        var section = ""
        var articleId = 0
        var html = ""
        var text = ""
        var indexText = ""
        val figures = mutableListOf<String>()
        val tableNames = mutableListOf<String>()

        json.beginObject()
        while (json.hasNext()) {
            when (json.nextName()) {
                "ord" -> ord = nextIntOrString(json)
                "section" -> section = json.nextString()
                "article_id" -> articleId = nextIntOrString(json)
                "html" -> html = json.nextString()
                "text" -> text = json.nextString()
                "index" -> indexText = json.nextString()
                "figures" -> {
                    json.beginArray()
                    while (json.hasNext()) figures.add(json.nextString())
                    json.endArray()
                }
                "tables" -> {
                    json.beginArray()
                    while (json.hasNext()) tableNames.add(json.nextString())
                    json.endArray()
                }
                else -> json.skipValue()
            }
        }
        json.endObject()

        figures.forEach { name ->
            html = html.replace(
                "<div class=\"vt-figure\" data-figure=\"$name\"></div>",
                "<img class=\"vt-fig\" src=\"figures/$name.svg\" alt=\"figure\">",
            )
        }
        tableNames.forEach { name ->
            val table = tables[name] ?: return@forEach
            html = html.replace("<div class=\"vt-table\" data-table=\"$name\"></div>", table)
        }

        return ChunkInput(
            ord = ord,
            section = section,
            articleId = articleId,
            html = html,
            text = text,
            indexText = indexText,
            figureCount = figures.size,
        )
    }

    /** Noms de fichiers prudents : figure/tout nom peut venir d'un fichier externe. */
    private fun sanitizeName(name: String): String =
        name.replace(Regex("[^A-Za-z0-9._-]"), "_").trim('.').take(60)

    private fun escapeHtml(t: String): String =
        t.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
}
