package com.vitalis.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vitalis.data.SearchHit
import com.vitalis.data.db.DocumentEntity
import com.vitalis.tools.ClinicalTool
import com.vitalis.ui.HomeViewModel
import com.vitalis.ui.components.DocumentRow
import com.vitalis.ui.components.EmptyState
import com.vitalis.ui.components.HighlightedText
import com.vitalis.ui.components.MetaRow
import com.vitalis.ui.components.SectionHeader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onOpenDocument: (documentId: String, query: String) -> Unit,
    onOpenTool: (String) -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val query by viewModel.query.collectAsStateWithLifecycle()
    val hits by viewModel.hits.collectAsStateWithLifecycle()
    val searching by viewModel.searching.collectAsStateWithLifecycle()
    val recent by viewModel.recent.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val documentCount by viewModel.documentCount.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Vitalis", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = if (documentCount > 0) "Réanimation · $documentCount documents"
                            else "Réanimation · bibliothèque vide",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Filled.Settings, contentDescription = "Réglages")
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 24.dp),
        ) {
            item(key = "search") {
                OutlinedTextField(
                    value = query,
                    onValueChange = viewModel::onQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    placeholder = { Text("noradrénaline, SDRA, intubation…") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = viewModel::clearQuery) {
                                Icon(Icons.Filled.Close, contentDescription = "Effacer")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Search,
                    ),
                )
            }

            if (searching) {
                item(key = "progress") {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                }
            }

            if (query.isBlank()) {
                homeLibraryContent(
                    documentCount = documentCount,
                    recent = recent,
                    favorites = favorites,
                    categories = categories,
                    tools = viewModel.tools,
                    onOpenTool = onOpenTool,
                    onOpenLibrary = onOpenLibrary,
                    onOpenDocument = { onOpenDocument(it, "") },
                    onToggleFavorite = viewModel::toggleFavorite,
                    onQuery = viewModel::onQueryChange,
                )
            } else {
                searchContent(
                    hits = hits,
                    searching = searching,
                    onOpenDocument = { onOpenDocument(it, query) },
                )
            }
        }
    }
}

private fun LazyListScope.homeLibraryContent(
    documentCount: Int,
    recent: List<DocumentEntity>,
    favorites: List<DocumentEntity>,
    categories: List<String>,
    tools: List<ClinicalTool>,
    onOpenTool: (String) -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenDocument: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onQuery: (String) -> Unit,
) {
    if (documentCount == 0) {
        item(key = "empty") {
            EmptyState(
                title = "Aucun document",
                subtitle = "Importez les recommandations de votre service (PDF ou DOCX) " +
                    "pour les rendre consultables et recherchables hors-ligne.",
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

    if (recent.isNotEmpty()) {
        item(key = "header-recent") { SectionHeader("Repris récemment") }
        items(recent, key = { "recent-${it.id}" }) { document ->
            DocumentRow(
                document = document,
                onClick = { onOpenDocument(document.id) },
                onToggleFavorite = { onToggleFavorite(document.id) },
            )
        }
    }

    if (categories.isNotEmpty()) {
        item(key = "header-categories") { SectionHeader("Thèmes") }
        item(key = "categories") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                categories.forEach { category ->
                    FilterChip(
                        selected = false,
                        onClick = { onQuery(category) },
                        label = { Text(category) },
                    )
                }
            }
        }
    }

    if (favorites.isNotEmpty()) {
        item(key = "header-favorites") { SectionHeader("Favoris") }
        items(favorites, key = { "fav-${it.id}" }) { document ->
            DocumentRow(
                document = document,
                onClick = { onOpenDocument(document.id) },
                onToggleFavorite = { onToggleFavorite(document.id) },
            )
        }
    }

    item(key = "tools-spacer") { Spacer(Modifier.height(10.dp)) }
    item(key = "tools-header") { SectionHeader("Outils rapides") }
    item(key = "tools-row") {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(tools, key = { it.id }) { tool ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier
                        .width(168.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onOpenTool(tool.id) },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Calculate,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = tool.title,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }

    item(key = "cta") {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onOpenLibrary),
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Folder,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Column {
                    Text(
                        text = "Importer des recommandations",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Text(
                        text = "PDF, DOCX ou texte — tout reste sur l'appareil.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }
        }
    }
}

private fun LazyListScope.searchContent(
    hits: List<SearchHit>,
    searching: Boolean,
    onOpenDocument: (String) -> Unit,
) {
    if (hits.isEmpty()) {
        item(key = "no-result") {
            EmptyState(
                title = if (searching) "Recherche…" else "Aucun résultat",
                subtitle = if (searching) {
                    "Interrogation de l'index local."
                } else {
                    "Essayez un autre terme. Les documents scannés sans couche texte ne sont pas indexés."
                },
            )
        }
        return
    }

    val grouped = hits.groupBy { it.documentId }

    grouped.forEach { (documentId, group) ->
        val first = group.first()
        item(key = "group-$documentId") {
            GroupHeader(
                title = first.docTitle,
                source = first.docSource,
                category = first.docCategory,
                count = group.size,
                onClick = { onOpenDocument(documentId) },
            )
        }
        items(group.take(4), key = { "hit-$documentId-${it.ordinal}" }) { hit ->
            SnippetRow(hit = hit, onClick = { onOpenDocument(documentId) })
        }
        if (group.size > 4) {
            item(key = "more-$documentId") {
                Text(
                    text = "+ ${group.size - 4} autres passages",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = 24.dp, top = 2.dp, bottom = 6.dp),
                )
            }
        }
    }
}

@Composable
private fun GroupHeader(
    title: String,
    source: String,
    category: String,
    count: Int,
    onClick: () -> Unit,
) {
    Surface(
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 2.dp)
            .clickable(onClick = onClick),
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "$count",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            MetaRow(left = listOf(source, category).filter { it.isNotBlank() }.joinToString(" · "))
        }
    }
}

@Composable
private fun SnippetRow(hit: SearchHit, onClick: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 3.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            val location = listOfNotNull(
                if (hit.pageNumber > 0) "p. ${hit.pageNumber}" else null,
                hit.sectionTitle,
            ).joinToString(" · ")
            if (location.isNotBlank()) {
                Text(
                    text = location,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            HighlightedText(
                text = hit.snippet.text,
                ranges = hit.snippet.ranges,
                maxLines = 3,
            )
        }
    }
}
