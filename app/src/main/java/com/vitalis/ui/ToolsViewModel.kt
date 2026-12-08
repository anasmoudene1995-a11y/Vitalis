package com.vitalis.ui

import androidx.lifecycle.ViewModel
import com.vitalis.tools.ChoiceInput
import com.vitalis.tools.ClinicalTool
import com.vitalis.tools.NumberInput
import com.vitalis.tools.ToolRegistry
import com.vitalis.tools.ToolResult
import com.vitalis.tools.defaultText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ToolsViewModel(private val registry: ToolRegistry) : ViewModel() {

    val tools: List<ClinicalTool> = registry.tools

    private val _tool = MutableStateFlow<ClinicalTool?>(null)
    val tool: StateFlow<ClinicalTool?> = _tool.asStateFlow()

    private val _values = MutableStateFlow<Map<String, String>>(emptyMap())
    val values: StateFlow<Map<String, String>> = _values.asStateFlow()

    private val _result = MutableStateFlow<ToolResult?>(null)
    val result: StateFlow<ToolResult?> = _result.asStateFlow()

    fun open(toolId: String) {
        val tool = registry.byId(toolId) ?: return
        if (_tool.value?.id == tool.id) return

        _tool.value = tool
        _values.value = tool.inputs.associate { input ->
            when (input) {
                is NumberInput -> input.key to input.default?.let { defaultText(it, input.decimals) }.orEmpty()
                is ChoiceInput -> input.key to input.defaultIndex.toString()
            }
        }
        compute()
    }

    fun set(key: String, raw: String) {
        _values.value = _values.value + (key to raw)
        compute()
    }

    private fun compute() {
        val tool = _tool.value ?: run { _result.value = null; return }
        val raw = _values.value
        val parsed = HashMap<String, Double>(tool.inputs.size)

        for (input in tool.inputs) {
            val text = raw[input.key] ?: continue
            when (input) {
                is NumberInput -> parseNumber(text)?.let { parsed[input.key] = it }
                is ChoiceInput -> text.toIntOrNull()?.let { parsed[input.key] = it.toDouble() }
            }
        }
        _result.value = tool.compute(parsed)
    }

    private fun parseNumber(text: String): Double? {
        val cleaned = text
            .replace('\u00A0', ' ')   // espace insécable
            .replace('\u202F', ' ')   // espace fine insécable
            .replace(" ", "")
            .replace(',', '.')
        return cleaned.toDoubleOrNull()
    }
}
