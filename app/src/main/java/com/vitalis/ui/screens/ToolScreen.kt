package com.vitalis.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vitalis.tools.ChoiceInput
import com.vitalis.tools.ClinicalTool
import com.vitalis.tools.NumberInput
import com.vitalis.tools.ToolAlert
import com.vitalis.tools.ToolOutput
import com.vitalis.tools.ToolResult
import com.vitalis.ui.ToolsViewModel
import com.vitalis.ui.components.AlertBanner
import com.vitalis.ui.components.SectionCard
import com.vitalis.ui.components.Tag

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolScreen(
    viewModel: ToolsViewModel,
    toolId: String,
    onBack: () -> Unit,
) {
    LaunchedEffect(toolId) { viewModel.open(toolId) }

    val tool by viewModel.tool.collectAsStateWithLifecycle()
    val values by viewModel.values.collectAsStateWithLifecycle()
    val result by viewModel.result.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = tool?.title ?: "Outil",
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                },
            )
        },
    ) { padding ->
        val current = tool
        if (current == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(32.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("Outil introuvable", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Cet outil n'est plus disponible dans cette version.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(bottom = 32.dp),
            ) {
                item(key = "intro") {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = current.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Tag(text = current.category, tone = com.vitalis.ui.components.TagTone.ACCENT)
                    }
                }

                item(key = "inputs") {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        current.inputs.forEach { input ->
                            when (input) {
                                is NumberInput -> NumberField(
                                    input = input,
                                    value = values[input.key].orEmpty(),
                                    onValueChange = { viewModel.set(input.key, it) },
                                )
                                is ChoiceInput -> ChoiceField(
                                    input = input,
                                    selectedIndex = values[input.key]?.toIntOrNull() ?: 0,
                                    onSelected = { viewModel.set(input.key, it.toString()) },
                                )
                            }
                        }
                    }
                }

                item(key = "result") {
                    ResultCard(result = result)
                }

                item(key = "reference") {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "Formule de référence",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = current.reference,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NumberField(
    input: NumberInput,
    value: String,
    onValueChange: (String) -> Unit,
) {
    val invalid = value.isNotBlank() && parseDecimal(value) == null

    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(input.label) },
            suffix = {
                if (input.unit != null) {
                    Text(
                        text = input.unit,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            singleLine = true,
            isError = invalid,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal,
                imeAction = ImeAction.Next,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        if (input.help != null) {
            Text(
                text = input.help,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ChoiceField(
    input: ChoiceInput,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val selected = input.options.getOrElse(selectedIndex) { input.options.first() }

    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
            text = input.label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        androidx.compose.foundation.layout.Box {
            Button(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
            ) {
                Text(
                    text = selected,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.width(8.dp))
                Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.fillMaxWidth(0.92f),
            ) {
                input.options.forEachIndexed { index, option ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = option,
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 4,
                            )
                        },
                        onClick = {
                            onSelected(index)
                            expanded = false
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun ResultCard(result: ToolResult?) {
    if (result == null) {
        Text(
            text = "Renseignez les champs pour obtenir le résultat.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        )
        return
    }

    SectionCard(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        background = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            result.outputs.forEach { output ->
                OutputRow(output)
            }
        }

        if (!result.interpretation.isNullOrBlank()) {
            Spacer(Modifier.height(8.dp))
            AlertBanner(
                text = result.interpretation,
                alert = result.interpretationAlert,
            )
        }
    }
}

@Composable
private fun OutputRow(output: ToolOutput) {
    val emphasized = output.alert == ToolAlert.DANGER || output.alert == ToolAlert.WARNING

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = output.label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (!output.detail.isNullOrBlank()) {
                Text(
                    text = output.detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = output.value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = when (output.alert) {
                    ToolAlert.DANGER -> MaterialTheme.colorScheme.error
                    ToolAlert.WARNING -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.onSurface
                },
                fontSize = if (emphasized) 20.sp else 18.sp,
            )
            if (!output.unit.isNullOrBlank()) {
                Text(
                    text = output.unit,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 2.dp),
                )
            }
        }
    }
}

/** Lecture d'un nombre saisi au clavier français (virgule) ou anglais (point). */
private fun parseDecimal(text: String): Double? {
    val cleaned = text
        .replace('\u00A0', ' ')
        .replace('\u202F', ' ')
        .replace(" ", "")
        .replace(',', '.')
    return cleaned.toDoubleOrNull()
}
