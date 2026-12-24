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
import com.vitalis.protocols.data.AllergieBetalactaminesData
import com.vitalis.protocols.data.AntiInfectieuxModuleSpec
import com.vitalis.protocols.data.AntibioprophylaxieSfarData
import com.vitalis.protocols.data.AntibioticsSpectrumData
import com.vitalis.protocols.data.AtbProbabilisteReaData
import com.vitalis.protocols.data.SpectrumCell
import com.vitalis.protocols.data.SpectrumClinicalNote
import com.vitalis.protocols.data.SpectrumGerm
import com.vitalis.protocols.data.SpectrumMolecule
import com.vitalis.protocols.data.StpPerfusionsAtbData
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

@Composable
fun ModularAntiInfectieuxScreen(
  spec: AntiInfectieuxModuleSpec,
  viewModel: VitalisViewModel,
  isDark: Boolean,
  onToggleTheme: () -> Unit,
  onBack: () -> Unit,
) {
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
    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
      when (spec.id) {
        "antibioprophylaxie_sfar" ->
          SfarProphylaxisBody(spec = spec, viewModel = viewModel, isDark = isDark, onBack = onBack)
        "atb_probabiliste_rea" ->
          ReaProbabilisteBody(spec = spec, viewModel = viewModel, isDark = isDark, onBack = onBack)
        "allergie_betalactamines" ->
          AllergieBlBody(spec = spec, viewModel = viewModel, isDark = isDark, onBack = onBack)
        "stp_perfusions_atb" ->
          StpPerfusionsBody(spec = spec, viewModel = viewModel, isDark = isDark, onBack = onBack)
        else ->
          MissingModuleJsonCard(spec = spec, onBack = onBack)
      }
    }
  }
}

@Composable
private fun SfarProphylaxisBody(
  spec: AntiInfectieuxModuleSpec,
  viewModel: VitalisViewModel,
  isDark: Boolean,
  onBack: () -> Unit,
) {
  val state by
    produceState<Pair<Boolean, AntibioprophylaxieSfarData?>>(initialValue = false to null) {
      value = true to viewModel.loadSfarData()
    }
  if (!state.first) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
    return
  }
  val data = state.second ?: run { MissingModuleJsonCard(spec = spec, onBack = onBack); return }

  var query by rememberSaveable { mutableStateOf("") }
  var selectedSpec by rememberSaveable { mutableStateOf("Toutes") }
  var rulesExpanded by rememberSaveable { mutableStateOf(false) }
  val needle = remember(query) { normalizeFold(query) }

  val filteredGroups =
    remember(data, selectedSpec, needle) {
      data.specialties.mapNotNull { grp ->
        if (selectedSpec != "Toutes" && grp.specialty != selectedSpec) return@mapNotNull null
        val procs =
          grp.procedures.filter { p ->
            needle.isBlank() ||
              normalizeFold("${grp.specialty} ${p.act} ${p.firstLine} ${p.allergy} ${p.notes}").contains(needle)
          }
        if (procs.isEmpty()) null else grp.copy(procedures = procs)
      }
    }

  Column(modifier = Modifier.fillMaxSize()) {
    Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
      VitalisSearchPill(query = query, onQueryChange = { query = it }, placeholder = "Chirurgie, acte, antibiotique…")
    }
    LazyRow(
      contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      item {
        FilterChip(selected = selectedSpec == "Toutes", onClick = { selectedSpec = "Toutes" }, label = { Text("Toutes") })
      }
      items(data.specialties, key = { it.specialty }) { grp ->
        FilterChip(
          selected = selectedSpec == grp.specialty,
          onClick = { selectedSpec = grp.specialty },
          label = { Text(grp.specialty, fontSize = 12.sp) },
        )
      }
    }

    LazyColumn(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      contentPadding = PaddingValues(12.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      if (data.generalRules.isNotEmpty()) {
        item(key = "sfar_rules") {
          ExpandableInfoCard(
            title = "Règles générales SFAR 2024 (${data.generalRules.size})",
            expanded = rulesExpanded,
            onToggle = { rulesExpanded = !rulesExpanded },
            accent = Color(spec.colorHex),
          ) {
            data.generalRules.forEach { r ->
              Text(text = "• ${r.label} : ${r.detail}", style = MaterialTheme.typography.bodySmall, lineHeight = 17.sp)
            }
          }
        }
      }

      filteredGroups.forEach { grp ->
        item(key = "hdr_${grp.specialty}") {
          Text(
            text = grp.specialty,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = Color(spec.colorHex),
            modifier = Modifier.padding(top = 4.dp),
          )
        }
        items(grp.procedures, key = { "${grp.specialty}_${it.act}" }) { p ->
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Text(text = p.act, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
              ClinicalHighlightBox(
                label = "1re intention",
                text = p.firstLine,
                bg = if (isDark) Color(0xFF0C4A6E) else Color(0xFFE0F2FE),
                fg = if (isDark) Color(0xFFE0F2FE) else Color(0xFF0369A1),
              )
              if (p.reinjection != "—" && p.reinjection.isNotBlank()) {
                KeyValueLine("Réinjection", p.reinjection)
              }
              if (p.duration != "—" && p.duration.isNotBlank()) {
                KeyValueLine("Durée", p.duration)
              }
              if (p.allergy != "—" && p.allergy.isNotBlank()) {
                ClinicalHighlightBox(
                  label = "Allergie",
                  text = p.allergy,
                  bg = if (isDark) Color(0xFF78350F) else Color(0xFFFEF3C7),
                  fg = if (isDark) Color(0xFFFEF3C7) else Color(0xFF92400E),
                )
              }
              if (p.notes.isNotBlank()) {
                Text(text = p.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ReaProbabilisteBody(
  spec: AntiInfectieuxModuleSpec,
  viewModel: VitalisViewModel,
  isDark: Boolean,
  onBack: () -> Unit,
) {
  val state by
    produceState<Pair<Boolean, AtbProbabilisteReaData?>>(initialValue = false to null) {
      value = true to viewModel.loadReaData()
    }
  if (!state.first) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
    return
  }
  val data = state.second ?: run { MissingModuleJsonCard(spec = spec, onBack = onBack); return }

  var query by rememberSaveable { mutableStateOf("") }
  var selectedCat by rememberSaveable { mutableStateOf("Tous") }
  var rulesExpanded by rememberSaveable { mutableStateOf(false) }
  val needle = remember(query) { normalizeFold(query) }
  val categories = remember(data) { data.foci.map { it.category }.filter { it.isNotBlank() }.distinct() }
  val filteredFoci =
    remember(data, selectedCat, needle) {
      data.foci.filter { f ->
        (selectedCat == "Tous" || f.category == selectedCat) &&
          (needle.isBlank() ||
            normalizeFold("${f.name} ${f.category} ${f.firstLine} ${f.bmrOrShock} ${f.allergy} ${f.keyPoints.joinToString(" ")}").contains(needle))
      }
    }

  Column(modifier = Modifier.fillMaxSize()) {
    Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
      VitalisSearchPill(query = query, onQueryChange = { query = it }, placeholder = "Foyer, germe, BMR, molécule…")
    }
    LazyRow(
      contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      item { FilterChip(selected = selectedCat == "Tous", onClick = { selectedCat = "Tous" }, label = { Text("Tous") }) }
      items(categories) { cat ->
        FilterChip(selected = selectedCat == cat, onClick = { selectedCat = cat }, label = { Text(cat, fontSize = 12.sp) })
      }
    }

    LazyColumn(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      contentPadding = PaddingValues(12.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      if (data.universalRules.isNotEmpty()) {
        item(key = "rea_rules") {
          ExpandableInfoCard(
            title = "Règles universelles (${data.universalRules.size})",
            expanded = rulesExpanded,
            onToggle = { rulesExpanded = !rulesExpanded },
            accent = Color(spec.colorHex),
          ) {
            data.universalRules.forEach { r ->
              Text(text = "• $r", style = MaterialTheme.typography.bodySmall, lineHeight = 17.sp)
            }
          }
        }
      }

      items(filteredFoci, key = { it.id }) { f ->
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = f.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
              )
              if (f.category.isNotBlank()) {
                Surface(color = Color(spec.colorHex).copy(alpha = 0.14f), shape = RoundedCornerShape(8.dp)) {
                  Text(
                    text = f.category,
                    color = Color(spec.colorHex),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                  )
                }
              }
            }
            ClinicalHighlightBox(
              label = "1re intention",
              text = f.firstLine,
              bg = if (isDark) Color(0xFF14532D) else Color(0xFFDDF6E4),
              fg = if (isDark) Color(0xFFDCFCE7) else Color(0xFF14532D),
            )
            if (f.bmrOrShock.isNotBlank()) {
              ClinicalHighlightBox(
                label = "Choc / BMR / Risque spécifique",
                text = f.bmrOrShock,
                bg = if (isDark) Color(0xFF7F1D1D) else Color(0xFFFEE2E2),
                fg = if (isDark) Color(0xFFFEE2E2) else Color(0xFF991B1B),
              )
            }
            if (f.allergy.isNotBlank()) {
              ClinicalHighlightBox(
                label = "Allergie",
                text = f.allergy,
                bg = if (isDark) Color(0xFF78350F) else Color(0xFFFEF3C7),
                fg = if (isDark) Color(0xFFFEF3C7) else Color(0xFF92400E),
              )
            }
            if (f.duration.isNotBlank()) {
              KeyValueLine("Durée", f.duration)
            }
            f.keyPoints.forEach { kp ->
              Text(text = "• $kp", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AllergieBlBody(
  spec: AntiInfectieuxModuleSpec,
  viewModel: VitalisViewModel,
  isDark: Boolean,
  onBack: () -> Unit,
) {
  val state by
    produceState<Pair<Boolean, AllergieBetalactaminesData?>>(initialValue = false to null) {
      value = true to viewModel.loadAllergieData()
    }
  if (!state.first) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
    return
  }
  val data = state.second ?: run { MissingModuleJsonCard(spec = spec, onBack = onBack); return }

  var query by rememberSaveable { mutableStateOf("") }
  var factsExpanded by rememberSaveable { mutableStateOf(true) }
  val needle = remember(query) { normalizeFold(query) }
  val filteredMatrix =
    remember(data, needle) {
      if (needle.isBlank()) data.quickMatrix
      else data.quickMatrix.filter { normalizeFold("${it.culprit} ${it.safe} ${it.caution} ${it.avoid}").contains(needle) }
    }

  Column(modifier = Modifier.fillMaxSize()) {
    Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
      VitalisSearchPill(query = query, onQueryChange = { query = it }, placeholder = "Filtrer la matrice (Amox, Céfazoline…)…")
    }
    LazyColumn(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      contentPadding = PaddingValues(12.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      if (data.keyFacts.isNotEmpty()) {
        item(key = "all_facts") {
          ExpandableInfoCard(
            title = "Points essentiels R1 (${data.keyFacts.size})",
            expanded = factsExpanded,
            onToggle = { factsExpanded = !factsExpanded },
            accent = Color(spec.colorHex),
          ) {
            data.keyFacts.forEach { f -> Text(text = "• $f", style = MaterialTheme.typography.bodySmall, lineHeight = 17.sp) }
          }
        }
      }

      if (needle.isBlank() && data.riskStratification.isNotEmpty()) {
        item(key = "hdr_risk") {
          Text("Stratification du risque", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color(spec.colorHex))
        }
        items(data.riskStratification, key = { it.level }) { risk ->
          val accent = runCatching { Color(android.graphics.Color.parseColor(risk.color)) }.getOrDefault(Color(spec.colorHex))
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.2.dp, accent.copy(alpha = 0.65f)),
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Text(text = risk.level, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = accent)
              Text(text = risk.action, style = MaterialTheme.typography.bodySmall)
            }
          }
        }
      }

      if (needle.isBlank() && data.r1Groups.isNotEmpty()) {
        item(key = "hdr_r1") {
          Text("Groupes à chaîne R1 similaire", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color(spec.colorHex))
        }
        items(data.r1Groups, key = { it.group }) { grp ->
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Text(text = grp.group, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
              FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                grp.molecules.forEach { m ->
                  Surface(color = Color(spec.colorHex).copy(alpha = 0.14f), shape = RoundedCornerShape(8.dp)) {
                    Text(
                      text = m,
                      color = if (isDark) Color(0xFFFDE68A) else Color(0xFF92400E),
                      fontSize = 12.sp,
                      fontWeight = FontWeight.SemiBold,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                  }
                }
              }
              Text(text = grp.warning, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
          }
        }
      }

      item(key = "hdr_mat") {
        Text("Matrice rapide des réactions croisées", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color(spec.colorHex))
      }
      items(filteredMatrix, key = { it.culprit }) { row ->
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(text = "Allergie : ${row.culprit}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            ClinicalHighlightBox(
              label = "Utilisables",
              text = row.safe,
              bg = if (isDark) Color(0xFF14532D) else Color(0xFFDDF6E4),
              fg = if (isDark) Color(0xFFDCFCE7) else Color(0xFF14532D),
            )
            if (row.caution.isNotBlank() && row.caution != "—") {
              ClinicalHighlightBox(
                label = "Prudence",
                text = row.caution,
                bg = if (isDark) Color(0xFF713F12) else Color(0xFFFEF3C7),
                fg = if (isDark) Color(0xFFFEF9C3) else Color(0xFF854D0E),
              )
            }
            ClinicalHighlightBox(
              label = "À éviter",
              text = row.avoid,
              bg = if (isDark) Color(0xFF7F1D1D) else Color(0xFFFEE2E2),
              fg = if (isDark) Color(0xFFFEE2E2) else Color(0xFF991B1B),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun StpPerfusionsBody(
  spec: AntiInfectieuxModuleSpec,
  viewModel: VitalisViewModel,
  isDark: Boolean,
  onBack: () -> Unit,
) {
  val state by
    produceState<Pair<Boolean, StpPerfusionsAtbData?>>(initialValue = false to null) {
      value = true to viewModel.loadStpData()
    }
  if (!state.first) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
    return
  }
  val data = state.second ?: run { MissingModuleJsonCard(spec = spec, onBack = onBack); return }

  var query by rememberSaveable { mutableStateOf("") }
  var selectedClass by rememberSaveable { mutableStateOf("Toutes") }
  var principlesExpanded by rememberSaveable { mutableStateOf(false) }
  val needle = remember(query) { normalizeFold(query) }
  val classes = remember(data) { data.molecules.map { it.drugClass }.filter { it.isNotBlank() }.distinct() }
  val filteredMols =
    remember(data, selectedClass, needle) {
      data.molecules.filter { m ->
        (selectedClass == "Toutes" || m.drugClass == selectedClass) &&
          (needle.isBlank() ||
            normalizeFold("${m.name} ${m.drugClass} ${m.loadingDose} ${m.maintenance} ${m.target} ${m.specialNotes}").contains(needle))
      }
    }

  Column(modifier = Modifier.fillMaxSize()) {
    Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
      VitalisSearchPill(query = query, onQueryChange = { query = it }, placeholder = "Molécule, PSE, cible, EERC…")
    }
    LazyRow(
      contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      item { FilterChip(selected = selectedClass == "Toutes", onClick = { selectedClass = "Toutes" }, label = { Text("Toutes") }) }
      items(classes) { cls ->
        FilterChip(selected = selectedClass == cls, onClick = { selectedClass = cls }, label = { Text(cls, fontSize = 12.sp) })
      }
    }

    LazyColumn(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      contentPadding = PaddingValues(12.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      if (data.pkpdPrinciples.isNotEmpty()) {
        item(key = "stp_princ") {
          ExpandableInfoCard(
            title = "Principes PK/PD & STP (${data.pkpdPrinciples.size})",
            expanded = principlesExpanded,
            onToggle = { principlesExpanded = !principlesExpanded },
            accent = Color(spec.colorHex),
          ) {
            data.pkpdPrinciples.forEach { p ->
              Text(text = "• ${p.title} : ${p.detail}", style = MaterialTheme.typography.bodySmall, lineHeight = 17.sp)
            }
          }
        }
      }

      items(filteredMols, key = { it.name }) { m ->
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(text = m.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
              if (m.drugClass.isNotBlank()) {
                Surface(color = Color(spec.colorHex).copy(alpha = 0.14f), shape = RoundedCornerShape(8.dp)) {
                  Text(
                    text = m.drugClass,
                    color = Color(spec.colorHex),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                  )
                }
              }
            }
            ClinicalHighlightBox(
              label = "Dose de charge",
              text = m.loadingDose,
              bg = if (isDark) Color(0xFF312E81) else Color(0xFFE0E7FF),
              fg = if (isDark) Color(0xFFE0E7FF) else Color(0xFF3730A3),
            )
            KeyValueLine("Entretien", m.maintenance)
            KeyValueLine("Stabilité", m.stability)
            ClinicalHighlightBox(
              label = "Cibles & toxicité",
              text = m.target,
              bg = if (isDark) Color(0xFF78350F) else Color(0xFFFEF3C7),
              fg = if (isDark) Color(0xFFFEF3C7) else Color(0xFF92400E),
            )
            if (m.specialNotes.isNotBlank()) {
              Text(text = m.specialNotes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }
          }
        }
      }

      if (data.obesityAndCrrt.isNotEmpty()) {
        item(key = "hdr_ob") {
          Text("Obésité, EER & Clairance augmentée", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color(spec.colorHex))
        }
        items(data.obesityAndCrrt, key = { it.situation }) { o ->
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(text = o.situation, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
              Text(text = o.rule, style = MaterialTheme.typography.bodySmall)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ExpandableInfoCard(
  title: String,
  expanded: Boolean,
  onToggle: () -> Unit,
  accent: Color,
  content: @Composable () -> Unit,
) {
  Surface(
    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable(onClick = onToggle),
    shape = RoundedCornerShape(12.dp),
    color = accent.copy(alpha = 0.08f),
    border = BorderStroke(0.8.dp, accent.copy(alpha = 0.35f)),
  ) {
    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(imageVector = Icons.Rounded.Info, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = accent, modifier = Modifier.weight(1f))
        Icon(imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = accent)
      }
      if (expanded) {
        content()
      }
    }
  }
}

@Composable
private fun ClinicalHighlightBox(
  label: String,
  text: String,
  bg: Color,
  fg: Color,
) {
  Surface(color = bg, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(text = label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = fg)
      Text(text = text, fontSize = 12.5.sp, lineHeight = 17.sp, color = fg)
    }
  }
}

@Composable
private fun KeyValueLine(label: String, value: String) {
  Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
    Text(text = label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Text(text = value, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
  }
}

@Composable
private fun MissingModuleJsonCard(
  spec: AntiInfectieuxModuleSpec,
  onBack: () -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxSize().padding(20.dp),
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
        Text(
          text = "Module prêt — en attente du fichier ${spec.assetFile}",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          textAlign = TextAlign.Center,
        )
        OutlinedButton(onClick = onBack) { Text("Retour au hub Anti-infectieux") }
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
