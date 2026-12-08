package com.vitalis.tools

class ToolRegistry(val tools: List<ClinicalTool>) {

    val categories: List<String> = tools.map { it.category }.distinct()

    fun byId(id: String): ClinicalTool? = tools.firstOrNull { it.id == id }

    fun byCategory(category: String): List<ClinicalTool> =
        tools.filter { it.category == category }

    companion object {
        fun default(): ToolRegistry = ToolRegistry(
            listOf(
                SofaTool(),
                PfRatioTool(),
                GlasgowTool(),
                PerfusionTool(),
                CockcroftTool(),
                CorrectedSodiumTool(),
            ),
        )
    }
}
