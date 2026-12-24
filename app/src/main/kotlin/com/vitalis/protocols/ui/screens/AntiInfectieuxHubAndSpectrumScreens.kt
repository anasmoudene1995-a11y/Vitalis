package com.vitalis.protocols.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Vaccines
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vitalis.protocols.data.AntiInfectieuxModuleSpec
import com.vitalis.protocols.data.AntibioticsSpectrumData
import com.vitalis.protocols.data.ModularAntiInfectieuxPayload
import com.vitalis.protocols.data.ModularTableData
import com.vitalis.protocols.data.SpectrumCell
import com.vitalis.protocols.data.SpectrumClinicalNote
import com.vitalis.protocols.data.SpectrumGerm
import com.vitalis.protocols.data.SpectrumMolecule
import com.vitalis.protocols.ui.VitalisViewModel
import com.vitalis.protocols.ui.theme.AzureBlue
import java.text.Normalizer
import java.util.regex.Pattern

private data class AfHubTile(
  val id: String,
  val title: String,
  val subtitle: String,
  val color: Color,
  val icon: ImageVector,
  val onClick: () -> Unit,
)

@Composable
fun AntiInfectieuxHubScreen(
  moleculesCount: Int,
  showBack: Boolean,
  onBack: () -> Unit,
  isDark: Boolean,
  onToggleTheme: () -> Unit,
  onOpenPosologies: () -> Unit,
  onOpenSpectres: () -> Unit,
  onOpenModule: (String) -> Unit,
  bottomBar: @Composable () -> Unit,
) {
  val tiles =
    remember(moleculesCount) {
      listOf(
        AfHubTile(
          id = "posologies",
          title = "Posologies & Rein / EER",
          subtitle = "$moleculesCount mol. · adulte, enfant, DFG & dialyse",
          color = Color(0xFF0D9488),
          icon = Icons.Rounded.Vaccines,
          onClick = onOpenPosologies,
        ),
        AfHubTile(
          id = "spectres",
          title = "Spectres d’activité ATB",
          subtitle = "36 molécules × 12 germes",
          color = Color(0xFF0284C7),
          icon = Icons.Rounded.GridOn,
          onClick = onOpenSpectres,
        ),
        AfHubTile(
          id = "antibioprophylaxie_sfar",
          title = "Antibioprophylaxie (SFAR)",
          subtitle = "Par chirurgie, réinjection & allergie",
          color = Color(0xFF00A0D2),
          icon = Icons.Rounded.MedicalServices,
          onClick = { onOpenModule("antibioprophylaxie_sfar") },
        ),
        AfHubTile(
          id = "atb_probabiliste_rea",
          title = "Probabiliste Réa",
          subtitle = "Par foyer infectieux & BMR",
          color = Color(0xFF10B981),
          icon = Icons.Rounded.Biotech,
          onClick = { onOpenModule("atb_probabiliste_rea") },
        ),
        AfHubTile(
          id = "allergie_betalactamines",
          title = "Allergie Bêta-lactamines",
          subtitle = "Chaînes R1 & réactions croisées",
          color = Color(0xFFDF8C1A),
          icon = Icons.Rounded.WarningAmber,
          onClick = { onOpenModule("allergie_betalactamines") },
        ),
        AfHubTile(
          id = "stp_perfusions_atb",
          title = "STP & Perfusions",
          subtitle = "PSE continu, pics/résiduelles & obésité",
          color = Color(0xFF6366F1),
          icon = Icons.Rounded.Schedule,
          onClick = { onOpenModule("stp_perfusions_atb") },
        ),
      )
    }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      VitalisMobileTopBar(
        title = "Anti-infectieux",
        subtitle = "Hub clinique · 6 sous-rubriques",
        showBack = showBack,
        onBack = onBack,
        containerColor = AzureBlue,
        contentColor = Color.White,
        isDark = isDark,
        onToggleTheme = onToggleTheme,
      )
    },
    bottomBar = bottomBar,
  ) { innerPadding ->
    Column(
      modifier =
        Modifier.fillMaxSize()
          .padding(innerPadding)
          .padding(horizontal = 12.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      tiles.chunked(2).forEach { rowTiles ->
        Row(
          modifier = Modifier.fillMaxWidth().weight(1f),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          rowTiles.forEach { tile ->
            val interactionSource = remember { MutableInteractionSource() }
            Surface(
              modifier =
                Modifier.weight(1f)
                  .fillMaxSize()
                  .clip(RoundedCornerShape(12.dp))
                  .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(color = Color.White),
                    onClick = tile.onClick,
                  ),
              shape = RoundedCornerShape(12.dp),
              color = tile.color,
              shadowElevation = 2.dp,
            ) {
              Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
              ) {
                Icon(
                  imageVector = tile.icon,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(36.dp),
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = tile.title,
                  fontSize = 14.5.sp,
                  lineHeight = 17.5.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = Color.White,
                  textAlign = TextAlign.Center,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = tile.subtitle,
                  fontSize = 11.5.sp,
                  lineHeight = 14.sp,
                  color = Color.White.copy(alpha = 0.85f),
                  textAlign = TextAlign.Center,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      }
    }
  }
}

private data class SpectrumCellDetail(
  val molecule: SpectrumMolecule,
  val germ: SpectrumGerm,
  val cell: SpectrumCell,
  val linkedNote: SpectrumClinicalNote?,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AntibioticsSpectrumScreen(
  viewModel: VitalisViewModel,
  isDark: Boolean,
  onToggleTheme: () -> Unit,
  onBack: () -> Unit,
) {
  val spectrum by
    produceState<AntibioticsSpectrumData?>(initialValue = null) {
      value = viewModel.loadSpectrumData()
    }

  var selectedTab by rememberSaveable { mutableIntStateOf(0) }
  var selectedGermId by rememberSaveable { mutableStateOf("strepto_pneumo") }
  var showInactiveForGerm by rememberSaveable { mutableStateOf(false) }
  var atbQuery by rememberSaveable { mutableStateOf("") }
  var expandedMoleculeId by rememberSaveable { mutableStateOf<String?>(null) }
  var notesExpanded by rememberSaveable { mutableStateOf(false) }
  var selectedCellDetail by remember { mutableStateOf<SpectrumCellDetail?>(null) }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      VitalisMobileTopBar(
        title = "Spectres d’activité ATB",
        subtitle = spectrum?.let { "${it.molecules.size} molécules × ${it.germs.size} germes" } ?: "Chargement…",
        showBack = true,
        onBack = onBack,
        containerColor = AzureBlue,
        contentColor = Color.White,
        isDark = isDark,
        onToggleTheme = onToggleTheme,
      )
    },
  ) { innerPadding ->
    val data = spectrum
    if (data == null) {
      Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
      }
      return@Scaffold
    }

    val noteByMarker = remember(data) { data.clinicalNotes.associateBy { it.marker } }

    Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
      val tabs = listOf("Par germe", "Par antibiotique", "Tableau complet")
      SecondaryTabRow(selectedTabIndex = selectedTab) {
        tabs.forEachIndexed { idx, label ->
          Tab(
            selected = selectedTab == idx,
            onClick = { selectedTab = idx },
            text = { Text(label, fontSize = 12.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
          )
        }
      }

      SpectrumLegendStrip(isDark = isDark)
      SpectrumNotesAccordion(
        notes = data.clinicalNotes,
        expanded = notesExpanded,
        onToggle = { notesExpanded = !notesExpanded },
      )
      HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)

      when (selectedTab) {
        0 -> {
          val activeGerm = data.germs.firstOrNull { it.id == selectedGermId } ?: data.germs.first()
          LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            items(data.germs, key = { it.id }) { germ ->
              FilterChip(
                selected = germ.id == activeGerm.id,
                onClick = { selectedGermId = germ.id },
                label = { Text(germ.short.ifBlank { germ.name }, fontSize = 12.sp) },
              )
            }
          }
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = activeGerm.name,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.weight(1f),
            )
            FilterChip(
              selected = showInactiveForGerm,
              onClick = { showInactiveForGerm = !showInactiveForGerm },
              label = { Text(if (showInactiveForGerm) "Tous (− inclus)" else "Actifs seul.", fontSize = 11.5.sp) },
            )
          }

          val orderedLevels = if (showInactiveForGerm) listOf("++", "+", "±", "-") else listOf("++", "+", "±")
          val groupedByLevel =
            remember(data, activeGerm.id, showInactiveForGerm) {
              orderedLevels.mapNotNull { lvl ->
                val list =
                  data.molecules.mapNotNull { mol ->
                    val cell = mol.spectra[activeGerm.id] ?: return@mapNotNull null
                    if (cell.level == lvl) mol to cell else null
                  }
                if (list.isEmpty()) null else lvl to list
              }
            }

          LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            groupedByLevel.forEach { (lvl, rows) ->
              item(key = "hdr_$lvl") {
                val (bg, fg) = spectrumLevelColors(lvl, isDark)
                Surface(
                  color = bg,
                  shape = RoundedCornerShape(8.dp),
                ) {
                  Text(
                    text = "${levelTitle(lvl)} (${rows.size})",
                    color = fg,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                  )
                }
              }
              items(rows, key = { "g_${activeGerm.id}_${it.first.id}" }) { (mol, cell) ->
                Surface(
                  modifier =
                    Modifier.fillMaxWidth()
                      .clip(RoundedCornerShape(12.dp))
                      .clickable {
                        selectedCellDetail =
                          SpectrumCellDetail(mol, activeGerm, cell, cell.noteRef?.let { noteByMarker[it] })
                      },
                  shape = RoundedCornerShape(12.dp),
                  color = MaterialTheme.colorScheme.surface,
                  border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    SpectrumLevelPill(cell = cell, isDark = isDark)
                    Column(modifier = Modifier.weight(1f)) {
                      Text(
                        text = mol.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                      )
                      Text(
                        text = mol.family,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                      if (cell.note.isNotBlank()) {
                        Text(
                          text = cell.note,
                          style = MaterialTheme.typography.bodySmall,
                          color = MaterialTheme.colorScheme.primary,
                          modifier = Modifier.padding(top = 2.dp),
                        )
                      }
                    }
                  }
                }
              }
            }
          }
        }

        1 -> {
          Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
            VitalisSearchPill(
              query = atbQuery,
              onQueryChange = { atbQuery = it },
              placeholder = "Filtrer un antibiotique ou une famille…",
            )
          }
          val needle = remember(atbQuery) { normalizeFold(atbQuery) }
          val filteredMols =
            remember(data, needle) {
              if (needle.isBlank()) data.molecules
              else {
                data.molecules.filter {
                  normalizeFold(it.name).contains(needle) || normalizeFold(it.family).contains(needle)
                }
              }
            }
          val families = remember(filteredMols) { filteredMols.groupBy { it.family } }

          LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            families.forEach { (family, mols) ->
              item(key = "fam_$family") {
                Text(
                  text = family,
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.padding(top = 6.dp, bottom = 2.dp),
                )
              }
              items(mols, key = { "mol_${it.id}" }) { mol ->
                val isExp = expandedMoleculeId == mol.id
                Surface(
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(14.dp),
                  color = MaterialTheme.colorScheme.surface,
                  border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                  Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                      modifier =
                        Modifier.fillMaxWidth()
                          .clickable { expandedMoleculeId = if (isExp) null else mol.id }
                          .padding(horizontal = 14.dp, vertical = 12.dp),
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Column(modifier = Modifier.weight(1f)) {
                        Text(
                          text = mol.name,
                          style = MaterialTheme.typography.titleSmall,
                          fontWeight = FontWeight.SemiBold,
                        )
                        val activeSummary =
                          data.germs.mapNotNull { g ->
                            val lv = mol.spectra[g.id]?.level
                            if (lv == "++" || lv == "+") "${g.short.ifBlank { g.name }} ($lv)" else null
                          }.take(4).joinToString(" · ")
                        if (activeSummary.isNotBlank()) {
                          Text(
                            text = activeSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                          )
                        }
                      }
                      Icon(
                        imageVector =
                          if (isExp) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                    if (isExp) {
                      HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
                      Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                      ) {
                        data.germs.forEach { germ ->
                          val cell = mol.spectra[germ.id] ?: SpectrumCell("-")
                          Row(
                            modifier =
                              Modifier.fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                  selectedCellDetail =
                                    SpectrumCellDetail(mol, germ, cell, cell.noteRef?.let { noteByMarker[it] })
                                }
                                .padding(vertical = 4.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                          ) {
                            SpectrumLevelPill(cell = cell, isDark = isDark)
                            Column(modifier = Modifier.weight(1f)) {
                              Text(
                                text = germ.name,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                              )
                              if (cell.note.isNotBlank()) {
                                Text(
                                  text = cell.note,
                                  style = MaterialTheme.typography.labelSmall,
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
            }
          }
        }

        else -> {
          val hScroll = rememberScrollState()
          val vScroll = rememberScrollState()
          val leftColWidth = 148.dp
          val cellWidth = 76.dp
          val rowHeight = 52.dp

          Column(modifier = Modifier.weight(1f).fillMaxWidth()) {
            // En-tête figé en haut (Molécule figée à gauche + 12 Germes synchronisés)
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .background(Color(0xFF0F172A)),
            ) {
              Box(
                modifier =
                  Modifier.width(leftColWidth)
                    .height(52.dp)
                    .border(0.5.dp, Color(0xFF334155))
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.CenterStart,
              ) {
                Text(
                  text = "Molécule",
                  color = Color.White,
                  fontWeight = FontWeight.Bold,
                  fontSize = 12.sp,
                )
              }
              Row(modifier = Modifier.horizontalScroll(hScroll)) {
                data.germs.forEach { germ ->
                  Box(
                    modifier =
                      Modifier.width(cellWidth)
                        .height(52.dp)
                        .border(0.5.dp, Color(0xFF334155))
                        .padding(4.dp),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = germ.short.ifBlank { germ.name },
                      color = Color.White,
                      fontWeight = FontWeight.SemiBold,
                      fontSize = 10.5.sp,
                      lineHeight = 12.5.sp,
                      textAlign = TextAlign.Center,
                      maxLines = 3,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }
              }
            }

            // Corps scrollable verticalement avec colonne gauche figée
            Row(
              modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(vScroll),
            ) {
              Column(modifier = Modifier.width(leftColWidth)) {
                data.molecules.forEach { mol ->
                  Box(
                    modifier =
                      Modifier.fillMaxWidth()
                        .height(rowHeight)
                        .background(MaterialTheme.colorScheme.surface)
                        .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    contentAlignment = Alignment.CenterStart,
                  ) {
                    Text(
                      text = mol.name,
                      fontSize = 11.sp,
                      lineHeight = 13.5.sp,
                      fontWeight = FontWeight.SemiBold,
                      maxLines = 3,
                      overflow = TextOverflow.Ellipsis,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                  }
                }
              }

              Column(modifier = Modifier.horizontalScroll(hScroll)) {
                data.molecules.forEach { mol ->
                  Row {
                    data.germs.forEach { germ ->
                      val cell = mol.spectra[germ.id] ?: SpectrumCell("-")
                      val (bg, fg) = spectrumLevelColors(cell.level, isDark)
                      Box(
                        modifier =
                          Modifier.width(cellWidth)
                            .height(rowHeight)
                            .background(bg)
                            .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                            .clickable {
                              selectedCellDetail =
                                SpectrumCellDetail(mol, germ, cell, cell.noteRef?.let { noteByMarker[it] })
                            }
                            .padding(3.dp),
                        contentAlignment = Alignment.Center,
                      ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                          Text(
                            text = cell.label ?: cell.level,
                            color = fg,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                          )
                          if (cell.note.isNotBlank()) {
                            Text(
                              text = cell.note,
                              color = fg.copy(alpha = 0.9f),
                              fontSize = 8.5.sp,
                              lineHeight = 9.5.sp,
                              maxLines = 1,
                              overflow = TextOverflow.Ellipsis,
                              textAlign = TextAlign.Center,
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
        }
      }
    }
  }

  selectedCellDetail?.let { detail ->
    val (bg, fg) = spectrumLevelColors(detail.cell.level, isDark)
    AlertDialog(
      onDismissRequest = { selectedCellDetail = null },
      title = { Text(detail.molecule.name, fontWeight = FontWeight.Bold, fontSize = 17.sp) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = detail.molecule.family,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = detail.germ.name,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
          )
          Surface(color = bg, shape = RoundedCornerShape(8.dp)) {
            Text(
              text = "${detail.cell.label ?: detail.cell.level} — ${levelTitle(detail.cell.level)}",
              color = fg,
              fontWeight = FontWeight.Bold,
              fontSize = 13.sp,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            )
          }
          if (detail.cell.note.isNotBlank()) {
            Text(
              text = "Précision : ${detail.cell.note}",
              style = MaterialTheme.typography.bodyMedium,
            )
          }
          detail.linkedNote?.let { note ->
            Surface(
              color = MaterialTheme.colorScheme.surfaceVariant,
              shape = RoundedCornerShape(10.dp),
            ) {
              Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                  text = "Note ${note.marker} · ${note.title}",
                  fontWeight = FontWeight.Bold,
                  fontSize = 12.5.sp,
                )
                Text(text = note.text, fontSize = 12.sp)
              }
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { selectedCellDetail = null }) { Text("Fermer") }
      },
    )
  }
}

@Composable
private fun SpectrumLegendStrip(isDark: Boolean) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .horizontalScroll(rememberScrollState())
        .padding(horizontal = 12.dp, vertical = 6.dp),
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    listOf(
      "++" to "Très actif",
      "+" to "Actif",
      "±" to "Variable",
      "-" to "Inactif",
    ).forEach { (lvl, lbl) ->
      val (bg, fg) = spectrumLevelColors(lvl, isDark)
      Surface(color = bg, shape = RoundedCornerShape(8.dp)) {
        Text(
          text = "$lvl $lbl",
          color = fg,
          fontSize = 11.sp,
          fontWeight = FontWeight.SemiBold,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
      }
    }
  }
}

@Composable
private fun SpectrumNotesAccordion(
  notes: List<SpectrumClinicalNote>,
  expanded: Boolean,
  onToggle: () -> Unit,
) {
  if (notes.isEmpty()) return
  Surface(
    modifier =
      Modifier.fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 4.dp)
        .clip(RoundedCornerShape(10.dp))
        .clickable(onClick = onToggle),
    shape = RoundedCornerShape(10.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
    border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Rounded.Info,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = "Notes cliniques (${notes.size})",
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.SemiBold,
          modifier = Modifier.weight(1f),
        )
        Icon(
          imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
          contentDescription = null,
        )
      }
      if (expanded) {
        Spacer(modifier = Modifier.height(6.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          notes.forEach { n ->
            Text(
              text = "${n.marker} ${n.title} : ${n.text}",
              style = MaterialTheme.typography.bodySmall,
              lineHeight = 16.sp,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun SpectrumLevelPill(cell: SpectrumCell, isDark: Boolean) {
  val (bg, fg) = spectrumLevelColors(cell.level, isDark)
  Surface(
    color = bg,
    shape = RoundedCornerShape(8.dp),
    modifier = Modifier.defaultMinSize(minWidth = 42.dp),
  ) {
    Text(
      text = cell.label ?: cell.level,
      color = fg,
      fontWeight = FontWeight.Bold,
      fontSize = 13.sp,
      textAlign = TextAlign.Center,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ModularAntiInfectieuxScreen(
  spec: AntiInfectieuxModuleSpec,
  viewModel: VitalisViewModel,
  isDark: Boolean,
  onToggleTheme: () -> Unit,
  onBack: () -> Unit,
) {
  val payloadState by
    produceState<Pair<Boolean, ModularAntiInfectieuxPayload?>>(initialValue = false to null, spec.id) {
      value = true to viewModel.loadModularAntiInfectieux(spec)
    }

  var query by rememberSaveable(spec.id) { mutableStateOf("") }
  var selectedCategory by rememberSaveable(spec.id) { mutableStateOf("Toutes") }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      VitalisMobileTopBar(
        title = spec.title,
        subtitle = spec.subtitle,
        showBack = true,
        onBack = onBack,
        containerColor = Color(spec.colorHex),
        contentColor = Color.White,
        isDark = isDark,
        onToggleTheme = onToggleTheme,
      )
    },
  ) { innerPadding ->
    val (loaded, payload) = payloadState
    if (!loaded) {
      Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
      }
      return@Scaffold
    }

    if (payload == null) {
      Column(
        modifier =
          Modifier.fillMaxSize()
            .padding(innerPadding)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
      ) {
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Surface(
              color = Color(spec.colorHex).copy(alpha = 0.14f),
              shape = RoundedCornerShape(14.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = Color(spec.colorHex),
                modifier = Modifier.padding(12.dp).size(32.dp),
              )
            }
            Text(
              text = "Module prêt — en attente du fichier ${spec.assetFile}",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              textAlign = TextAlign.Center,
            )
            Text(
              text = "Aucune donnée médicale n'a été inventée. Dès que ${spec.assetFile} sera ajouté dans app/src/main/assets/, ce module s'affichera automatiquement avec :",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
            )
            Column(
              modifier = Modifier.fillMaxWidth(),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              spec.capabilities.forEach { cap ->
                Text(
                  text = "• $cap",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedButton(onClick = onBack) {
              Text("Retour au hub Anti-infectieux")
            }
          }
        }
      }
      return@Scaffold
    }

    val needle = remember(query) { normalizeFold(query) }
    val filteredEntries =
      remember(payload, needle, selectedCategory) {
        payload.entries.filter { entry ->
          val matchCat = selectedCategory == "Toutes" || entry.category == selectedCategory
          val matchQ =
            needle.isBlank() ||
              normalizeFold(entry.title).contains(needle) ||
              normalizeFold(entry.summary).contains(needle) ||
              entry.details.any { normalizeFold("${it.first} ${it.second}").contains(needle) }
          matchCat && matchQ
        }
      }

    Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
      Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
        VitalisSearchPill(
          query = query,
          onQueryChange = { query = it },
          placeholder = "Rechercher dans ${spec.title}…",
        )
      }
      if (payload.categories.size > 1) {
        LazyRow(
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          item {
            FilterChip(
              selected = selectedCategory == "Toutes",
              onClick = { selectedCategory = "Toutes" },
              label = { Text("Toutes") },
            )
          }
          items(payload.categories) { cat ->
            FilterChip(
              selected = selectedCategory == cat,
              onClick = { selectedCategory = cat },
              label = { Text(cat) },
            )
          }
        }
      }

      LazyColumn(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        items(filteredEntries, key = { it.id }) { entry ->
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                  text = entry.title,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.weight(1f),
                )
                if (entry.category.isNotBlank()) {
                  Surface(
                    color = Color(spec.colorHex).copy(alpha = 0.14f),
                    shape = RoundedCornerShape(8.dp),
                  ) {
                    Text(
                      text = entry.category,
                      color = Color(spec.colorHex),
                      fontSize = 11.sp,
                      fontWeight = FontWeight.SemiBold,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                  }
                }
              }
              if (entry.badges.isNotEmpty()) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  entry.badges.forEach { badge ->
                    val isDanger = badge.severity.equals("danger", ignoreCase = true)
                    val bg = if (isDanger) Color(0xFFFEE2E2) else Color(0xFFFEF3C7)
                    val fg = if (isDanger) Color(0xFF991B1B) else Color(0xFF92400E)
                    Surface(color = bg, shape = RoundedCornerShape(8.dp)) {
                      Text(
                        text = badge.label,
                        color = fg,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                      )
                    }
                  }
                }
              }
              if (entry.summary.isNotBlank()) {
                Text(text = entry.summary, style = MaterialTheme.typography.bodySmall)
              }
              entry.details.forEach { (k, v) ->
                Text(
                  text = "$k : $v",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              entry.table?.let { tbl ->
                ModularComparativeTable(table = tbl)
              }
            }
          }
        }
        items(payload.tables.indices.toList()) { idx ->
          ModularComparativeTable(table = payload.tables[idx])
        }
      }
    }
  }
}

@Composable
private fun ModularComparativeTable(table: ModularTableData) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(10.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
    border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(modifier = Modifier.horizontalScroll(rememberScrollState()).padding(8.dp)) {
      if (table.title.isNotBlank()) {
        Text(
          text = table.title,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.padding(bottom = 6.dp),
        )
      }
      if (table.headers.isNotEmpty()) {
        Row {
          table.headers.forEach { h ->
            Text(
              text = h,
              fontWeight = FontWeight.Bold,
              fontSize = 11.5.sp,
              modifier = Modifier.width(120.dp).padding(6.dp),
            )
          }
        }
        HorizontalDivider(thickness = 0.5.dp)
      }
      table.rows.forEach { r ->
        Row {
          r.forEach { cell ->
            Text(
              text = cell,
              fontSize = 11.5.sp,
              modifier = Modifier.width(120.dp).padding(6.dp),
            )
          }
        }
        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
      }
    }
  }
}

private fun spectrumLevelColors(level: String, isDark: Boolean): Pair<Color, Color> =
  when (level) {
    "++" ->
      if (isDark) Color(0xFF14532D) to Color(0xFFDCFCE7)
      else Color(0xFFDDF6E4) to Color(0xFF14532D)
    "+" ->
      if (isDark) Color(0xFF1E3A8A) to Color(0xFFDBEAFE)
      else Color(0xFFDBEAFE) to Color(0xFF1E40AF)
    "±" ->
      if (isDark) Color(0xFF713F12) to Color(0xFFFEF9C3)
      else Color(0xFFFEF3C7) to Color(0xFF854D0E)
    else ->
      if (isDark) Color(0xFF7F1D1D) to Color(0xFFFEE2E2)
      else Color(0xFFFEE2E2) to Color(0xFF991B1B)
  }

private fun levelTitle(level: String): String =
  when (level) {
    "++" -> "Très actif / référence"
    "+" -> "Actif"
    "±" -> "Activité variable"
    else -> "Inactif / résistant"
  }

private fun normalizeFold(input: String): String {
  val decomposed = Normalizer.normalize(input.trim().lowercase(), Normalizer.Form.NFD)
  return Pattern.compile("\\p{InCombiningDiacriticalMarks}+").matcher(decomposed).replaceAll("")
}
