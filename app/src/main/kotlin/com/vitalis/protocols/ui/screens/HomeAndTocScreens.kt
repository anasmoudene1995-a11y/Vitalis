package com.vitalis.protocols.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.StarBorder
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vitalis.protocols.R
import com.vitalis.protocols.data.HistoryEntry
import com.vitalis.protocols.data.HistoryItemKind
import com.vitalis.protocols.data.Protocol
import com.vitalis.protocols.data.Specialty
import com.vitalis.protocols.ui.theme.NavyPrimary
import com.vitalis.protocols.ui.theme.parseHexColor
import com.vitalis.protocols.ui.theme.specialtyIcon

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
  editionTitle: String,
  specialties: List<Specialty>,
  protocolCountBySpecialty: Map<String, Int>,
  recentHistory: List<HistoryEntry>,
  onOpenDrawer: () -> Unit,
  onOpenSearch: () -> Unit,
  onSelectSpecialty: (String) -> Unit,
  onOpenProtocol: (String) -> Unit,
  onOpenDrug: (String) -> Unit,
  bottomBar: @Composable () -> Unit,
) {
  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = "Vitalis",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
          )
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
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      item {
        Column(modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
              painter = painterResource(id = R.drawable.vitalis_logo),
              contentDescription = "Logo Vitalis",
              modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
              Text(
                text = "Vitalis",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
              )
              Text(
                text = editionTitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          Spacer(modifier = Modifier.height(12.dp))
          Surface(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                .clickable(onClick = onOpenSearch),
            color = MaterialTheme.colorScheme.surface,
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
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
      }

      if (recentHistory.isNotEmpty()) {
        item {
          Column(modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 6.dp)) {
            Text(
              text = "Consultés récemment",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(bottom = 8.dp),
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              items(recentHistory.take(6), key = { "${it.kind}_${it.itemId}" }) { entry ->
                Surface(
                  modifier =
                    Modifier.clip(RoundedCornerShape(10.dp))
                      .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(10.dp))
                      .clickable {
                        when (entry.kind) {
                          HistoryItemKind.PROTOCOL -> onOpenProtocol(entry.itemId)
                          HistoryItemKind.DRUG -> onOpenDrug(entry.itemId)
                        }
                      },
                  color = MaterialTheme.colorScheme.surface,
                ) {
                  Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
                    Text(
                      text = entry.title,
                      style = MaterialTheme.typography.labelLarge,
                      color = MaterialTheme.colorScheme.onSurface,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text = entry.subtitle,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      maxLines = 1,
                    )
                  }
                }
              }
            }
          }
        }
      }

      item {
        Text(
          text = "Chapitres par spécialité",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onBackground,
          modifier = Modifier.padding(top = 6.dp, bottom = 2.dp),
        )
      }

      items(specialties, key = { it.id }) { specialty ->
        val bg = parseHexColor(specialty.colorHex)
        val count = protocolCountBySpecialty[specialty.id] ?: 0
        SpecialtyChapterRow(
          specialty = specialty,
          accentColor = bg,
          protocolCount = count,
          onClick = { onSelectSpecialty(specialty.id) },
        )
      }
    }
  }
}

@Composable
private fun SpecialtyChapterRow(
  specialty: Specialty,
  accentColor: Color,
  protocolCount: Int,
  onClick: () -> Unit,
) {
  Surface(
    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick),
    color = accentColor,
    shape = RoundedCornerShape(12.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 15.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = specialtyIcon(specialty.icon),
        contentDescription = null,
        tint = Color.White,
        modifier = Modifier.size(24.dp),
      )
      Spacer(modifier = Modifier.width(14.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = specialty.name,
          style = MaterialTheme.typography.titleMedium,
          color = Color.White,
          fontWeight = FontWeight.SemiBold,
        )
        Text(
          text = specialty.description,
          style = MaterialTheme.typography.bodySmall,
          color = Color.White.copy(alpha = 0.88f),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = "$protocolCount",
        style = MaterialTheme.typography.labelMedium,
        color = Color.White.copy(alpha = 0.9f),
        modifier =
          Modifier.background(Color.White.copy(alpha = 0.18f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
      )
      Spacer(modifier = Modifier.width(4.dp))
      Icon(
        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
        contentDescription = null,
        tint = Color.White.copy(alpha = 0.9f),
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun SommaireScreen(
  specialties: List<Specialty>,
  protocolsBySpecialty: Map<String, List<Protocol>>,
  bookmarkedIds: Set<String>,
  onOpenDrawer: () -> Unit,
  onOpenSearch: () -> Unit,
  onOpenProtocol: (String) -> Unit,
  onToggleBookmark: (String) -> Unit,
  bottomBar: @Composable () -> Unit,
) {
  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Sommaire", fontWeight = FontWeight.SemiBold) },
        navigationIcon = {
          IconButton(onClick = onOpenDrawer) {
            Icon(Icons.Rounded.Menu, contentDescription = "Ouvrir le menu")
          }
        },
        actions = {
          IconButton(onClick = onOpenSearch) {
            Icon(Icons.Rounded.Search, contentDescription = "Rechercher")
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
    LazyColumn(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
      specialties.forEach { specialty ->
        val headerColor = parseHexColor(specialty.colorHex)
        val protocols = protocolsBySpecialty[specialty.id].orEmpty()
        stickyHeader(key = "hdr_${specialty.id}") {
          Row(
            modifier =
              Modifier.fillMaxWidth().background(headerColor).padding(horizontal = 16.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = specialtyIcon(specialty.icon),
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = specialty.name,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = Color.White,
            )
          }
        }
        items(protocols, key = { it.id }) { protocol ->
          ProtocolListRow(
            protocol = protocol,
            isBookmarked = bookmarkedIds.contains(protocol.id),
            onClick = { onOpenProtocol(protocol.id) },
            onToggleBookmark = { onToggleBookmark(protocol.id) },
          )
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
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
      grouped.forEach { (sub, subProtocols) ->
        item(key = "sub_$sub") {
          Text(
            text = sub,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = accentColor,
            modifier =
              Modifier.fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                .padding(horizontal = 16.dp, vertical = 9.dp),
          )
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
        items(subProtocols, key = { it.id }) { protocol ->
          ProtocolListRow(
            protocol = protocol,
            isBookmarked = bookmarkedIds.contains(protocol.id),
            onClick = { onOpenProtocol(protocol.id) },
            onToggleBookmark = { onToggleBookmark(protocol.id) },
            tagText = protocol.updatedTag,
          )
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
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
