package com.vitalis.protocols.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Medication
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
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vitalis.protocols.R
import com.vitalis.protocols.data.DrugMonograph
import com.vitalis.protocols.data.HistoryEntry
import com.vitalis.protocols.data.Protocol
import com.vitalis.protocols.data.Specialty
import com.vitalis.protocols.ui.theme.AzureBlue
import com.vitalis.protocols.ui.theme.TealClinical
import com.vitalis.protocols.ui.theme.chapterClinicalAccent
import com.vitalis.protocols.ui.theme.chapterTileColor
import com.vitalis.protocols.ui.theme.chapterTileOrder
import com.vitalis.protocols.ui.theme.isUrgencesChapter
import com.vitalis.protocols.ui.theme.specialtyDrawableRes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VitalisMobileTopBar(
  title: String,
  subtitle: String? = null,
  showBack: Boolean = false,
  onBack: (() -> Unit)? = null,
  showLogo: Boolean = false,
  containerColor: Color = AzureBlue,
  contentColor: Color = Color.White,
  isDark: Boolean,
  onToggleTheme: () -> Unit,
  extraActions: @Composable RowScope.() -> Unit = {},
) {
  TopAppBar(
    title = {
      Row(verticalAlignment = Alignment.CenterVertically) {
        if (showLogo) {
          Image(
            painter = painterResource(id = R.drawable.logo_vitalis_ecg),
            contentDescription = "Logo Vitalis",
            modifier = Modifier.size(30.dp),
          )
          Spacer(modifier = Modifier.width(10.dp))
        }
        Column {
          Text(
            text = title,
            fontSize = if (showLogo) 20.sp else 18.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          if (!subtitle.isNullOrBlank()) {
            Text(
              text = subtitle,
              fontSize = if (showLogo) 10.5.sp else 11.5.sp,
              fontStyle = if (showLogo) FontStyle.Italic else FontStyle.Normal,
              letterSpacing = if (showLogo) 0.2.sp else 0.sp,
              color = contentColor.copy(alpha = 0.86f),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    },
    navigationIcon = {
      if (showBack && onBack != null) {
        IconButton(onClick = onBack) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = "Retour",
          )
        }
      }
    },
    actions = {
      extraActions()
      IconButton(onClick = onToggleTheme) {
        Icon(
          imageVector = if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
          contentDescription = if (isDark) "Passer en mode clair" else "Passer en mode sombre",
        )
      }
    },
    colors =
      TopAppBarDefaults.topAppBarColors(
        containerColor = containerColor,
        titleContentColor = contentColor,
        navigationIconContentColor = contentColor,
        actionIconContentColor = contentColor,
      ),
  )
}

@Composable
fun VitalisSearchPill(
  query: String,
  onQueryChange: (String) -> Unit,
  placeholder: String,
  modifier: Modifier = Modifier,
  focusRequester: FocusRequester? = null,
) {
  val inputModifier =
    if (focusRequester != null) Modifier.fillMaxWidth().focusRequester(focusRequester)
    else Modifier.fillMaxWidth()
  Surface(
    modifier = modifier.fillMaxWidth().height(44.dp),
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surfaceVariant,
    shadowElevation = 0.dp,
  ) {
    Row(
      modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = Icons.Rounded.Search,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(19.dp),
      )
      Spacer(modifier = Modifier.width(10.dp))
      Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
        if (query.isEmpty()) {
          Text(
            text = placeholder,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        BasicTextField(
          value = query,
          onValueChange = onQueryChange,
          singleLine = true,
          textStyle =
            MaterialTheme.typography.bodyMedium.copy(
              color = MaterialTheme.colorScheme.onSurface,
            ),
          cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
          modifier = inputModifier,
        )
      }
      if (query.isNotEmpty()) {
        IconButton(
          onClick = { onQueryChange("") },
          modifier = Modifier.size(30.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Clear,
            contentDescription = "Effacer",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
  }
}

private data class ClinicalChapterCard(
  val id: String,
  val title: String,
  @DrawableRes val iconRes: Int,
  val solidColor: Color,
  val countText: String,
  val isUrgences: Boolean,
  val order: Int,
  val onClick: () -> Unit,
)

@Composable
fun HomeScreen(
  specialties: List<Specialty>,
  protocolCountBySpecialty: Map<String, Int>,
  totalProtocolsCount: Int,
  antiInfectieuxCount: Int,
  bookmarkedCount: Int,
  recentHistory: List<HistoryEntry>,
  searchProtocols: (String) -> List<Protocol>,
  searchDrugs: (String) -> List<DrugMonograph>,
  protocolById: (String) -> Protocol?,
  specialtyById: (String) -> Specialty?,
  isDark: Boolean,
  onToggleTheme: () -> Unit,
  onOpenAllArticles: () -> Unit,
  onSelectSpecialty: (String) -> Unit,
  onOpenProtocol: (String) -> Unit,
  onOpenDrug: (String) -> Unit,
  onOpenBookmarks: () -> Unit,
  onOpenHistory: () -> Unit,
  onOpenAntiInfectieux: () -> Unit,
  bottomBar: @Composable () -> Unit,
) {
  var searchQuery by rememberSaveable { mutableStateOf("") }
  val searchFocusRequester = remember { FocusRequester() }
  val trimmedQuery = searchQuery.trim()
  val liveProtocols =
    remember(trimmedQuery) {
      if (trimmedQuery.isEmpty()) emptyList() else searchProtocols(trimmedQuery).take(25)
    }
  val liveDrugs =
    remember(trimmedQuery) {
      if (trimmedQuery.isEmpty()) emptyList() else searchDrugs(trimmedQuery).take(12)
    }

  val allTiles =
    buildList {
      specialties.forEach { specialty ->
        val isUrg = isUrgencesChapter(specialty.id, specialty.name)
        val n = protocolCountBySpecialty[specialty.id] ?: 0
        add(
          ClinicalChapterCard(
            id = specialty.id,
            title = specialty.name,
            iconRes = specialtyDrawableRes(specialty.icon, specialty.name),
            solidColor = chapterTileColor(specialty.icon, specialty.name),
            countText = "$n fiches",
            isUrgences = isUrg,
            order = chapterTileOrder(specialty.icon, specialty.name),
            onClick = { onSelectSpecialty(specialty.id) },
          ),
        )
      }
      add(
        ClinicalChapterCard(
          id = "antiinfectieux",
          title = "Anti-infectieux",
          iconRes = R.drawable.ic_anti_infectieux,
          solidColor = Color(0xFF0D9488),
          countText = "$antiInfectieuxCount molécules",
          isUrgences = false,
          order = 7,
          onClick = onOpenAntiInfectieux,
        ),
      )
    }.sortedBy { it.order }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      VitalisMobileTopBar(
        title = "Vitalis",
        subtitle = "By Dr MOUDENE Anas",
        showLogo = true,
        containerColor = AzureBlue,
        contentColor = Color.White,
        isDark = isDark,
        onToggleTheme = onToggleTheme,
        extraActions = {
          IconButton(onClick = { runCatching { searchFocusRequester.requestFocus() } }) {
            Icon(
              imageVector = Icons.Rounded.Search,
              contentDescription = "Rechercher",
            )
          }
        },
      )
    },
    bottomBar = bottomBar,
  ) { innerPadding ->
    Column(
      modifier =
        Modifier.fillMaxSize()
          .padding(innerPadding)
          .padding(horizontal = 12.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      VitalisSearchPill(
        query = searchQuery,
        onQueryChange = { searchQuery = it },
        placeholder = "Rechercher protocole, médicament, mot-clé…",
        focusRequester = searchFocusRequester,
      )

      if (trimmedQuery.isNotEmpty()) {
        LazyColumn(
          modifier = Modifier.weight(1f).fillMaxWidth(),
          contentPadding = PaddingValues(vertical = 4.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          if (liveDrugs.isEmpty() && liveProtocols.isEmpty()) {
            item(key = "search_empty") {
              Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
              ) {
                Text(
                  text = "Aucun résultat pour « $trimmedQuery ».",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.padding(18.dp),
                )
              }
            }
          } else {
            if (liveDrugs.isNotEmpty()) {
              item(key = "hdr_live_drugs") {
                Text(
                  text = "Médicaments (${liveDrugs.size})",
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.primary,
                  fontWeight = FontWeight.SemiBold,
                )
              }
              items(liveDrugs, key = { "live_drug_${it.id}" }) { drug ->
                Surface(
                  modifier =
                    Modifier.fillMaxWidth()
                      .defaultMinSize(minHeight = 56.dp)
                      .clip(RoundedCornerShape(10.dp))
                      .clickable { onOpenDrug(drug.id) },
                  color = MaterialTheme.colorScheme.surface,
                  shape = RoundedCornerShape(10.dp),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Medication,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                      Text(
                        text = drug.dci,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                      val brands =
                        if (drug.brandNames.isNotEmpty()) drug.brandNames.joinToString(", ")
                        else drug.therapeuticClass
                      Text(
                        text = brands,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                    Icon(
                      imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }
            }

            if (liveProtocols.isNotEmpty()) {
              item(key = "hdr_live_protos") {
                Text(
                  text = "Articles (${liveProtocols.size})",
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.primary,
                  fontWeight = FontWeight.SemiBold,
                )
              }
              items(liveProtocols, key = { "live_proto_${it.id}" }) { proto ->
                val spec = specialtyById(proto.specialtyId)
                Surface(
                  modifier =
                    Modifier.fillMaxWidth()
                      .defaultMinSize(minHeight = 56.dp)
                      .clip(RoundedCornerShape(10.dp))
                      .clickable { onOpenProtocol(proto.id) },
                  color = MaterialTheme.colorScheme.surface,
                  shape = RoundedCornerShape(10.dp),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Description,
                      contentDescription = null,
                      tint = AzureBlue,
                      modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                      Text(
                        text = proto.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                      )
                      Text(
                        text = proto.subtitle.ifBlank { spec?.name ?: "" },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                    Icon(
                      imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }
            }
          }
        }
      } else {
        Column(
          modifier = Modifier.weight(1f).fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          allTiles.chunked(2).forEach { rowTiles ->
            Row(
              modifier = Modifier.fillMaxWidth().weight(1f),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              rowTiles.forEach { card ->
                VividSolidTile(
                  card = card,
                  modifier = Modifier.weight(1f).fillMaxSize(),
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
  }
}

@Composable
private fun VividSolidTile(
  card: ClinicalChapterCard,
  modifier: Modifier = Modifier,
) {
  val interactionSource = remember { MutableInteractionSource() }
  Surface(
    modifier =
      modifier
        .clip(RoundedCornerShape(10.dp))
        .clickable(
          interactionSource = interactionSource,
          indication = ripple(color = Color.White),
          onClick = card.onClick,
        ),
    shape = RoundedCornerShape(10.dp),
    color = card.solidColor,
    shadowElevation = 2.dp,
  ) {
    Column(
      modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Image(
        painter = painterResource(id = card.iconRes),
        contentDescription = null,
        modifier = Modifier.size(38.dp),
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = card.title,
        fontSize = 15.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.Medium,
        color = Color.White,
        textAlign = TextAlign.Center,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = card.countText,
        fontSize = 12.sp,
        color = Color.White.copy(alpha = 0.75f),
        textAlign = TextAlign.Center,
        maxLines = 1,
      )
    }
  }
}

@Composable
fun ChapterDetailScreen(
  specialty: Specialty,
  protocols: List<Protocol>,
  bookmarkedIds: Set<String>,
  isDark: Boolean,
  onToggleTheme: () -> Unit,
  onBack: () -> Unit,
  onOpenProtocol: (String) -> Unit,
  onToggleBookmark: (String) -> Unit,
) {
  val accentColor = chapterClinicalAccent(specialty.id, specialty.name)
  var expandedSubchapter by remember(specialty.id) { mutableStateOf<String?>(null) }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      VitalisMobileTopBar(
        title = specialty.name,
        subtitle = "${protocols.size} protocoles",
        showBack = true,
        onBack = onBack,
        containerColor = accentColor,
        contentColor = Color.White,
        isDark = isDark,
        onToggleTheme = onToggleTheme,
      )
    },
  ) { innerPadding ->
    val grouped = protocols.groupBy { it.subchapter.ifBlank { "Protocoles" } }
    val subchapterNames =
      buildList {
        specialty.subchapters.forEach { if (!contains(it)) add(it) }
        grouped.keys.forEach { if (!contains(it)) add(it) }
      }

    LazyColumn(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentPadding = PaddingValues(vertical = 10.dp),
    ) {
      if (subchapterNames.isEmpty()) {
        item {
          Column(
            modifier = Modifier.fillMaxWidth().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(text = "Rubrique vide", style = MaterialTheme.typography.titleMedium)
            Text(
              text = "Aucun article enregistré dans ${specialty.name}.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
            )
          }
        }
      } else {
        items(subchapterNames, key = { "subcard_$it" }) { sub ->
          val subProtocols = grouped[sub].orEmpty()
          val isExpanded = expandedSubchapter == sub || subchapterNames.size == 1
          Surface(
            modifier =
              Modifier.fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .clip(RoundedCornerShape(14.dp)),
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          ) {
            Column(modifier = Modifier.fillMaxWidth()) {
              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .defaultMinSize(minHeight = 56.dp)
                    .clickable { expandedSubchapter = if (isExpanded) null else sub }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Box(
                  modifier =
                    Modifier.width(3.dp)
                      .height(20.dp)
                      .clip(RoundedCornerShape(2.dp))
                      .background(accentColor),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                  text = sub,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.SemiBold,
                  color = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = subProtocols.size.toString(),
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.SemiBold,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                  imageVector =
                    if (isExpanded) Icons.Rounded.KeyboardArrowDown
                    else Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              if (isExpanded) {
                HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)
                subProtocols.forEachIndexed { idx, protocol ->
                  ProtocolListRow(
                    protocol = protocol,
                    isBookmarked = bookmarkedIds.contains(protocol.id),
                    onClick = { onOpenProtocol(protocol.id) },
                    onToggleBookmark = { onToggleBookmark(protocol.id) },
                    showSubtitle = false,
                  )
                  if (idx < subProtocols.lastIndex) {
                    HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)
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
  showSubtitle: Boolean = true,
) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .defaultMinSize(minHeight = 56.dp)
        .background(MaterialTheme.colorScheme.surface)
        .clickable(onClick = onClick)
        .padding(start = 16.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      if ((badgeText != null && badgeColor != null) || !tagText.isNullOrBlank()) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(bottom = 3.dp),
        ) {
          if (badgeText != null && badgeColor != null) {
            Surface(
              shape = RoundedCornerShape(6.dp),
              color = badgeColor.copy(alpha = 0.14f),
            ) {
              Text(
                text = badgeText,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = badgeColor,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
              )
            }
          }
          if (!tagText.isNullOrBlank()) {
            Text(
              text = tagText,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
      Text(
        text = protocol.title,
        style = MaterialTheme.typography.bodyLarge,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
      if (showSubtitle && protocol.subtitle.isNotBlank()) {
        Text(
          text = protocol.subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
    IconButton(onClick = onToggleBookmark) {
      Icon(
        imageVector = if (isBookmarked) Icons.Rounded.Star else Icons.Outlined.StarBorder,
        contentDescription = if (isBookmarked) "Retirer des favoris" else "Ajouter aux favoris",
        tint = if (isBookmarked) TealClinical else MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
