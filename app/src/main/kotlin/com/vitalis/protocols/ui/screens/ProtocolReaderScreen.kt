package com.vitalis.protocols.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TextDecrease
import androidx.compose.material.icons.rounded.TextIncrease
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vitalis.protocols.data.DrugMonograph
import com.vitalis.protocols.data.Protocol
import com.vitalis.protocols.data.ProtocolDiagram
import com.vitalis.protocols.data.Specialty
import com.vitalis.protocols.ui.VitalisViewModel
import com.vitalis.protocols.ui.theme.AlertRedBorderDark
import com.vitalis.protocols.ui.theme.AlertRedBorderLight
import com.vitalis.protocols.ui.theme.AlertRedDark
import com.vitalis.protocols.ui.theme.AlertRedLight
import com.vitalis.protocols.ui.theme.AlertRedTextDark
import com.vitalis.protocols.ui.theme.AlertRedTextLight
import com.vitalis.protocols.ui.theme.HighlightAmberDark
import com.vitalis.protocols.ui.theme.HighlightAmberLight
import com.vitalis.protocols.ui.theme.chapterClinicalAccent
import kotlinx.coroutines.launch

private data class ArticleLoadState(
  val loaded: Boolean,
  val html: String?,
  val diagrams: List<ProtocolDiagram>,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProtocolReaderScreen(
  protocol: Protocol,
  specialty: Specialty?,
  linkedDrugs: List<DrugMonograph>,
  disclaimer: String,
  isBookmarked: Boolean,
  highlightedBlockIds: Set<String>,
  fontScale: Float,
  isDark: Boolean,
  onToggleTheme: () -> Unit,
  onVisit: () -> Unit,
  onBack: () -> Unit,
  onToggleBookmark: () -> Unit,
  onToggleHighlight: (String) -> Unit,
  onClearHighlights: () -> Unit,
  onIncreaseFont: () -> Unit,
  onDecreaseFont: () -> Unit,
  onOpenDrug: (String) -> Unit,
  viewModel: VitalisViewModel? = null,
) {
  LaunchedEffect(protocol.id) { onVisit() }

  val headerColor =
    if (specialty != null) chapterClinicalAccent(specialty.id, specialty.name)
    else MaterialTheme.colorScheme.primary
  val scope = rememberCoroutineScope()
  val articleState by
    produceState(
      initialValue = ArticleLoadState(loaded = protocol.sourceArticleId == null || viewModel == null, html = null, diagrams = protocol.diagrams),
      protocol.id,
      protocol.sourceArticleId,
    ) {
      val sid = protocol.sourceArticleId
      val vm = viewModel
      value =
        if (sid != null && vm != null) {
          val (html, diags) = vm.loadArticleDetails(sid)
          ArticleLoadState(loaded = true, html = html, diagrams = diags.ifEmpty { protocol.diagrams })
        } else {
          ArticleLoadState(loaded = true, html = null, diagrams = protocol.diagrams)
        }
    }
  val articleHtml = articleState.html
  val resolvedDiagrams = articleState.diagrams

  var zoomModal by remember { mutableStateOf<Pair<String, String>?>(null) }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      VitalisMobileTopBar(
        title = protocol.title,
        subtitle = null,
        showBack = true,
        onBack = onBack,
        containerColor = headerColor,
        contentColor = Color.White,
        isDark = isDark,
        onToggleTheme = onToggleTheme,
      )
    },
    bottomBar = {
      Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
      ) {
        Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
          HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline)
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              horizontalArrangement = Arrangement.spacedBy(4.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              IconButton(onClick = onDecreaseFont) {
                Icon(
                  imageVector = Icons.Rounded.TextDecrease,
                  contentDescription = "Réduire le texte (A−)",
                  tint = MaterialTheme.colorScheme.onSurface,
                )
              }
              IconButton(onClick = onIncreaseFont) {
                Icon(
                  imageVector = Icons.Rounded.TextIncrease,
                  contentDescription = "Agrandir le texte (A+)",
                  tint = MaterialTheme.colorScheme.onSurface,
                )
              }
              IconButton(onClick = onToggleBookmark) {
                Icon(
                  imageVector = if (isBookmarked) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                  contentDescription = "Favori",
                  tint = if (isBookmarked) Color(0xFFF59E0B) else MaterialTheme.colorScheme.onSurface,
                )
              }
            }
            if (resolvedDiagrams.isNotEmpty() || linkedDrugs.isNotEmpty()) {
              Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                if (resolvedDiagrams.isNotEmpty()) {
                  val firstDiag = resolvedDiagrams.first()
                  AssistChip(
                    onClick = {
                      scope.launch {
                        val content =
                          viewModel?.loadFigureSvg(firstDiag.title)
                            ?: viewModel?.loadTableHtml(firstDiag.title.removePrefix("Tableau "))
                            ?: """<img src="${firstDiag.asset}" style="max-width:100%">"""
                        zoomModal = firstDiag.title to content
                      }
                    },
                    label = { Text("Schéma") },
                    leadingIcon = {
                      Icon(Icons.Rounded.Fullscreen, contentDescription = null, modifier = Modifier.size(18.dp))
                    },
                  )
                }
                linkedDrugs.take(1).forEach { drug ->
                  AssistChip(
                    onClick = { onOpenDrug(drug.id) },
                    label = { Text(drug.dci, maxLines = 1) },
                  )
                }
              }
            }
          }
        }
      }
    },
  ) { innerPadding ->
    if (!articleState.loaded) {
      Box(
        modifier = Modifier.fillMaxSize().padding(innerPadding),
        contentAlignment = Alignment.Center,
      ) {
        CircularProgressIndicator()
      }
    } else if (!articleHtml.isNullOrBlank()) {
      Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        MaparArticleWebView(
          htmlBody = articleHtml,
          fontScale = fontScale,
          isDark = isDark,
          onFigureClick = { figureKey ->
            scope.launch {
              val svg =
                if (figureKey.startsWith("mapar://inline_svg/")) {
                  val idx = figureKey.removePrefix("mapar://inline_svg/").toIntOrNull() ?: 0
                  val svgs = Regex("""<svg[\s\S]*?</svg>""", RegexOption.IGNORE_CASE).findAll(articleHtml).toList()
                  svgs.getOrNull(idx)?.value
                } else {
                  viewModel?.loadFigureSvg(figureKey)
                    ?: resolvedDiagrams.firstOrNull {
                      it.title.equals(figureKey, ignoreCase = true) ||
                        it.asset.contains(figureKey, ignoreCase = true)
                    }?.asset
                }
              if (!svg.isNullOrBlank()) {
                val body =
                  if (svg.trimStart().startsWith("<svg", ignoreCase = true)) svg
                  else """<img src="$svg">"""
                zoomModal = (figureKey.takeIf { !it.startsWith("mapar://") } ?: protocol.title) to body
              }
            }
          },
          onTableClick = { tableKey ->
            scope.launch {
              val htmlTbl =
                if (tableKey.startsWith("mapar://inline_table/")) {
                  val idx = tableKey.removePrefix("mapar://inline_table/").toIntOrNull() ?: 0
                  val matches =
                    Regex("""<div class="table-responsive"[\s\S]*?</table>\s*</div>""", RegexOption.IGNORE_CASE)
                      .findAll(articleHtml)
                      .toList()
                  matches.getOrNull(idx)?.value
                } else {
                  viewModel?.loadTableHtml(tableKey)
                    ?: """<img src="assets/2022/table/$tableKey.png">"""
                }
              if (!htmlTbl.isNullOrBlank()) {
                zoomModal = "Tableau ${tableKey.takeIf { !it.startsWith("mapar://") } ?: ""}".trim() to htmlTbl
              }
            }
          },
        )
      }
    } else {
      val alertBg = if (isDark) AlertRedDark else AlertRedLight
      val alertBorder = if (isDark) AlertRedBorderDark else AlertRedBorderLight
      val alertText = if (isDark) AlertRedTextDark else AlertRedTextLight
      val highlightBg = if (isDark) HighlightAmberDark else HighlightAmberLight

      LazyColumn(
        modifier = Modifier.fillMaxSize().padding(innerPadding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        if (protocol.alerts.isNotEmpty()) {
          item {
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = alertBg,
              border = BorderStroke(1.dp, alertBorder),
            ) {
              Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = alertText, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(8.dp))
                  Text("Points critiques", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = alertText)
                }
                protocol.alerts.forEach { alert ->
                  Text("• $alert", style = MaterialTheme.typography.bodyMedium, color = alertText)
                }
              }
            }
          }
        }
        items(protocol.sections, key = { it.id }) { section ->
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              if (section.heading.isNotBlank()) {
                Text(
                  text = section.heading,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = headerColor,
                )
              }
              section.blocks.forEach { block ->
                val isHl = highlightedBlockIds.contains(block.id)
                Text(
                  text = block.text,
                  style =
                    MaterialTheme.typography.bodyMedium.copy(
                      fontSize = (14.5f * fontScale).sp,
                      lineHeight = (21f * fontScale).sp,
                    ),
                  color = MaterialTheme.colorScheme.onSurface,
                  modifier =
                    Modifier.fillMaxWidth()
                      .clip(RoundedCornerShape(8.dp))
                      .background(if (isHl) highlightBg else Color.Transparent)
                      .clickable { onToggleHighlight(block.id) }
                      .padding(vertical = 4.dp, horizontal = 6.dp),
                )
              }
            }
          }
        }
        if (linkedDrugs.isNotEmpty()) {
          item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              linkedDrugs.forEach { drug ->
                AssistChip(onClick = { onOpenDrug(drug.id) }, label = { Text(drug.dci) })
              }
            }
          }
        }
        item {
          Text(
            text = disclaimer,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }

  zoomModal?.let { (modalTitle, modalHtml) ->
    MaparZoomableDialog(
      title = modalTitle,
      htmlOrSvgContent = modalHtml,
      isDark = isDark,
      onDismiss = { zoomModal = null },
    )
  }
}
