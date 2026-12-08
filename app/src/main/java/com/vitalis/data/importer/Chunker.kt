package com.vitalis.data.importer

data class Chunk(
    val pageNumber: Int,
    val section: String?,
    val ordinal: Int,
    val text: String,
)

/**
 * Découpe en passages d'environ 1 100 caractères, aux frontières de paragraphes.
 * Un découpage trop grand noie le surlignage, trop petit multiplie les résultats
 * tronqués. 1 100 correspond à un écran et demi de lecture.
 */
object Chunker {

    private const val MAX_CHARS = 1100

    fun chunk(pages: List<ExtractedPage>, maxChars: Int = MAX_CHARS): List<Chunk> {
        val chunks = ArrayList<Chunk>()
        var ordinal = 0
        var carriedSection: String? = null

        for (page in pages) {
            if (page.section != null) carriedSection = page.section
            val section = page.section ?: carriedSection
            if (page.text.isBlank()) continue

            val paragraphs = page.text.split(Regex("\\n+"))
                .map { it.trim() }
                .filter { it.isNotEmpty() }

            val buffer = StringBuilder()

            fun flush() {
                val text = buffer.toString().trim()
                if (text.isNotEmpty()) {
                    chunks.add(Chunk(page.number, section, ordinal++, text))
                }
                buffer.setLength(0)
            }

            for (paragraph in paragraphs) {
                if (paragraph.length > maxChars) {
                    flush()
                    for (piece in splitLongParagraph(paragraph, maxChars)) {
                        chunks.add(Chunk(page.number, section, ordinal++, piece))
                    }
                    continue
                }
                if (buffer.isNotEmpty() && buffer.length + paragraph.length + 1 > maxChars) {
                    flush()
                }
                if (buffer.isNotEmpty()) buffer.append('\n')
                buffer.append(paragraph)
            }
            flush()
        }
        return chunks
    }

    private fun splitLongParagraph(paragraph: String, maxChars: Int): List<String> {
        val pieces = ArrayList<String>()
        val buffer = StringBuilder()
        val sentences = paragraph.split(Regex("(?<=[.!?…])\\s+"))

        for (sentence in sentences) {
            if (sentence.length > maxChars) {
                if (buffer.isNotEmpty()) {
                    pieces.add(buffer.toString().trim())
                    buffer.setLength(0)
                }
                var rest = sentence
                while (rest.length > maxChars) {
                    var cut = rest.lastIndexOf(' ', maxChars)
                    if (cut < 40) cut = maxChars
                    pieces.add(rest.substring(0, cut).trim())
                    rest = rest.substring(cut).trim()
                }
                if (rest.isNotEmpty()) buffer.append(rest)
                continue
            }
            if (buffer.isNotEmpty() && buffer.length + sentence.length + 1 > maxChars) {
                pieces.add(buffer.toString().trim())
                buffer.setLength(0)
            }
            if (buffer.isNotEmpty()) buffer.append(' ')
            buffer.append(sentence)
        }
        if (buffer.isNotEmpty()) pieces.add(buffer.toString().trim())
        return pieces.filter { it.isNotEmpty() }
    }
}
