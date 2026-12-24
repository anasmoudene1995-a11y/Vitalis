package com.vitalis.protocols.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Vaccines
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vitalis.protocols.data.AntiInfectieuxEntry
import com.vitalis.protocols.data.HelpTopic
import com.vitalis.protocols.data.HistoryEntry
import com.vitalis.protocols.data.HistoryItemKind
import com.vitalis.protocols.data.Protocol
import com.vitalis.protocols.data.Specialty
import com.vitalis.protocols.data.ThemeMode
import com.vitalis.protocols.ui.theme.CyanAccent
import com.vitalis.protocols.ui.theme.NavyPrimary
import com.vitalis.protocols.ui.theme.TechniquesOnYellow
import com.vitalis.protocols.ui.theme.TechniquesYellow
import com.vitalis.protocols.ui.theme.chapterClinicalAccent

@Composable
fun AntiInfectieuxScreen(
  entries: List<AntiInfectieuxEntry>,
  isDark: Boolean,
  onToggleTheme: () -> Unit,
  onBack: (() -> Unit)? = null,
  onOpenDrug: (String) -> Unit,
  bottomBar: @Composable () -> Unit = {},
) {
  var query by rememberSaveable { mutableStateOf("") }
  val filtered =
    remember(entries, query) {
      val q = query.trim().lowercase()
      if (q.isEmpty()) entries
      else {
        entries.filter {
          it.molecule.lowercase().contains(q) ||
            it.brandNames.lowercase().contains(q) ||
            it.adultDose.lowercase().contains(q)
        }
      }
    }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      VitalisMobileTopBar(
        title = "Posologies & Rein / EER",
        subtitle = "${filtered.size} molécules",
        showBack = onBack != null,
        onBack = onBack,
        isDark = isDark,
        onToggleTheme = onToggleTheme,
      )
    },
    bottomBar = bottomBar,
  ) { innerPadding ->
    Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 16.dp, vertical = 10.dp),
      ) {
        VitalisSearchPill(
          query = query,
          onQueryChange = { query = it },
          placeholder = "Rechercher un antibiotique, antifongique…",
        )
      }
      HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)

      if (filtered.isEmpty()) {
        EmptyStateBox(
          title = "Aucune molécule trouvée",
          subtitle = "Essayez un autre nom d'anti-infectieux ou effacez le filtre.",
          modifier = Modifier.fillMaxSize(),
        )
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          items(filtered, key = { "af_${it.idAf}" }) { item ->
            Surface(
              modifier =
                Modifier.fillMaxWidth()
                  .then(
                    if (item.linkedDrugId != null) Modifier.clickable { onOpenDrug(item.linkedDrugId) }
                    else Modifier
                  ),
              shape = RoundedCornerShape(16.dp),
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
              Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Vaccines,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = item.molecule,
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (item.brandNames.isNotBlank()) {
                      Text(
                        text = item.brandNames,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                  }
                  if (item.linkedDrugId != null) {
                    Icon(
                      imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                      contentDescription = "Voir fiche médicament",
                      tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
                HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
                AfDoseRow("Adulte", item.adultDose)
                AfDoseRow("Enfant", item.pediatricDose)
                AfDoseRow("IR 30–15 mL/min", item.renal30to15)
                AfDoseRow("IR < 15 / HD", item.renalUnder15OrHd)
                AfDoseRow("CVVHD", item.renalCvvHd)
                if (item.notes.isNotBlank()) {
                  Text(
                    text = "Renvois : ${item.notes}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun AfDoseRow(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.width(120.dp),
    )
    Text(
      text = value,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.weight(1f),
    )
  }
}

@Composable
fun BookmarksScreen(
  bookmarkedProtocols: List<Protocol>,
  specialtyById: (String) -> Specialty?,
  isDark: Boolean,
  onToggleTheme: () -> Unit,
  onBack: () -> Unit,
  onOpenProtocol: (String) -> Unit,
  onToggleBookmark: (String) -> Unit,
) {
  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      VitalisMobileTopBar(
        title = "Favoris",
        subtitle = "${bookmarkedProtocols.size} articles",
        showBack = true,
        onBack = onBack,
        isDark = isDark,
        onToggleTheme = onToggleTheme,
      )
    },
  ) { innerPadding ->
    if (bookmarkedProtocols.isEmpty()) {
      EmptyStateBox(
        title = "Aucun article en favori",
        subtitle = "Touchez l’étoile dans un article ou dans un chapitre pour l’épingler ici.",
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
            badgeColor = spec?.let { chapterClinicalAccent(it.id, it.name) },
          )
          HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
        }
      }
    }
  }
}

@Composable
fun HistoryScreen(
  history: List<HistoryEntry>,
  isDark: Boolean,
  onToggleTheme: () -> Unit,
  onBack: () -> Unit,
  onClearHistory: () -> Unit,
  onOpenProtocol: (String) -> Unit,
  onOpenDrug: (String) -> Unit,
) {
  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      VitalisMobileTopBar(
        title = "Récents",
        subtitle = "${history.size} consultés",
        showBack = true,
        onBack = onBack,
        isDark = isDark,
        onToggleTheme = onToggleTheme,
        extraActions = {
          if (history.isNotEmpty()) {
            IconButton(onClick = onClearHistory) {
              Icon(Icons.Rounded.DeleteOutline, contentDescription = "Effacer l’historique")
            }
          }
        },
      )
    },
  ) { innerPadding ->
    if (history.isEmpty()) {
      EmptyStateBox(
        title = "Historique vide",
        subtitle = "Les articles et fiches médicaments que vous consultez apparaîtront ici.",
        modifier = Modifier.fillMaxSize().padding(innerPadding),
      )
    } else {
      LazyColumn(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        items(history, key = { "${it.kind}_${it.itemId}" }) { entry ->
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .defaultMinSize(minHeight = 56.dp)
                .background(MaterialTheme.colorScheme.surface)
                .clickable {
                  when (entry.kind) {
                    HistoryItemKind.PROTOCOL -> onOpenProtocol(entry.itemId)
                    HistoryItemKind.DRUG -> onOpenDrug(entry.itemId)
                  }
                }
                .padding(horizontal = 16.dp, vertical = 10.dp),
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
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              if (entry.subtitle.isNotBlank()) {
                Text(
                  text = entry.subtitle,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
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
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Retour")
          }
        },
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = NavyPrimary,
            titleContentColor = androidx.compose.ui.graphics.Color.White,
            navigationIconContentColor = androidx.compose.ui.graphics.Color.White,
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
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(text = topic.title, style = MaterialTheme.typography.titleMedium)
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
        title = { Text("Réglages & Crédits", fontWeight = FontWeight.SemiBold) },
        navigationIcon = {
          IconButton(onClick = onOpenDrawer) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Retour")
          }
        },
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = NavyPrimary,
            titleContentColor = androidx.compose.ui.graphics.Color.White,
            navigationIconContentColor = androidx.compose.ui.graphics.Color.White,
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
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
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
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Vitalis · $edition", style = MaterialTheme.typography.titleLarge)
            Text(
              text = "$protocolCount articles · $drugCount fiches médicaments",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = disclaimer, style = MaterialTheme.typography.bodySmall)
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
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Retour")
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
        title = "Rubrique Techniques",
        subtitle = "Aucun protocole technique enregistré.",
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
          HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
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
