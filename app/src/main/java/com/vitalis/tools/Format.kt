package com.vitalis.tools

import java.util.Locale
import kotlin.math.roundToInt

/** Formatage français sans séparateur de milliers : 21.5 -> "21,5". */
internal fun format(value: Double, decimals: Int = 1): String {
    if (value.isNaN() || value.isInfinite()) return "—"
    val factor = Math.pow(10.0, decimals.toDouble())
    val rounded = (value * factor).roundToInt() / factor
    if (decimals <= 0) return rounded.toLong().toString()
    return String.format(Locale.FRANCE, "%.${decimals}f", rounded).replace('.', ',')
}

internal fun formatInt(value: Double): String = format(value, 0)

/**
 * Valeur par défaut affichée dans un champ de saisie : "0,100" -> "0,1",
 * "250,0" -> "250". On ne touche pas aux zéros significatifs (0,001).
 */
internal fun defaultText(value: Double, decimals: Int): String {
    val text = format(value, decimals)
    if (decimals <= 0 || !text.contains(',')) return text
    val trimmed = text.trimEnd('0').trimEnd(',')
    return trimmed.ifEmpty { "0" }
}
