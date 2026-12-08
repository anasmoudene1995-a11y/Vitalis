package com.vitalis.tools

/** Niveau d'alerte attaché à une valeur calculée. */
enum class ToolAlert { NONE, INFO, WARNING, DANGER }

sealed interface ToolInput {
    val key: String
    val label: String
}

/** Champ numérique libre (par défaut borné, la borne évite les valeurs aberrantes). */
data class NumberInput(
    override val key: String,
    override val label: String,
    val unit: String? = null,
    val default: Double? = null,
    val min: Double = 0.0,
    val max: Double = 10_000.0,
    val decimals: Int = 1,
    val help: String? = null,
) : ToolInput

/** Choix fermé : échelle SOFA, Glasgow, amines… Les libellés portent les seuils. */
data class ChoiceInput(
    override val key: String,
    override val label: String,
    val options: List<String>,
    val defaultIndex: Int = 0,
) : ToolInput

data class ToolOutput(
    val label: String,
    val value: String,
    val unit: String? = null,
    val detail: String? = null,
    val alert: ToolAlert = ToolAlert.NONE,
)

data class ToolResult(
    val outputs: List<ToolOutput>,
    val interpretation: String? = null,
    val interpretationAlert: ToolAlert = ToolAlert.NONE,
)

interface ClinicalTool {
    val id: String
    val title: String
    val subtitle: String
    val category: String
    /** Formule de référence affichée sous le résultat — traçabilité clinique. */
    val reference: String
    val inputs: List<ToolInput>

    /** Retourne null tant que les valeurs obligatoires sont incomplètes. */
    fun compute(values: Map<String, Double>): ToolResult?
}

/** Lecture sûre d'un champ numérique avec bornage. */
internal fun Map<String, Double>.number(key: String, min: Double = 0.0, max: Double = 10_000.0): Double? {
    val value = this[key] ?: return null
    if (value.isNaN() || value.isInfinite()) return null
    return value.coerceIn(min, max)
}

/** Lecture d'un index de choix. */
internal fun Map<String, Double>.choice(key: String): Int? {
    val value = this[key] ?: return null
    if (value.isNaN()) return null
    return value.toInt().coerceAtLeast(0)
}
