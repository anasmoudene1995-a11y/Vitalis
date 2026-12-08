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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vitalis.core.settings.SettingsStore
import com.vitalis.core.text.TextNormalizer
import com.vitalis.data.db.PassageEntity
import com.vitalis.tools.ToolAlert
import com.vitalis.ui.DocumentViewModel
import com.vitalis.ui.components.AlertBanner
import com.vitalis.ui.components.EditDocumentDialog
import com.vitalis.ui.components.EmptyState
import com.vitalis.ui.components.HighlightedText
import com.vitalis.ui.components.MetaRow
import com.vitalis.ui.components.SectionCard
import com.vitalis.ui.components.Tag

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentScreen(
    viewModel: DocumentViewModel,
    documentId: String,
    query: String,
    settings: SettingsStore,
    onBack: () -> Unit,
) {
    LaunchedEffect(documentId) { viewModel.open(documentId) }

    val document by viewModel.document.collectAsStateWithLifecycle()
    val passages by viewModel.passages.collectAsStateWithLifecycle()
    val loading by viewModel.loading.collectAsStateWithLifecycle()
    val scale by settings.readerScale.collectAsStateWithLifecycle()

    var showMenu by remember { mutableStateOf(false) }
    var showEdit by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }

    val tokens = remember(query) { TextNormalizer.tokens(query) }
    val firstMatchIndex = remember(passages, tokens) {
        if (tokens.isEmpty()) -1
        else passages.indexOfFirst { passage ->
            TextNormalizer.fold(passage.text).let { folded ->
                tokens.any { folded.contains(it) }
            }
        }
    }
    val listState = rememberLazyListState()
    LaunchedEffect(firstMatchIndex) {
        // l'en-tête du document occupe l'index 0 de la liste
        if (firstMatchIndex >= 0) listState.animateScrollToItem(firstMatchIndex + 1)
    }

    val entries = remember(passages) { buildReaderEntries(passages) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = document?.title ?: if (loading) "Ouverture…" else "Document",
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.titleMedium,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                },
                actions = {
                    if (document != null) {
                        IconButton(onClick = viewModel::toggleFavorite) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = if (document?.isFavorite == true) {
                                    "Retirer des favoris"
                                } else {
                                    "Ajouter aux favoris"
                                },
                                tint = if (document?.isFavorite == true) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                        }
                        IconButton(onClick = { showMenu = true }) {
                            Icon(Icons.Filled.MoreVert, contentDescription = "Options")
                        }
                        DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                            DropdownMenuItem(
                                text = { Text("Modifier les informations") },
                                leadingIcon = { Icon(Icons.Filled.Edit, contentDescription = null) },
                                onClick = {
                                    showMenu = false
                                    showEdit = true
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Supprimer le document") },
                                leadingIcon = { Icon(Icons.Filled.Delete, contentDescription = null) },
                                onClick = {
                                    showMenu = false
                                    showDelete = true
                                },
                            )
                        }
                    }
                },
            )
        },
    ) { padding ->
        // copie locale : un `by` ne permet pas de smart cast
        val current = document
        when {
            current == null && loading -> EmptyState(
                title = "Chargement",
                subtitle = "Ouverture du document…",
            )

            current == null -> EmptyState(
                title = "Document introuvable",
                subtitle = "Il a peut-être été supprimé.",
            )

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    state = listState,
                    contentPadding = PaddingValues(bottom = 32.dp),
                ) {
                    item(key = "header") {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            MetaRow(
                                left = listOf(current.source, current.category)
                                    .filter { it.isNotBlank() }
                                    .joinToString(" · "),
                                middle = if (current.pageCount > 0) "${current.pageCount} pages" else null,
                                right = if (current.passageCount > 0) "${current.passageCount} passages" else null,
                            )
                            if (!current.hasText) {
                                AlertBanner(
                                    text = "Ce fichier est un scan sans couche texte : son contenu ne peut pas être " +
                                        "indexé ni recherché. Recherchez une version éditée du document.",
                                    alert = ToolAlert.WARNING,
                                )
                            }
                            HorizontalDivider()
                        }
                    }

                    if (passages.isEmpty() && !loading) {
                        item(key = "empty") {
                            EmptyState(
                                title = "Aucun texte extrait",
                                subtitle = "Le document ne contient pas de texte exploitable.",
                            )
                        }
                    }

                    itemsIndexed(entries, key = { _, entry -> entry.passage.id }) { _, entry ->
                        if (entry.showHeader) {
                            Text(
                                text = entry.header.orEmpty(),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(start = 20.dp, end = 16.dp, top = 14.dp, bottom = 2.dp),
                            )
                        }
                        val ranges = remember(entry.passage.text, tokens) {
                            TextNormalizer.highlightRanges(entry.passage.text, tokens)
                        }
                        HighlightedText(
                            text = entry.passage.text,
                            ranges = ranges,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 5.dp),
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = 16.sp * scale,
                                lineHeight = 25.sp * scale,
                            ),
                        )
                    }
                }
            }
        }
    }

    if (showEdit) {
        EditDocumentDialog(
            initialTitle = document?.title.orEmpty(),
            initialSource = document?.source.orEmpty(),
            initialCategory = document?.category.orEmpty(),
            onDismiss = { showEdit = false },
            onConfirm = { title, source, category ->
                showEdit = false
                viewModel.updateMetadata(title, source, category)
            },
        )
    }

    if (showDelete) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            title = { Text("Supprimer ce document ?") },
            text = { Text("Le document, ses passages et son index de recherche seront supprimés de l'appareil.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDelete = false
                        viewModel.delete(onDone = onBack)
                    },
                ) { Text("Supprimer", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDelete = false }) { Text("Annuler") }
            },
        )
    }
}

private fun readerHeader(passage: PassageEntity): String? = when {
    passage.pageNumber > 0 -> "Page ${passage.pageNumber}"
    passage.sectionTitle.isNullOrBlank() -> null
    else -> passage.sectionTitle
}

private data class ReaderEntry(
    val header: String?,
    val passage: PassageEntity,
    val showHeader: Boolean,
)

/** Prépare la liste d'affichage : un en-tête (page ou section) n'est rendu qu'une fois. */
private fun buildReaderEntries(passages: List<PassageEntity>): List<ReaderEntry> {
    var previous: String? = null
    return passages.map { passage ->
        val header = readerHeader(passage)
        val showHeader = header != null && header != previous
        if (showHeader) previous = header
        ReaderEntry(header = header, passage = passage, showHeader = showHeader)
    }
}
