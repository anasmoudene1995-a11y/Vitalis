package com.vitalis.ui.screens

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vitalis.ui.LibraryViewModel
import com.vitalis.ui.components.DocumentRow
import com.vitalis.ui.components.EmptyState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    viewModel: LibraryViewModel,
    onOpenDocument: (String) -> Unit,
    onOpenLibrary: () -> Unit,
) {
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (favorites.isEmpty()) "Favoris"
                        else "${favorites.size} favori${if (favorites.size > 1) "s" else ""}",
                    )
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
        ) {
            if (favorites.isEmpty()) {
                item(key = "empty") {
                    EmptyState(
                        title = "Aucun favori",
                        subtitle = "Ajoutez les documents que vous consultez le plus souvent " +
                            "afin de les retrouver en un geste au lit du patient.",
                        icon = {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(32.dp),
                            )
                        },
                    )
                }
                item(key = "cta") {
                    com.vitalis.ui.components.LibraryCta(onOpenLibrary = onOpenLibrary)
                }
            }

            items(favorites, key = { it.id }) { document ->
                DocumentRow(
                    document = document,
                    onClick = { onOpenDocument(document.id) },
                    onToggleFavorite = { viewModel.toggleFavorite(document.id) },
                )
            }
        }
    }
}
