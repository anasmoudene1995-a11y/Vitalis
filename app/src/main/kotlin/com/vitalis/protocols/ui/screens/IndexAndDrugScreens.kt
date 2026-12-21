package com.vitalis.protocols.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vitalis.protocols.data.DrugMonograph
import com.vitalis.protocols.data.KeywordIndexEntry
import com.vitalis.protocols.data.Protocol
import com.vitalis.protocols.data.Specialty
import com.vitalis.protocols.ui.theme.CyanAccent
import com.vitalis.protocols.ui.theme.PositiveTeal
import com.vitalis.protocols.ui.theme.WarningAmber
import com.vitalis.protocols.ui.theme.chapterClinicalAccent
import java.text.Normalizer
import kotlinx.coroutines.launch

private fun initialLetterOf(text: String): String {
  val norm =
    Normalizer.normalize(text.trim().uppercase(), Normalizer.Form.NFD)
      .replace(Regex("""\p{InCombiningDiacriticalMarks}+"""), "")
  val first = norm.firstOrNull { it.isLetterOrDigit() } ?: return "#"
  return if (first.isDigit()) "#" else first.toString()
}

@Composable
private fun AlphabeticalSideRail(
  letters: List<String>,
  onSelectLetter: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  if (letters.isEmpty()) return
  Column(
    modifier = modifier.width(24.dp).fillMaxHeight().padding(vertical = 8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    letters.forEach { letter ->
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .clickable { onSelectLetter(letter) }
            .padding(vertical = 1.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = letter,
          fontSize = 10.sp,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
        )
      }
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DrugsScreen(
  searchDrugs: (String) -> List<DrugMonograph>,
  isDark: Boolean,
  onToggleTheme: () -> Unit,
  onOpenDrug: (String) -> Unit,
  bottomBar: @Composable () -> Unit,
) {
  var query by rememberSaveable { mutableStateOf("") }
  val drugs = remember(query) { searchDrugs(query) }
  val grouped = remember(drugs) { drugs.groupBy { initialLetterOf(it.dci) } }
  val letters = remember(grouped) { grouped.keys.toList() }
  val letterStartIndex = remember(grouped) {
    buildMap<String, Int> {
      var offset = 0
      grouped.forEach { (letter, list) ->
        put(letter, offset)
        offset += 1 + list.size
      }
    }
  }
  val listState = rememberLazyListState()
  val scope = rememberCoroutineScope()

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      VitalisMobileTopBar(
        title = "Médicaments",
        subtitle = "${drugs.size} DCI",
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
          placeholder = "Rechercher une DCI ou un nom commercial…",
        )
      }
      HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)

      if (drugs.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          Text(
            text = "Aucun médicament pour « $query »",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      } else {
        Row(modifier = Modifier.fillMaxSize()) {
          LazyColumn(state = listState, modifier = Modifier.weight(1f).fillMaxHeight()) {
            grouped.forEach { (letter, letterDrugs) ->
              stickyHeader(key = "drug_hdr_$letter") {
                SectionStrip(title = letter)
              }
              items(letterDrugs, key = { "drug_${it.id}" }) { drug ->
                DrugRowItem(drug = drug, onClick = { onOpenDrug(drug.id) })
                HorizontalDivider(
                  thickness = 0.5.dp,
                  color = MaterialTheme.colorScheme.outlineVariant,
                )
              }
            }
          }
          AlphabeticalSideRail(
            letters = letters,
            onSelectLetter = { letter ->
              letterStartIndex[letter]?.let { idx ->
                scope.launch { listState.animateScrollToItem(idx) }
              }
            },
          )
        }
      }
    }
  }
}

@Composable
private fun DrugRowItem(
  drug: DrugMonograph,
  onClick: () -> Unit,
) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .defaultMinSize(minHeight = 56.dp)
        .background(MaterialTheme.colorScheme.surface)
        .clickable(onClick = onClick)
        .padding(horizontal = 16.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      imageVector = Icons.Rounded.Medication,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.primary,
      modifier = Modifier.size(22.dp),
    )
    Spacer(modifier = Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = drug.dci,
        style = MaterialTheme.typography.bodyLarge,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      val sub =
        if (drug.brandNames.isNotEmpty()) drug.brandNames.joinToString(", ")
        else drug.therapeuticClass
      Text(
        text = sub,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    if (drug.sources.isNotEmpty()) {
      Surface(
        shape = RoundedCornerShape(999.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
      ) {
        Text(
          text = "${drug.sources.size}",
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onSecondaryContainer,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
        )
      }
    }
    Icon(
      imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun KeywordsScreen(
  searchKeywords: (String) -> List<KeywordIndexEntry>,
  protocolById: (String) -> Protocol?,
  specialtyById: (String) -> Specialty?,
  isDark: Boolean,
  onToggleTheme: () -> Unit,
  onOpenProtocol: (String) -> Unit,
  bottomBar: @Composable () -> Unit,
) {
  var query by rememberSaveable { mutableStateOf("") }
  val entries = remember(query) { searchKeywords(query) }
  val grouped = remember(entries) { entries.groupBy { initialLetterOf(it.label) } }
  val letters = remember(grouped) { grouped.keys.toList() }
  val letterStartIndex = remember(grouped) {
    buildMap<String, Int> {
      var offset = 0
      grouped.forEach { (letter, list) ->
        put(letter, offset)
        offset += 1 + list.size
      }
    }
  }
  val expanded = remember { mutableStateMapOf<Int, Boolean>() }
  val listState = rememberLazyListState()
  val scope = rememberCoroutineScope()

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      VitalisMobileTopBar(
        title = "Mots-clés",
        subtitle = "${entries.size} entrées",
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
          placeholder = "Filtrer les mots-clés cliniques…",
        )
      }
      HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)

      if (entries.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          Text(
            text = "Aucun mot-clé pour « $query »",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      } else {
        Row(modifier = Modifier.fillMaxSize()) {
          LazyColumn(state = listState, modifier = Modifier.weight(1f).fillMaxHeight()) {
            grouped.forEach { (letter, letterEntries) ->
              stickyHeader(key = "kw_hdr_$letter") {
                SectionStrip(title = letter)
              }
              items(letterEntries, key = { "kw_${it.idMot}" }) { entry ->
                val isOpen = expanded[entry.idMot] == true
                Column(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface)) {
                  Row(
                    modifier =
                      Modifier.fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                        .clickable {
                          if (entry.articleIds.size == 1) {
                            onOpenProtocol(entry.articleIds.first())
                          } else {
                            expanded[entry.idMot] = !isOpen
                          }
                        }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Tag,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                      text = entry.label,
                      style = MaterialTheme.typography.bodyLarge,
                      fontWeight = FontWeight.Medium,
                      color = MaterialTheme.colorScheme.onSurface,
                      modifier = Modifier.weight(1f),
                    )
                    Surface(
                      shape = RoundedCornerShape(999.dp),
                      color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    ) {
                      Text(
                        text = "${entry.articleIds.size}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                      )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                      imageVector =
                        if (isOpen) Icons.Rounded.KeyboardArrowDown
                        else Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                  if (isOpen) {
                    entry.articleIds.forEach { pid ->
                      val proto = protocolById(pid)
                      if (proto != null) {
                        val spec = specialtyById(proto.specialtyId)
                        Row(
                          modifier =
                            Modifier.fillMaxWidth()
                              .defaultMinSize(minHeight = 48.dp)
                              .background(MaterialTheme.colorScheme.surfaceContainerLow)
                              .clickable { onOpenProtocol(proto.id) }
                              .padding(start = 44.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
                          verticalAlignment = Alignment.CenterVertically,
                        ) {
                          Column(modifier = Modifier.weight(1f)) {
                            Text(
                              text = proto.title,
                              style = MaterialTheme.typography.bodyMedium,
                              color = MaterialTheme.colorScheme.primary,
                              fontWeight = FontWeight.Medium,
                            )
                            if (spec != null) {
                              Text(
                                text = spec.shortName,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                              )
                            }
                          }
                          Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                          )
                        }
                      }
                    }
                  }
                }
                HorizontalDivider(
                  thickness = 0.5.dp,
                  color = MaterialTheme.colorScheme.outlineVariant,
                )
              }
            }
          }
          AlphabeticalSideRail(
            letters = letters,
            onSelectLetter = { letter ->
              letterStartIndex[letter]?.let { idx ->
                scope.launch { listState.animateScrollToItem(idx) }
              }
            },
          )
        }
      }
    }
  }
}

private enum class IndexFilter(val label: String) {
  ALL("Tout"),
  PROTOCOLS("Articles"),
  DRUGS("Médicaments"),
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun IndexScreen(
  initialQuery: String,
  searchDrugs: (String) -> List<DrugMonograph>,
  searchProtocols: (String) -> List<Protocol>,
  specialtyById: (String) -> Specialty?,
  isDark: Boolean,
  onToggleTheme: () -> Unit,
  onBack: () -> Unit,
  onOpenDrug: (String) -> Unit,
  onOpenProtocol: (String) -> Unit,
) {
  var query by rememberSaveable(initialQuery) { mutableStateOf(initialQuery) }
  var filter by rememberSaveable { mutableStateOf(IndexFilter.ALL) }

  val protocols =
    remember(query, filter) {
      if (filter == IndexFilter.DRUGS) emptyList() else searchProtocols(query)
    }
  val drugs =
    remember(query, filter) {
      if (filter == IndexFilter.PROTOCOLS) emptyList() else searchDrugs(query)
    }
  val listState = rememberLazyListState()
  val scope = rememberCoroutineScope()

  val protoGrouped = remember(protocols) { protocols.groupBy { initialLetterOf(it.title) }.toSortedMap() }
  val letters = remember(protoGrouped) { protoGrouped.keys.toList() }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      VitalisMobileTopBar(
        title = "Tous les articles",
        subtitle = "${protocols.size} articles · ${drugs.size} médicaments",
        showBack = true,
        onBack = onBack,
        isDark = isDark,
        onToggleTheme = onToggleTheme,
      )
    },
  ) { innerPadding ->
    Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 16.dp, vertical = 10.dp),
      ) {
        VitalisSearchPill(
          query = query,
          onQueryChange = { query = it },
          placeholder = "Article, texte complet, DCI, marque…",
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          IndexFilter.entries.forEach { tab ->
            FilterChip(
              selected = filter == tab,
              onClick = { filter = tab },
              label = { Text(tab.label) },
            )
          }
        }
      }
      HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)

      if (drugs.isEmpty() && protocols.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
          Text(
            text = "Aucun résultat pour « $query »",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      } else {
        Row(modifier = Modifier.fillMaxSize()) {
          LazyColumn(state = listState, modifier = Modifier.weight(1f).fillMaxHeight()) {
            if (drugs.isNotEmpty() && filter == IndexFilter.DRUGS) {
              items(drugs, key = { "idx_drug_${it.id}" }) { drug ->
                DrugRowItem(drug = drug, onClick = { onOpenDrug(drug.id) })
                HorizontalDivider(
                  thickness = 0.5.dp,
                  color = MaterialTheme.colorScheme.outlineVariant,
                )
              }
            } else {
              if (drugs.isNotEmpty() && query.isNotBlank()) {
                stickyHeader(key = "hdr_idx_drugs") {
                  SectionStrip(title = "Médicaments (${drugs.size})")
                }
                items(drugs.take(20), key = { "idx_d_${it.id}" }) { drug ->
                  DrugRowItem(drug = drug, onClick = { onOpenDrug(drug.id) })
                  HorizontalDivider(
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                  )
                }
              }
              protoGrouped.forEach { (letter, list) ->
                stickyHeader(key = "hdr_proto_$letter") {
                  SectionStrip(title = "$letter (${list.size})")
                }
                items(list, key = { "idx_p_${it.id}" }) { protocol ->
                  val spec = specialtyById(protocol.specialtyId)
                  val accent =
                    if (spec != null) chapterClinicalAccent(spec.id, spec.name)
                    else MaterialTheme.colorScheme.primary
                  Row(
                    modifier =
                      Modifier.fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                        .background(MaterialTheme.colorScheme.surface)
                        .clickable { onOpenProtocol(protocol.id) }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Description,
                      contentDescription = null,
                      tint = accent,
                      modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                      Text(
                        text = protocol.title,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                      )
                      Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                      ) {
                        if (spec != null) {
                          Text(
                            text = spec.shortName,
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            fontWeight = FontWeight.SemiBold,
                          )
                        }
                        if (protocol.subtitle.isNotBlank()) {
                          Text(
                            text = protocol.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                          )
                        }
                      }
                    }
                    Icon(
                      imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                  HorizontalDivider(
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                  )
                }
              }
            }
          }
          if (filter != IndexFilter.DRUGS && letters.size > 1) {
            AlphabeticalSideRail(
              letters = letters,
              onSelectLetter = { target ->
                var offset = if (drugs.isNotEmpty() && query.isNotBlank()) 1 + drugs.take(20).size else 0
                for ((ltr, lst) in protoGrouped) {
                  if (ltr == target) {
                    scope.launch { listState.animateScrollToItem(offset) }
                    break
                  }
                  offset += 1 + lst.size
                }
              },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun SectionStrip(title: String) {
  Text(
    text = title,
    style = MaterialTheme.typography.labelLarge,
    fontWeight = FontWeight.Bold,
    color = MaterialTheme.colorScheme.primary,
    modifier =
      Modifier.fillMaxWidth()
        .background(MaterialTheme.colorScheme.surfaceContainerLow)
        .padding(horizontal = 16.dp, vertical = 6.dp),
  )
}

@Composable
fun DrugDetailScreen(
  drug: DrugMonograph,
  protocolById: (String) -> Protocol?,
  isDark: Boolean,
  onToggleTheme: () -> Unit,
  onVisit: () -> Unit,
  onBack: () -> Unit,
  onOpenProtocol: (String) -> Unit,
  onOpenCrClCalculator: () -> Unit,
) {
  LaunchedEffect(drug.id) { onVisit() }
  val linkedArticles = remember(drug.id) { drug.sources.mapNotNull { protocolById(it) } }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      VitalisMobileTopBar(
        title = drug.dci,
        subtitle = drug.therapeuticClass,
        showBack = true,
        onBack = onBack,
        isDark = isDark,
        onToggleTheme = onToggleTheme,
      )
    },
  ) { innerPadding ->
    LazyColumn(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
              text = drug.therapeuticClass,
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.primary,
              fontWeight = FontWeight.SemiBold,
            )
            if (drug.brandNames.isNotEmpty()) {
              Text(
                text = "Noms commerciaux : ${drug.brandNames.joinToString(", ")}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
            if (drug.dialysable != null) {
              val badgeColor = if (drug.dialysable) PositiveTeal else WarningAmber
              Text(
                text = if (drug.dialysable) "Dialysable (+)" else "Non dialysable (−)",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                modifier =
                  Modifier.background(badgeColor, RoundedCornerShape(8.dp))
                    .padding(horizontal = 9.dp, vertical = 4.dp),
              )
            }
            if (drug.dialysableNote.isNotBlank()) {
              Text(
                text = drug.dialysableNote,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      if (drug.adultDose.isNotBlank() || drug.pediatricDose.isNotBlank()) {
        item {
          DrugSectionCard(
            heading = "Posologies",
            rows =
              listOfNotNull(
                drug.adultDose.takeIf { it.isNotBlank() }?.let { "Adulte" to it },
                drug.pediatricDose.takeIf { it.isNotBlank() }?.let { "Enfant" to it },
              ),
          )
        }
      }

      if (drug.renal30to15.isNotBlank() || drug.renalUnder15OrHd.isNotBlank() || drug.renalCvvHd.isNotBlank()) {
        item {
          DrugSectionCard(
            heading = "Insuffisance rénale & épuration extrarénale",
            rows =
              listOfNotNull(
                drug.renal30to15.takeIf { it.isNotBlank() }?.let { "Clairance 30 à 15 mL/min" to it },
                drug.renalUnder15OrHd.takeIf { it.isNotBlank() }?.let { "Clairance < 15 mL/min ou HD" to it },
                drug.renalCvvHd.takeIf { it.isNotBlank() }?.let { "CVVHD" to it },
              ),
          )
        }
      }

      if (linkedArticles.isNotEmpty()) {
        item {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Column(modifier = Modifier.fillMaxWidth()) {
              Text(
                text = "Articles associés (${linkedArticles.size})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier =
                  Modifier.fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
              )
              linkedArticles.forEachIndexed { idx, proto ->
                Row(
                  modifier =
                    Modifier.fillMaxWidth()
                      .defaultMinSize(minHeight = 52.dp)
                      .clickable { onOpenProtocol(proto.id) }
                      .padding(horizontal = 14.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = proto.title,
                      style = MaterialTheme.typography.bodyMedium,
                      fontWeight = FontWeight.Medium,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (proto.subtitle.isNotBlank()) {
                      Text(
                        text = proto.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                  }
                  Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                if (idx < linkedArticles.lastIndex) {
                  HorizontalDivider(
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                  )
                }
              }
            }
          }
        }
      }

      item {
        Button(
          onClick = onOpenCrClCalculator,
          modifier = Modifier.fillMaxWidth().height(48.dp),
          shape = RoundedCornerShape(14.dp),
        ) {
          Icon(Icons.Rounded.Calculate, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text("Calculer la clairance (Cockcroft-Gault)")
        }
      }
    }
  }
}

@Composable
private fun DrugSectionCard(
  heading: String,
  rows: List<Pair<String, String>>,
) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Text(
        text = heading,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        modifier =
          Modifier.fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(horizontal = 14.dp, vertical = 10.dp),
      )
      rows.forEachIndexed { idx, (label, value) ->
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp)) {
          Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = CyanAccent,
            fontWeight = FontWeight.SemiBold,
          )
          Spacer(modifier = Modifier.height(3.dp))
          Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
        if (idx < rows.lastIndex) {
          HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
        }
      }
    }
  }
}
