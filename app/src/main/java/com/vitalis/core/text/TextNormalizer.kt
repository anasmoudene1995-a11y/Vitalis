package com.vitalis.core.text

import java.text.Normalizer as JNormalizer
import java.util.Locale

/**
 * Texte plié : minuscules + diacritiques supprimées, avec la table de correspondance
 * index-normalisé -> index d'origine (indispensable pour surligner dans le texte source).
 */
class FoldedText(val text: String, val map: IntArray)

object TextNormalizer {

    private val NOT_WORD = Regex("[^\\p{L}\\p{N}]+")

    /** "Décompensation cardiaque aiguë" -> "decompensation cardiaque aigue" */
    fun fold(input: String): String = foldWithMap(input).text

    fun foldWithMap(original: String): FoldedText {
        val sb = StringBuilder(original.length)
        val map = IntArray(original.length * 4 + 8)
        var n = 0
        for (i in original.indices) {
            val lower = original[i].toString().lowercase(Locale.ROOT)
            val decomposed = JNormalizer.normalize(lower, JNormalizer.Form.NFD)
            for (ch in decomposed) {
                if (Character.getType(ch) == Character.NON_SPACING_MARK.toInt()) continue
                if (n >= map.size) continue
                sb.append(ch)
                map[n++] = i
            }
        }
        return FoldedText(sb.toString(), map.copyOf(n))
    }

    /** Mots normalisés, minimum 1 caractère. */
    fun tokens(input: String): List<String> =
        fold(input).split(NOT_WORD).filter { it.isNotEmpty() }

    /**
     * Construit la requête FTS4. Chaque mot est entre guillemets (évite les caractères
     * réservés), le dernier est préfixé pour la recherche au fil de la frappe.
     * Retourne null si la requête ne contient aucun mot exploitable.
     */
    fun toMatchQuery(raw: String): String? {
        val tokens = tokens(raw).filter { it.length >= 2 || it.any(Char::isDigit) }
        if (tokens.isEmpty()) return null
        return tokens
            .mapIndexed { index, token ->
                val prefix = if (index == tokens.lastIndex && token.length >= 3) "*" else ""
                "\"$token\"$prefix"
            }
            .joinToString(" AND ")
    }

    /** Fenêtre de lecture autour de la première occurrence d'un des mots. */
    fun snippet(original: String, tokens: List<String>, window: Int = 240): Snippet {
        val clean = original.replace(Regex("\\s+"), " ").trim()
        if (clean.isEmpty()) return Snippet("", emptyList())
        if (tokens.isEmpty()) {
            val head = takeWords(clean, window)
            return Snippet(head, emptyList())
        }

        val folded = foldWithMap(clean)
        var hit = -1
        for (token in tokens) {
            if (token.isEmpty()) continue
            val at = folded.text.indexOf(token)
            if (at in 0 until folded.text.length && (hit < 0 || at < hit)) hit = at
        }

        var start: Int
        var end: Int
        if (hit < 0) {
            start = 0
            end = minOf(window, clean.length)
        } else {
            start = (hit - window / 3).coerceAtLeast(0)
            end = (start + window).coerceAtMost(clean.length)
        }
        if (start > 0) {
            val space = clean.indexOf(' ', start)
            if (space in start until (start + 30)) start = space + 1
        }
        if (end < clean.length) {
            val space = clean.lastIndexOf(' ', end)
            if (space > start + 40) end = space
        }

        val slice = clean.substring(start, end)
        val prefix = if (start > 0) "… " else ""
        val suffix = if (end < clean.length) " …" else ""

        val ranges = highlightRanges(clean, tokens)
            .filter { it.last >= start && it.first <= end }
            .map {
                (it.first - start + prefix.length).coerceAtLeast(0)..
                    (it.last - start + prefix.length)
            }
            .filter { it.first <= it.last }

        return Snippet(prefix + slice + suffix, ranges)
    }

    /** Plages de caractères du texte original à surligner. */
    fun highlightRanges(original: String, tokens: List<String>): List<IntRange> {
        if (original.isEmpty() || tokens.isEmpty()) return emptyList()
        val folded = foldWithMap(original)
        val found = ArrayList<IntRange>()
        for (token in tokens) {
            if (token.isEmpty()) continue
            var at = folded.text.indexOf(token)
            while (at >= 0) {
                val last = at + token.length - 1
                if (last < folded.map.size) {
                    val from = folded.map[at]
                    val to = folded.map[last] + 1
                    if (to > from) found.add(from until to)
                }
                at = folded.text.indexOf(token, at + 1)
            }
        }
        return merge(found)
    }

    private fun merge(ranges: List<IntRange>): List<IntRange> {
        if (ranges.isEmpty()) return emptyList()
        val sorted = ranges.sortedBy { it.first }
        val out = ArrayList<IntRange>()
        var current = sorted.first()
        for (range in sorted.drop(1)) {
            if (range.first <= current.last + 1) {
                current = current.first..maxOf(current.last, range.last)
            } else {
                out.add(current)
                current = range
            }
        }
        out.add(current)
        return out
    }

    private fun takeWords(text: String, maxChars: Int): String {
        if (text.length <= maxChars) return text
        val cut = text.lastIndexOf(' ', maxChars)
        return text.substring(0, if (cut > 40) cut else maxChars)
    }
}

/** Extrait de texte + plages à surligner (indices sur [text]). */
data class Snippet(val text: String, val ranges: List<IntRange>)
