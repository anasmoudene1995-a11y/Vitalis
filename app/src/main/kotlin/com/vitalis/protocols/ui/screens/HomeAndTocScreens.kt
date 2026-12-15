package com.vitalis.protocols.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vitalis.protocols.R
import com.vitalis.protocols.data.HistoryEntry
import com.vitalis.protocols.data.HistoryItemKind
import com.vitalis.protocols.data.Protocol
import com.vitalis.protocols.data.Specialty
import com.vitalis.protocols.ui.theme.NavyPrimary
import com.vitalis.protocols.ui.theme.TechniquesOnYellow
import com.vitalis.protocols.ui.theme.TechniquesYellow
import com.vitalis.protocols.ui.theme.parseHexColor
import com.vitalis.protocols.ui.theme.specialtyIcon

private data class HomeTile(
  val id: String,
  val title: String,
  val icon: ImageVector,
  val background: Color,
  val contentColor: Color,
  val badgeCount: Int,
  val onClick: () -> Unit,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
  editionTitle: String,
  specialties: List<Specialty>,
  protocolCountBySpecialty: Map<String, Int>,
  techniquesCount: Int = 0,
  recentHistory: List<HistoryEntry>,
  onOpenDrawer: () -> Unit,
  onOpenSearch: () -> Unit,
  onSelectSpecialty: (String) -> Unit,
  onOpenTechniques: () -> Unit = {},
  onOpenProtocol: (String) -> Unit,
  onOpenDrug: (String) -> Unit,
  bottomBar: @Composable () -> Unit,
) {
  val tiles =
    specialties.map { specialty ->
      HomeTile(
        id = specialty.id,
        title = specialty.name,
        icon = specialtyIcon(specialty.icon),
        background = parseHexColor(specialty.colorHex),
        contentColor = Color.White,
        badgeCount = protocolCountBySpecialty[specialty.id] ?: 0,
        onClick = { onSelectSpecialty(specialty.id) },
      )
    } +
      HomeTile(
        id = "techniques",
        title = "Techniques",
        icon = Icons.Rounded.Build,
        background = TechniquesYellow,
        contentColor = TechniquesOnYellow,
        badgeCount = techniquesCount,
        onClick = onOpenTechniques,
      )

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      TopAppBar(
        title = {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
              painter = painterResource(id = R.drawable.vitalis_logo),
              contentDescription = "Logo Vitalis",
              modifier =
                Modifier.size(32.dp)
                  .clip(RoundedCornerShape(8.dp))
                  .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(8.dp)),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = "Vitalis",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = editionTitle,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.88f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        },
        navigationIcon = {
          IconButton(onClick = onOpenDrawer) {
            Icon(Icons.Rounded.Menu, contentDescription = "Ouvrir le menu principal")
          }
        },
        actions = {
          IconButton(onClick = onOpenSearch) {
            Icon(Icons.Rounded.Search, contentDescription = "Rechercher un protocole ou médicament")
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
    },
    bottomBar = bottomBar,
  ) { innerPadding ->
    LazyColumn(
      modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(innerPadding),
      contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Surface(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
              .clickable(onClick = onOpenSearch),
          color = MaterialTheme.colorScheme.surface,
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Rounded.Search,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = "Rechercher un article, une molécule, une marque…",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }

      items(tiles.chunked(2), key = { row -> row.joinToString("_") { it.id } }) { rowTiles ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          rowTiles.forEach { tile ->
            HomeDashboardTile(
              tile = tile,
              modifier = Modifier.weight(1f),
            )
          }
          if (rowTiles.size == 1) {
            Spacer(modifier = Modifier.weight(1f))
          }
        }
      }
    }
  }
}

@Composable
private fun HomeDashboardTile(
  tile: HomeTile,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.height(136.dp).clip(RoundedCornerShape(12.dp)).clickable(onClick = tile.onClick),
    color = tile.background,
    shape = RoundedCornerShape(12.dp),
    shadowElevation = 2.dp,
  ) {
    Box(modifier = Modifier.fillMaxSize().padding(12.dp)) {
      Column(
        modifier = Modifier.align(Alignment.Center).fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
      ) {
        Icon(
          imageVector = tile.icon,
          contentDescription = null,
          tint = tile.contentColor,
          modifier = Modifier.size(38.dp),
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = tile.title,
          style = MaterialTheme.typography.titleMedium,
          color = tile.contentColor,
          fontWeight = FontWeight.SemiBold,
          textAlign = TextAlign.Center,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChapterDetailScreen(
  specialty: Specialty,
  protocols: List<Protocol>,
  bookmarkedIds: Set<String>,
  onBack: () -> Unit,
  onOpenProtocol: (String) -> Unit,
  onToggleBookmark: (String) -> Unit,
) {
  val accentColor = parseHexColor(specialty.colorHex)
  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = specialty.name,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Retour")
          }
        },
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = accentColor,
            titleContentColor = Color.White,
            navigationIconContentColor = Color.White,
          ),
      )
    }
  ) { innerPadding ->
    LazyColumn(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
      item {
        Text(
          text = specialty.description,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier =
            Modifier.fillMaxWidth()
              .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
              .padding(horizontal = 16.dp, vertical = 12.dp),
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      }
      val grouped = protocols.groupBy { it.subchapter.ifBlank { "Protocoles" } }
      val subchapterNames =
        buildList {
          specialty.subchapters.forEach { if (!contains(it)) add(it) }
          grouped.keys.forEach { if (!contains(it)) add(it) }
        }
      var expandedSubchapter by remember(specialty.id) { mutableStateOf<String?>(null) }

      if (subchapterNames.isEmpty()) {
        item {
          Column(
            modifier = Modifier.fillMaxWidth().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = "Rubrique prête",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "Aucune fiche enregistrée dans ${specialty.name} pour le moment.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
            )
          }
        }
      } else {
        items(subchapterNames, key = { "subcard_$it" }) { sub ->
          val subProtocols = grouped[sub].orEmpty()
          val isExpanded = expandedSubchapter == sub
          Surface(
            modifier =
              Modifier.fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp)),
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(12.dp),
          ) {
            Column(modifier = Modifier.fillMaxWidth()) {
              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .clickable { expandedSubchapter = if (isExpanded) null else sub }
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Box(
                  modifier =
                    Modifier.width(4.dp)
                      .height(22.dp)
                      .clip(RoundedCornerShape(2.dp))
                      .background(accentColor),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                  text = sub,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.SemiBold,
                  color = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                  imageVector =
                    if (isExpanded) Icons.Rounded.KeyboardArrowDown
                    else Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                  contentDescription = null,
                  tint = accentColor,
                )
              }
              if (isExpanded) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                if (subProtocols.isEmpty()) {
                  Text(
                    text = "Sous-rubrique prête — aucune fiche enregistrée pour le moment.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(14.dp),
                  )
                } else {
                  subProtocols.forEachIndexed { idx, protocol ->
                    ProtocolListRow(
                      protocol = protocol,
                      isBookmarked = bookmarkedIds.contains(protocol.id),
                      onClick = { onOpenProtocol(protocol.id) },
                      onToggleBookmark = { onToggleBookmark(protocol.id) },
                      tagText = protocol.updatedTag,
                    )
                    if (idx < subProtocols.lastIndex) {
                      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                  }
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
fun ProtocolListRow(
  protocol: Protocol,
  isBookmarked: Boolean,
  onClick: () -> Unit,
  onToggleBookmark: () -> Unit,
  badgeText: String? = null,
  badgeColor: Color? = null,
  tagText: String? = null,
) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .background(MaterialTheme.colorScheme.surface)
        .clickable(onClick = onClick)
        .padding(start = 16.dp, end = 8.dp, top = 13.dp, bottom = 13.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      if ((badgeText != null && badgeColor != null) || !tagText.isNullOrBlank()) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(bottom = 5.dp),
        ) {
          if (badgeText != null && badgeColor != null) {
            Text(
              text = badgeText,
              style = MaterialTheme.typography.labelMedium,
              color = Color.White,
              modifier =
                Modifier.background(badgeColor, RoundedCornerShape(6.dp))
                  .padding(horizontal = 8.dp, vertical = 2.dp),
            )
          }
          if (!tagText.isNullOrBlank()) {
            Text(
              text = tagText,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier =
                Modifier.background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(6.dp))
                  .padding(horizontal = 7.dp, vertical = 2.dp),
            )
          }
        }
      }
      Text(
        text = protocol.title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(3.dp))
      Text(
        text = protocol.subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }
    IconButton(onClick = onToggleBookmark) {
      Icon(
        imageVector = if (isBookmarked) Icons.Rounded.Star else Icons.Outlined.StarBorder,
        contentDescription = if (isBookmarked) "Retirer des favoris" else "Ajouter aux favoris",
        tint = if (isBookmarked) Color(0xFFD97706) else MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
