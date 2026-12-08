package com.vitalis.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vitalis.core.settings.SettingsStore
import com.vitalis.core.settings.ThemeMode
import com.vitalis.ui.components.SectionCard
import com.vitalis.ui.components.SectionHeader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: SettingsStore,
    onBack: () -> Unit,
) {
    val mode by settings.themeMode.collectAsStateWithLifecycle()
    val scale by settings.readerScale.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Réglages") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 32.dp),
        ) {
            SectionHeader("Apparence")
            ChipRow(
                options = listOf(
                    ThemeMode.SYSTEM.name to "Système",
                    ThemeMode.LIGHT.name to "Clair",
                    ThemeMode.DARK.name to "Sombre",
                ),
                selectedKey = mode.name,
                onSelect = { key ->
                    settings.setThemeMode(runCatching { ThemeMode.valueOf(key) }.getOrDefault(ThemeMode.SYSTEM))
                },
            )

            SectionHeader("Taille de texte du lecteur")
            ChipRow(
                options = listOf(
                    0.9f to "Compact",
                    1.0f to "Normal",
                    1.15f to "Confort",
                    1.3f to "Large",
                ),
                selectedKey = scale,
                onSelect = settings::setReaderScale,
            )

            SectionHeader("À propos")
            SectionCard {
                Text(
                    text = "Vitalis",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Version 0.1.0 · Réanimation / USIC",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "Les documents et leur index restent sur cet appareil : aucune donnée n'est " +
                        "envoyée sur un serveur, aucun compte n'est nécessaire.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }

            SectionHeader("Avertissement")
            SectionCard(background = MaterialTheme.colorScheme.errorContainer) {
                Text(
                    text = "Outil d'aide à la décision. Le contenu importé reste sous la responsabilité " +
                        "de l'utilisateur et ne remplace jamais le jugement clinique, la lecture intégrale " +
                        "de la recommandation source, ni les protocoles validés par votre service.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> ChipRow(
    options: List<Pair<T, String>>,
    selectedKey: T,
    onSelect: (T) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEach { (key, label) ->
            FilterChip(
                selected = key == selectedKey,
                onClick = { onSelect(key) },
                label = { Text(label) },
            )
        }
    }
}
