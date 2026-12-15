package com.vitalis.protocols.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.rounded.BorderColor
import androidx.compose.material.icons.rounded.FormatClear
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TextDecrease
import androidx.compose.material.icons.rounded.TextIncrease
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AssistChip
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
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
import androidx.compose.ui.unit.sp
import com.vitalis.protocols.data.DrugMonograph
import com.vitalis.protocols.data.Protocol
import com.vitalis.protocols.data.Specialty
import com.vitalis.protocols.data.ThemeMode
import com.vitalis.protocols.ui.theme.AlertRedBorderDark
import com.vitalis.protocols.ui.theme.AlertRedBorderLight
import com.vitalis.protocols.ui.theme.AlertRedDark
import com.vitalis.protocols.ui.theme.AlertRedLight
import com.vitalis.protocols.ui.theme.AlertRedTextDark
import com.vitalis.protocols.ui.theme.AlertRedTextLight
import com.vitalis.protocols.ui.theme.HighlightAmberDark
import com.vitalis.protocols.ui.theme.HighlightAmberLight
import com.vitalis.protocols.ui.theme.NavyPrimary
import com.vitalis.protocols.ui.theme.TabularNumberStyle
import com.vitalis.protocols.ui.theme.parseHexColor

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProtocolReaderScreen(
  protocol: Protocol,
  specialty: Specialty?,
  linkedDrugs: List<DrugMonograph>,
  disclaimer: String,
  isBookmarked: Boolean,
  highlightedBlockIds: Set<String>,
  fontScale: Float,
  themeMode: ThemeMode,
  onVisit: () -> Unit,
  onBack: () -> Unit,
  onToggleBookmark: () -> Unit,
  onToggleHighlight: (String) -> Unit,
  onClearHighlights: () -> Unit,
  onIncreaseFont: () -> Unit,
  onDecreaseFont: () -> Unit,
  onOpenDrug: (String) -> Unit,
) {
  LaunchedEffect(protocol.id) { onVisit() }

  var highlightMode by remember { mutableStateOf(false) }
  val isUrgences = protocol.specialtyId == "urgences"
  val urgencesExpanded = remember(protocol.id) { mutableStateMapOf<String, Boolean>() }
  val headerColor = specialty?.let { parseHexColor(it.colorHex) } ?: NavyPrimary
  val isDark =
    when (themeMode) {
      ThemeMode.DARK -> true
      ThemeMode.LIGHT -> false
      ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
  val alertBg = if (isDark) AlertRedDark else AlertRedLight
  val alertBorder = if (isDark) AlertRedBorderDark else AlertRedBorderLight
  val alertText = if (isDark) AlertRedTextDark else AlertRedTextLight
  val highlightBg = if (isDark) HighlightAmberDark else HighlightAmberLight

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = protocol.title,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            val topSubtitle =
              if (isUrgences && protocol.updatedTag.isNotBlank()) protocol.updatedTag
              else specialty?.name
            if (!topSubtitle.isNullOrBlank()) {
              Text(
                text = topSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Retour")
          }
        },
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = headerColor,
            titleContentColor = Color.White,
            navigationIconContentColor = Color.White,
          ),
      )
    },
    bottomBar = {
      Surface(
        tonalElevation = 3.dp,
        shadowElevation = 6.dp,
        color = MaterialTheme.colorScheme.surface,
      ) {
        Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
          HorizontalDivider(color = MaterialTheme.colorScheme.outline)
          if (highlightMode) {
            Text(
              text = "Mode surlignage actif — touchez un paragraphe pour le marquer",
              style = MaterialTheme.typography.labelMedium,
              color = Color(0xFFB45309),
              modifier =
                Modifier.fillMaxWidth()
                  .background(highlightBg)
                  .padding(horizontal = 16.dp, vertical = 6.dp),
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            IconButton(onClick = onToggleBookmark) {
              Icon(
                imageVector = if (isBookmarked) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                contentDescription = "Favori",
                tint = if (isBookmarked) Color(0xFFD97706) else MaterialTheme.colorScheme.onSurface,
              )
            }
            IconButton(onClick = { highlightMode = !highlightMode }) {
              Icon(
                imageVector = Icons.Rounded.BorderColor,
                contentDescription = "Mode surlignage",
                tint = if (highlightMode) Color(0xFFD97706) else MaterialTheme.colorScheme.onSurface,
              )
            }
            IconButton(
              onClick = onClearHighlights,
              enabled = highlightedBlockIds.isNotEmpty(),
            ) {
              Icon(
                imageVector = Icons.Rounded.FormatClear,
                contentDescription = "Effacer les surlignages",
              )
            }
            IconButton(onClick = onDecreaseFont) {
              Icon(
                imageVector = Icons.Rounded.TextDecrease,
                contentDescription = "Réduire la taille du texte",
              )
            }
            IconButton(onClick = onIncreaseFont) {
              Icon(
                imageVector = Icons.Rounded.TextIncrease,
                contentDescription = "Agrandir la taille du texte",
              )
            }
          }
        }
      }
    },
  ) { innerPadding ->
    LazyColumn(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      if (!isUrgences) {
        item {
          Text(
            text = protocol.subtitle,
            style =
              MaterialTheme.typography.bodyLarge.copy(
                fontSize = (15f * fontScale).sp,
                lineHeight = (22f * fontScale).sp,
              ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      if (isUrgences) {
        if (protocol.diagrams.isNotEmpty()) {
          items(protocol.diagrams, key = { "diagram_${it.id}" }) { diagram ->
            NativeAlgorithmView(
              asset = diagram.asset,
              fallbackTitle = diagram.title,
              accentColor = headerColor,
            )
          }
        }

        if (protocol.alerts.isNotEmpty()) {
          item(key = "urg_alerts") {
            val open = urgencesExpanded["alerts"] == true
            UrgencesAccordionCard(
              title = "Points critiques",
              expanded = open,
              onToggle = { urgencesExpanded["alerts"] = !open },
              accentColor = alertText,
              containerColor = alertBg,
              borderColor = alertBorder,
              leadingIcon = Icons.Rounded.WarningAmber,
            ) {
              Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                protocol.alerts.forEach { alert ->
                  Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                      text = "•",
                      style = MaterialTheme.typography.bodyMedium,
                      fontWeight = FontWeight.Bold,
                      color = alertText,
                    )
                    Text(
                      text = alert,
                      style =
                        MaterialTheme.typography.bodyMedium.copy(
                          fontSize = (14f * fontScale).sp,
                          lineHeight = (20f * fontScale).sp,
                        ),
                      color = alertText,
                    )
                  }
                }
              }
            }
          }
        }

        items(protocol.sections, key = { "urg_sec_${it.id}" }) { section ->
          val key = "sec_${section.id}"
          val open = urgencesExpanded[key] == true
          UrgencesAccordionCard(
            title = section.heading,
            expanded = open,
            onToggle = { urgencesExpanded[key] = !open },
            accentColor = headerColor,
            containerColor = MaterialTheme.colorScheme.surface,
            borderColor = MaterialTheme.colorScheme.outline,
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              section.blocks.forEach { block ->
                val isHighlighted = highlightedBlockIds.contains(block.id)
                Row(
                  modifier =
                    Modifier.fillMaxWidth()
                      .clip(RoundedCornerShape(8.dp))
                      .background(if (isHighlighted) highlightBg else Color.Transparent)
                      .clickable {
                        if (highlightMode || isHighlighted) {
                          onToggleHighlight(block.id)
                        }
                      }
                      .padding(horizontal = 6.dp, vertical = 4.dp),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Text(
                    text = "•",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = headerColor,
                  )
                  Text(
                    text = block.text,
                    style =
                      MaterialTheme.typography.bodyMedium.copy(
                        fontSize = (14.5f * fontScale).sp,
                        lineHeight = (21f * fontScale).sp,
                      ),
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
              }
            }
          }
        }

        if (protocol.dosageTable.isNotEmpty()) {
          item(key = "urg_dosage") {
            val open = urgencesExpanded["dosage"] == true
            UrgencesAccordionCard(
              title = "Tableau de posologies",
              expanded = open,
              onToggle = { urgencesExpanded["dosage"] = !open },
              accentColor = headerColor,
              containerColor = MaterialTheme.colorScheme.surface,
              borderColor = MaterialTheme.colorScheme.outline,
            ) {
              Column {
                protocol.dosageTable.forEachIndexed { idx, row ->
                  Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Text(
                        text = row.drug,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                      )
                      Spacer(modifier = Modifier.width(8.dp))
                      Text(
                        text = row.dose,
                        style =
                          TabularNumberStyle.copy(
                            fontSize = (14f * fontScale).sp,
                            color = headerColor,
                          ),
                      )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                      text = "${row.route} · ${row.notes}",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                  if (idx < protocol.dosageTable.lastIndex) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                  }
                }
              }
            }
          }
        }

        if (linkedDrugs.isNotEmpty()) {
          item {
            Column(modifier = Modifier.fillMaxWidth()) {
              Text(
                text = "Fiches médicaments associées",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 6.dp),
              )
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                linkedDrugs.forEach { drug ->
                  AssistChip(
                    onClick = { onOpenDrug(drug.id) },
                    label = { Text(drug.dci) },
                    leadingIcon = {
                      Icon(
                        Icons.Rounded.Medication,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                      )
                    },
                  )
                }
              }
            }
          }
        }

        if (protocol.sources.isNotEmpty()) {
          item(key = "urg_sources") {
            val open = urgencesExpanded["sources"] == true
            val srcTitle =
              if (protocol.updatedTag.isNotBlank()) "Sources (${protocol.updatedTag})" else "Sources"
            UrgencesAccordionCard(
              title = srcTitle,
              expanded = open,
              onToggle = { urgencesExpanded["sources"] = !open },
              accentColor = headerColor,
              containerColor = MaterialTheme.colorScheme.surface,
              borderColor = MaterialTheme.colorScheme.outline,
            ) {
              Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                protocol.sources.forEach { src ->
                  Text(
                    text = "• $src",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }
      } else {
        if (protocol.alerts.isNotEmpty()) {
          item {
            Column(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(12.dp))
                  .background(alertBg)
                  .border(1.dp, alertBorder, RoundedCornerShape(12.dp))
                  .padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Rounded.WarningAmber,
                  contentDescription = null,
                  tint = alertText,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "Points critiques",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = alertText,
                )
              }
              protocol.alerts.forEach { alert ->
                Text(
                  text = alert,
                  style =
                    MaterialTheme.typography.bodyMedium.copy(
                      fontSize = (14f * fontScale).sp,
                      lineHeight = (21f * fontScale).sp,
                    ),
                  color = alertText,
                )
              }
            }
          }
        }

        items(protocol.sections, key = { it.id }) { section ->
          Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = section.heading,
              style =
                MaterialTheme.typography.titleMedium.copy(
                  fontSize = (17f * fontScale).sp,
                  lineHeight = (23f * fontScale).sp,
                ),
              fontWeight = FontWeight.Bold,
              color = headerColor,
              modifier = Modifier.padding(top = 4.dp),
            )
            section.blocks.forEach { block ->
              val isHighlighted = highlightedBlockIds.contains(block.id)
              Surface(
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .border(
                      width = 1.dp,
                      color =
                        if (isHighlighted) Color(0xFFD97706)
                        else MaterialTheme.colorScheme.outlineVariant,
                      shape = RoundedCornerShape(10.dp),
                    )
                    .clickable {
                      if (highlightMode || isHighlighted) {
                        onToggleHighlight(block.id)
                      }
                    },
                color = if (isHighlighted) highlightBg else MaterialTheme.colorScheme.surface,
              ) {
                Text(
                  text = block.text,
                  style =
                    MaterialTheme.typography.bodyLarge.copy(
                      fontSize = (15f * fontScale).sp,
                      lineHeight = (23f * fontScale).sp,
                    ),
                  color = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                )
              }
            }
          }
        }

        if (protocol.diagrams.isNotEmpty()) {
          items(protocol.diagrams, key = { "diagram_${it.id}" }) { diagram ->
            NativeAlgorithmView(
              asset = diagram.asset,
              fallbackTitle = diagram.title,
              accentColor = headerColor,
            )
          }
        }

        if (protocol.dosageTable.isNotEmpty()) {
          item {
            Column(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(12.dp))
                  .background(MaterialTheme.colorScheme.surface)
                  .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp)),
            ) {
              Text(
                text = "Repères posologiques",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier =
                  Modifier.fillMaxWidth()
                    .background(headerColor)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
              )
              protocol.dosageTable.forEachIndexed { idx, row ->
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = row.drug,
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.SemiBold,
                      color = MaterialTheme.colorScheme.onSurface,
                      modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                      text = row.dose,
                      style =
                        TabularNumberStyle.copy(
                          fontSize = (14f * fontScale).sp,
                          color = headerColor,
                        ),
                    )
                  }
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(
                    text = "${row.route} · ${row.notes}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                if (idx < protocol.dosageTable.lastIndex) {
                  HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
              }
            }
          }
        }

        if (linkedDrugs.isNotEmpty()) {
          item {
            Column(modifier = Modifier.fillMaxWidth()) {
              Text(
                text = "Fiches médicaments associées",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 6.dp),
              )
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                linkedDrugs.forEach { drug ->
                  AssistChip(
                    onClick = { onOpenDrug(drug.id) },
                    label = { Text(drug.dci) },
                    leadingIcon = {
                      Icon(
                        Icons.Rounded.Medication,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                      )
                    },
                  )
                }
              }
            }
          }
        }

        if (protocol.sources.isNotEmpty()) {
          item {
            Surface(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(12.dp))
                  .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp)),
              color = MaterialTheme.colorScheme.surface,
            ) {
              Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                  text = "Références & recommandations (${protocol.updatedTag})",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                protocol.sources.forEach { src ->
                  Text(
                    text = "• $src",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }
      }

      item {
        Text(
          text = disclaimer,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(top = 6.dp, bottom = 12.dp),
        )
      }
    }
  }
}

@Composable
private fun UrgencesAccordionCard(
  title: String,
  expanded: Boolean,
  onToggle: () -> Unit,
  accentColor: Color,
  containerColor: Color,
  borderColor: Color,
  leadingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null,
  content: @Composable () -> Unit,
) {
  Surface(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .border(1.dp, borderColor, RoundedCornerShape(12.dp)),
    color = containerColor,
    shape = RoundedCornerShape(12.dp),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (leadingIcon != null) {
          Icon(
            imageVector = leadingIcon,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = accentColor,
          modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
          imageVector =
            if (expanded) Icons.Rounded.KeyboardArrowDown
            else Icons.AutoMirrored.Rounded.KeyboardArrowRight,
          contentDescription = null,
          tint = accentColor.copy(alpha = 0.8f),
          modifier = Modifier.size(20.dp),
        )
      }
      if (expanded) {
        HorizontalDivider(color = borderColor.copy(alpha = 0.55f))
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
          content()
        }
      }
    }
  }
}
