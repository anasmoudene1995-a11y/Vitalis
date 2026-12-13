package com.vitalis.protocols.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vitalis.protocols.data.DrugMonograph
import com.vitalis.protocols.data.Protocol
import com.vitalis.protocols.data.Specialty
import com.vitalis.protocols.ui.theme.CyanAccent
import com.vitalis.protocols.ui.theme.NavyPrimary
import com.vitalis.protocols.ui.theme.PositiveTeal
import com.vitalis.protocols.ui.theme.WarningAmber
import com.vitalis.protocols.ui.theme.parseHexColor

private enum class IndexFilter(val label: String) {
  ALL("Tout"),
  DRUGS("Médicaments"),
  PROTOCOLS("Protocoles"),
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun IndexScreen(
  initialQuery: String,
  searchDrugs: (String) -> List<DrugMonograph>,
  searchProtocols: (String) -> List<Protocol>,
  specialtyById: (String) -> Specialty?,
  onOpenDrawer: () -> Unit,
  onOpenDrug: (String) -> Unit,
  onOpenProtocol: (String) -> Unit,
  bottomBar: @Composable () -> Unit,
) {
  var query by remember(initialQuery) { mutableStateOf(initialQuery) }
  var filter by remember { mutableStateOf(IndexFilter.ALL) }

  val drugs = remember(query, filter) { if (filter == IndexFilter.PROTOCOLS) emptyList() else searchDrugs(query) }
  val protocols = remember(query, filter) { if (filter == IndexFilter.DRUGS) emptyList() else searchProtocols(query) }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Index", fontWeight = FontWeight.SemiBold) },
        navigationIcon = {
          IconButton(onClick = onOpenDrawer) {
            Icon(Icons.Rounded.Menu, contentDescription = "Ouvrir le menu")
          }
        },
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = NavyPrimary,
            titleContentColor = Color.White,
            navigationIconContentColor = Color.White,
          ),
      )
    },
    bottomBar = bottomBar,
  ) { innerPadding ->
    Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 16.dp, vertical = 10.dp),
      ) {
        OutlinedTextField(
          value = query,
          onValueChange = { query = it },
          modifier = Modifier.fillMaxWidth(),
          singleLine = true,
          placeholder = { Text("Article, molécule, marque…") },
          leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
          trailingIcon = {
            if (query.isNotEmpty()) {
              IconButton(onClick = { query = "" }) {
                Icon(Icons.Rounded.Clear, contentDescription = "Effacer la recherche")
              }
            }
          },
          shape = RoundedCornerShape(12.dp),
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
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      if (drugs.isEmpty() && protocols.isEmpty()) {
        Column(
          modifier = Modifier.fillMaxSize().padding(32.dp),
          verticalArrangement = Arrangement.Center,
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text(
            text = "Aucun résultat pour « $query »",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "Essayez une DCI (ex. morphine, vancomycine), un nom commercial ou un mot-clé clinique.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      } else {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
          if (drugs.isNotEmpty()) {
            stickyHeader(key = "hdr_drugs") {
              SectionStrip(title = "Médicaments & posologies (${drugs.size})")
            }
            items(drugs, key = { "drug_${it.id}" }) { drug ->
              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .clickable { onOpenDrug(drug.id) }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = Icons.Rounded.Medication,
                  contentDescription = null,
                  tint = CyanAccent,
                  modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = drug.dci,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  val brands = if (drug.brandNames.isNotEmpty()) drug.brandNames.joinToString(", ") else drug.therapeuticClass
                  Text(
                    text = brands,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                if (drug.dialysable != null) {
                  Text(
                    text = if (drug.dialysable) "Dial. +" else "Dial. −",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (drug.dialysable) PositiveTeal else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier =
                      Modifier.background(
                          MaterialTheme.colorScheme.surfaceVariant,
                          RoundedCornerShape(6.dp),
                        )
                        .padding(horizontal = 7.dp, vertical = 3.dp),
                  )
                }
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
          }

          if (protocols.isNotEmpty()) {
            stickyHeader(key = "hdr_protocols") {
              SectionStrip(title = "Protocoles (${protocols.size})")
            }
            items(protocols, key = { "proto_${it.id}" }) { protocol ->
              val spec = specialtyById(protocol.specialtyId)
              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .clickable { onOpenProtocol(protocol.id) }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = Icons.Rounded.Description,
                  contentDescription = null,
                  tint = spec?.let { parseHexColor(it.colorHex) } ?: NavyPrimary,
                  modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = protocol.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = spec?.name ?: protocol.subtitle,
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
              HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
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
    color = MaterialTheme.colorScheme.onSurfaceVariant,
    modifier =
      Modifier.fillMaxWidth()
        .background(MaterialTheme.colorScheme.surfaceVariant)
        .padding(horizontal = 16.dp, vertical = 8.dp),
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DrugDetailScreen(
  drug: DrugMonograph,
  onVisit: () -> Unit,
  onBack: () -> Unit,
  onOpenCrClCalculator: () -> Unit,
) {
  LaunchedEffect(drug.id) { onVisit() }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = drug.dci,
            fontWeight = FontWeight.Bold,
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
            containerColor = NavyPrimary,
            titleContentColor = Color.White,
            navigationIconContentColor = Color.White,
          ),
      )
    }
  ) { innerPadding ->
    LazyColumn(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Surface(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp)),
          color = MaterialTheme.colorScheme.surface,
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
              text = drug.therapeuticClass,
              style = MaterialTheme.typography.titleSmall,
              color = CyanAccent,
              fontWeight = FontWeight.SemiBold,
            )
            if (drug.brandNames.isNotEmpty()) {
              Text(
                text = "Appellations commerciales : ${drug.brandNames.joinToString(", ")}",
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
                  Modifier.background(badgeColor, RoundedCornerShape(6.dp))
                    .padding(horizontal = 9.dp, vertical = 4.dp),
              )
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
      }

      item {
        DrugSectionCard(
          heading = "Posologie adulte (dose maximale / 24 h)",
          rows =
            listOf(
              "Schéma usuel" to drug.adultDose,
              "Plafond / 24 h" to drug.adultMax24h,
            ),
        )
      }

      item {
        DrugSectionCard(
          heading = "Posologie enfant (mg/kg/j)",
          rows = listOf("Pédiatrie" to drug.pediatricDose),
        )
      }

      item {
        DrugSectionCard(
          heading = "Insuffisance rénale",
          rows =
            listOf(
              "Clairance créatinine de 30 à 15 mL/min" to drug.renal30to15,
              "Clairance créatinine < 15 mL/min ou hémodialyse intermittente" to drug.renalUnder15OrHd,
              "Continuous VenoVenous Hemodialysis (CVVHD)" to drug.renalCvvHd,
            ),
        )
      }

      if (drug.legends.isNotBlank()) {
        item {
          DrugSectionCard(
            heading = "Légendes & précautions",
            rows = listOf("Notes" to drug.legends),
          )
        }
      }

      if (drug.sources.isNotEmpty()) {
        item {
          DrugSectionCard(
            heading = "Sources & références",
            rows = listOf("Références" to drug.sources.joinToString("\n• ", prefix = "• ")),
          )
        }
      }

      item {
        Button(
          onClick = onOpenCrClCalculator,
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(10.dp),
        ) {
          Icon(Icons.Rounded.Calculate, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text("Calculer la clairance de la créatinine (Cockcroft-Gault)")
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
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp)),
    color = MaterialTheme.colorScheme.surface,
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Text(
        text = heading,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        modifier =
          Modifier.fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 14.dp, vertical = 10.dp),
      )
      rows.forEachIndexed { idx, (label, value) ->
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp)) {
          if (rows.size > 1) {
            Text(
              text = label,
              style = MaterialTheme.typography.labelMedium,
              color = CyanAccent,
              fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(3.dp))
          }
          Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
        if (idx < rows.lastIndex) {
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
      }
    }
  }
}
