package com.vitalis.ui.screens

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vitalis.data.ImportOutcome
import com.vitalis.data.db.DocumentEntity
import com.vitalis.ui.LibraryViewModel
import com.vitalis.ui.components.DocumentRow
import com.vitalis.ui.components.EditDocumentDialog
import com.vitalis.ui.components.EmptyState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    viewModel: LibraryViewModel,
    onOpenDocument: (String) -> Unit,
) {
    val documents by viewModel.documents.collectAsStateWithLifecycle()
    val count by viewModel.documentCount.collectAsStateWithLifecycle()
    val importing by viewModel.importing.collectAsStateWithLifecycle()
    val progress by viewModel.progress.collectAsStateWithLifecycle()
    val outcomes by viewModel.outcomes.collectAsStateWithLifecycle()

    var menuFor by remember { mutableStateOf<DocumentEntity?>(null) }
    var deleteTarget by remember { mutableStateOf<DocumentEntity?>(null) }
    var editTarget by remember { mutableStateOf<DocumentEntity?>(null) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments(),
    ) { uris ->
        if (uris.isNotEmpty()) {
            val (packs, documents) = uris.partition { isPackUri(viewModel, it) }
            packs.forEach { viewModel.importPack(it) }
            if (documents.isNotEmpty()) viewModel.import(documents)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Bibliothèque", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = if (count == 1) "1 document" else "$count documents",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { launcher.launch(arrayOf("*/*")) },
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Importer") },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(top = 8.dp, bottom = 96.dp),
        ) {
            if (documents.isEmpty()) {
                item(key = "empty") {
                    EmptyState(
                        title = "Bibliothèque vide",
                        subtitle = "Importez vos PDF ou DOCX : les textes sont extraits et indexés localement, " +
                            "puis recherchables hors-ligne.",
                        icon = {
                            Icon(
                                imageVector = Icons.Filled.Folder,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(32.dp),
                            )
                        },
                    )
                }
            }

            items(documents, key = { it.id }) { document ->
                DocumentRow(
                    document = document,
                    onClick = { onOpenDocument(document.id) },
                    onToggleFavorite = { viewModel.toggleFavorite(document.id) },
                    trailing = {
                        IconButton(onClick = { menuFor = document }) {
                            Icon(
                                imageVector = Icons.Filled.MoreVert,
                                contentDescription = "Options de ${document.title}",
                            )
                        }
                    },
                )

                DropdownMenu(
                    expanded = menuFor?.id == document.id,
                    onDismissRequest = { menuFor = null },
                ) {
                    DropdownMenuItem(
                        text = { Text("Modifier les informations") },
                        leadingIcon = { Icon(Icons.Filled.Edit, contentDescription = null) },
                        onClick = {
                            editTarget = document
                            menuFor = null
                        },
                    )
                    DropdownMenuItem(
                        text = { Text(if (document.isFavorite) "Retirer des favoris" else "Ajouter aux favoris") },
                        leadingIcon = { Icon(Icons.Filled.Star, contentDescription = null) },
                        onClick = {
                            viewModel.toggleFavorite(document.id)
                            menuFor = null
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("Supprimer") },
                        leadingIcon = { Icon(Icons.Filled.Delete, contentDescription = null) },
                        onClick = {
                            deleteTarget = document
                            menuFor = null
                        },
                    )
                }
            }
        }
    }

    if (importing) {
        ImportProgressDialog(
            current = progress?.current ?: 0,
            total = progress?.total ?: 1,
            fileName = progress?.fileName.orEmpty(),
        )
    }

    if (outcomes.isNotEmpty()) {
        ImportResultDialog(outcomes = outcomes, onDismiss = viewModel::dismissOutcomes)
    }

    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Supprimer « ${target.title} » ?") },
            text = { Text("Le document et son index de recherche seront supprimés de l'appareil.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.delete(target.id)
                        deleteTarget = null
                    },
                ) { Text("Supprimer", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text("Annuler") }
            },
        )
    }

    editTarget?.let { target ->
        EditDocumentDialog(
            initialTitle = target.title,
            initialSource = target.source,
            initialCategory = target.category,
            onDismiss = { editTarget = null },
            onConfirm = { title, source, category ->
                viewModel.updateMetadata(target.id, title, source, category)
                editTarget = null
            },
        )
    }
}

/**
 * Un .zip contient un pack de protocoles (vitalis-pack/1) et non un document a importer
 * comme un PDF : le nom de fichier nous sert de discriminant.
 */
private fun isPackUri(viewModel: LibraryViewModel, uri: Uri): Boolean {
    val name = runCatching {
        viewModel.context.contentResolver
            .query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
    }.getOrNull()
    return name?.endsWith(".zip", ignoreCase = true) == true
}

@Composable
private fun ImportProgressDialog(current: Int, total: Int, fileName: String) {
    AlertDialog(
        onDismissRequest = { /* bloqué pendant l'import */ },
        title = { Text("Import en cours") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = if (total > 1) "Fichier $current sur $total" else "Extraction du texte",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                if (fileName.isNotBlank()) {
                    Text(
                        text = fileName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = "Extraction et indexation sur l'appareil — ne quittez pas l'écran.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {},
    )
}

@Composable
private fun ImportResultDialog(outcomes: List<ImportOutcome>, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Résultat de l'import") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                outcomes.forEach { outcome ->
                    ImportOutcomeRow(outcome)
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("OK") } },
    )
}

@Composable
private fun ImportOutcomeRow(outcome: ImportOutcome) {
    when (outcome) {
        is ImportOutcome.Imported -> OutcomeLine(
            icon = Icons.Filled.Check,
            tint = MaterialTheme.colorScheme.primary,
            title = outcome.title,
            detail = "${outcome.passages} passages indexés",
        )
        is ImportOutcome.Duplicate -> OutcomeLine(
            icon = Icons.Filled.Info,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            title = outcome.title,
            detail = "Déjà importé — ignoré",
        )
        is ImportOutcome.Scanned -> OutcomeLine(
            icon = Icons.Filled.Info,
            tint = MaterialTheme.colorScheme.error,
            title = outcome.title,
            detail = "Sans texte exploitable (scan) — non indexé",
        )
        is ImportOutcome.Unsupported -> OutcomeLine(
            icon = Icons.Filled.Error,
            tint = MaterialTheme.colorScheme.error,
            title = outcome.fileName,
            detail = "Format non pris en charge (PDF, DOCX ou texte)",
        )
        is ImportOutcome.Failed -> OutcomeLine(
            icon = Icons.Filled.Error,
            tint = MaterialTheme.colorScheme.error,
            title = outcome.fileName,
            detail = outcome.message,
        )
    }
}

@Composable
private fun OutcomeLine(
    icon: ImageVector,
    tint: Color,
    title: String,
    detail: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(18.dp),
        )
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
