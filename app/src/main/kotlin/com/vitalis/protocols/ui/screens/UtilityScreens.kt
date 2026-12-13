package com.vitalis.protocols.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vitalis.protocols.data.HelpTopic
import com.vitalis.protocols.data.HistoryEntry
import com.vitalis.protocols.data.HistoryItemKind
import com.vitalis.protocols.data.NewsArticle
import com.vitalis.protocols.data.Protocol
import com.vitalis.protocols.data.Specialty
import com.vitalis.protocols.data.ThemeMode
import com.vitalis.protocols.ui.theme.CyanAccent
import com.vitalis.protocols.ui.theme.NavyPrimary
import com.vitalis.protocols.ui.theme.TechniquesOnYellow
import com.vitalis.protocols.ui.theme.TechniquesYellow
import com.vitalis.protocols.ui.theme.parseHexColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookmarksScreen(
  bookmarkedProtocols: List<Protocol>,
  specialtyById: (String) -> Specialty?,
  onOpenDrawer: () -> Unit,
  onOpenProtocol: (String) -> Unit,
  onToggleBookmark: (String) -> Unit,
  bottomBar: @Composable () -> Unit,
) {
  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Mon sommaire", fontWeight = FontWeight.SemiBold) },
        navigationIcon = {
          IconButton(onClick = onOpenDrawer) {
            Icon(Icons.Rounded.Menu, contentDescription = "Ouvrir le menu")
          }
        },
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = TechniquesYellow,
            titleContentColor = TechniquesOnYellow,
            navigationIconContentColor = TechniquesOnYellow,
          ),
      )
    },
    bottomBar = bottomBar,
  ) { innerPadding ->
    if (bookmarkedProtocols.isEmpty()) {
      EmptyStateBox(
        title = "Aucun protocole en favori",
        subtitle = "Touchez l’étoile dans un protocole ou dans le sommaire pour constituer votre accès rapide personnel.",
        modifier = Modifier.fillMaxSize().padding(innerPadding),
      )
    } else {
      LazyColumn(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        items(bookmarkedProtocols, key = { it.id }) { protocol ->
          val spec = specialtyById(protocol.specialtyId)
          ProtocolListRow(
            protocol = protocol,
            isBookmarked = true,
            onClick = { onOpenProtocol(protocol.id) },
            onToggleBookmark = { onToggleBookmark(protocol.id) },
            badgeText = spec?.shortName,
            badgeColor = spec?.let { parseHexColor(it.colorHex) },
          )
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
  history: List<HistoryEntry>,
  onOpenDrawer: () -> Unit,
  onClearHistory: () -> Unit,
  onOpenProtocol: (String) -> Unit,
  onOpenDrug: (String) -> Unit,
) {
  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Historique", fontWeight = FontWeight.SemiBold) },
        navigationIcon = {
          IconButton(onClick = onOpenDrawer) {
            Icon(Icons.Rounded.Menu, contentDescription = "Ouvrir le menu")
          }
        },
        actions = {
          if (history.isNotEmpty()) {
            IconButton(onClick = onClearHistory) {
              Icon(Icons.Rounded.DeleteOutline, contentDescription = "Effacer l’historique")
            }
          }
        },
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = NavyPrimary,
            titleContentColor = Color.White,
            navigationIconContentColor = Color.White,
            actionIconContentColor = Color.White,
          ),
      )
    }
  ) { innerPadding ->
    if (history.isEmpty()) {
      EmptyStateBox(
        title = "Historique vide",
        subtitle = "Les protocoles et fiches médicaments que vous consultez apparaîtront ici automatiquement.",
        modifier = Modifier.fillMaxSize().padding(innerPadding),
      )
    } else {
      LazyColumn(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        items(history, key = { "${it.kind}_${it.itemId}" }) { entry ->
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .clickable {
                  when (entry.kind) {
                    HistoryItemKind.PROTOCOL -> onOpenProtocol(entry.itemId)
                    HistoryItemKind.DRUG -> onOpenDrug(entry.itemId)
                  }
                }
                .padding(horizontal = 16.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector =
                if (entry.kind == HistoryItemKind.DRUG) Icons.Rounded.Medication
                else Icons.Rounded.Description,
              contentDescription = null,
              tint = CyanAccent,
              modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = entry.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = entry.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsScreen(
  articles: List<NewsArticle>,
  readIds: Set<String>,
  onOpenDrawer: () -> Unit,
  onMarkRead: (String) -> Unit,
) {
  var expandedId by remember { mutableStateOf<String?>(null) }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Actualités", fontWeight = FontWeight.SemiBold) },
        navigationIcon = {
          IconButton(onClick = onOpenDrawer) {
            Icon(Icons.Rounded.Menu, contentDescription = "Ouvrir le menu")
          }
        },
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = TechniquesYellow,
            titleContentColor = TechniquesOnYellow,
            navigationIconContentColor = TechniquesOnYellow,
          ),
      )
    }
  ) { innerPadding ->
    LazyColumn(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      items(articles, key = { it.id }) { article ->
        val isRead = readIds.contains(article.id)
        val isExpanded = expandedId == article.id
        Surface(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
              .clickable {
                expandedId = if (isExpanded) null else article.id
                onMarkRead(article.id)
              },
          color = MaterialTheme.colorScheme.surface,
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              if (!isRead) {
                Box(
                  modifier = Modifier.size(9.dp).clip(CircleShape).background(CyanAccent)
                )
                Spacer(modifier = Modifier.width(8.dp))
              }
              Text(
                text = "${article.category} · ${article.date}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Text(
              text = article.title,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = if (isRead) FontWeight.Medium else FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = if (isExpanded) article.body else article.summary,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpScreen(
  topics: List<HelpTopic>,
  onOpenDrawer: () -> Unit,
) {
  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Aide", fontWeight = FontWeight.SemiBold) },
        navigationIcon = {
          IconButton(onClick = onOpenDrawer) {
            Icon(Icons.Rounded.Menu, contentDescription = "Ouvrir le menu")
          }
        },
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = TechniquesYellow,
            titleContentColor = TechniquesOnYellow,
            navigationIconContentColor = TechniquesOnYellow,
          ),
      )
    }
  ) { innerPadding ->
    LazyColumn(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      items(topics, key = { it.id }) { topic ->
        Surface(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp)),
          color = MaterialTheme.colorScheme.surface,
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
              text = topic.title,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = topic.body,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(
  edition: String,
  disclaimer: String,
  protocolCount: Int,
  drugCount: Int,
  themeMode: ThemeMode,
  onSelectTheme: (ThemeMode) -> Unit,
  onOpenDrawer: () -> Unit,
) {
  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Crédits & Réglages", fontWeight = FontWeight.SemiBold) },
        navigationIcon = {
          IconButton(onClick = onOpenDrawer) {
            Icon(Icons.Rounded.Menu, contentDescription = "Ouvrir le menu")
          }
        },
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = TechniquesYellow,
            titleContentColor = TechniquesOnYellow,
            navigationIconContentColor = TechniquesOnYellow,
          ),
      )
    }
  ) { innerPadding ->
    LazyColumn(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Surface(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp)),
          color = MaterialTheme.colorScheme.surface,
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Apparence", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              FilterChip(
                selected = themeMode == ThemeMode.SYSTEM,
                onClick = { onSelectTheme(ThemeMode.SYSTEM) },
                label = { Text("Système") },
              )
              FilterChip(
                selected = themeMode == ThemeMode.LIGHT,
                onClick = { onSelectTheme(ThemeMode.LIGHT) },
                label = { Text("Clair") },
              )
              FilterChip(
                selected = themeMode == ThemeMode.DARK,
                onClick = { onSelectTheme(ThemeMode.DARK) },
                label = { Text("Sombre") },
              )
            }
          }
        }
      }

      item {
        Surface(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp)),
          color = MaterialTheme.colorScheme.surface,
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Vitalis v1.0.0", style = MaterialTheme.typography.titleLarge)
            Text(edition, style = MaterialTheme.typography.bodyMedium, color = CyanAccent)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Base hors-ligne active : $protocolCount modèles de protocoles · $drugCount fiches médicaments · 3 calculateurs cliniques.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "Source éditable : app/src/main/assets/vitalis_content.json",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = disclaimer,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TechniquesScreen(
  techniques: List<Protocol>,
  onOpenDrawer: () -> Unit,
  onOpenProtocol: (String) -> Unit,
) {
  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Techniques", fontWeight = FontWeight.SemiBold) },
        navigationIcon = {
          IconButton(onClick = onOpenDrawer) {
            Icon(Icons.Rounded.Menu, contentDescription = "Ouvrir le menu")
          }
        },
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = TechniquesYellow,
            titleContentColor = TechniquesOnYellow,
            navigationIconContentColor = TechniquesOnYellow,
          ),
      )
    }
  ) { innerPadding ->
    if (techniques.isEmpty()) {
      EmptyStateBox(
        title = "Rubrique Techniques prête",
        subtitle = "En attente de votre table des matières des gestes et techniques d’anesthésie-réanimation.",
        modifier = Modifier.fillMaxSize().padding(innerPadding),
      )
    } else {
      LazyColumn(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        items(techniques, key = { it.id }) { item ->
          ProtocolListRow(
            protocol = item,
            isBookmarked = false,
            onClick = { onOpenProtocol(item.id) },
            onToggleBookmark = {},
            tagText = item.updatedTag,
          )
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
      }
    }
  }
}

@Composable
private fun EmptyStateBox(
  title: String,
  subtitle: String,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.padding(32.dp),
    verticalArrangement = Arrangement.Center,
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(text = title, style = MaterialTheme.typography.titleMedium)
    Spacer(modifier = Modifier.height(8.dp))
    Text(
      text = subtitle,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}
