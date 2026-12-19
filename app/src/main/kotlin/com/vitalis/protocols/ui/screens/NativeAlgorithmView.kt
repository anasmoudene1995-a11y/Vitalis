package com.vitalis.protocols.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.ImageLoader
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import coil.decode.SvgDecoder
import coil.request.ImageRequest
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

@Serializable
data class AlgoDocument(
  val schemaVersion: Int = 1,
  val protocolId: String = "",
  val title: String = "",
  val subtitle: String = "",
  val updatedTag: String = "",
  val branches: List<AlgoBranch> = emptyList(),
  val branchRules: Map<String, Map<String, String>> = emptyMap(),
  val layout: List<JsonObject> = emptyList(),
  val nodes: Map<String, AlgoNodeDetail> = emptyMap(),
  val footer: JsonElement? = null,
)

@Serializable
data class AlgoBranch(
  val key: String,
  val label: String,
  val tone: String = "slate",
)

@Serializable
data class AlgoNodeDetail(
  val title: String = "",
  val theme: String = "blue",
  val badge: String = "",
  val branch: String? = null,
  val points: List<String> = emptyList(),
  val warn: String? = null,
  val danger: String? = null,
  val callout: AlgoCallout? = null,
  val tables: List<AlgoTable> = emptyList(),
  val accordions: List<AlgoAccordion> = emptyList(),
)

@Serializable
data class AlgoCallout(
  val tone: String = "warn",
  val label: String = "",
  val text: String = "",
)

@Serializable
data class AlgoTable(
  val title: String = "",
  val headers: List<String> = emptyList(),
  val rows: List<List<String>> = emptyList(),
)

@Serializable
data class AlgoAccordion(
  val group: String = "",
  val title: String = "",
  val points: List<String> = emptyList(),
)

private data class AlgoThemeColors(
  val bg: Color,
  val border: Color,
  val badgeBg: Color,
  val badgeFg: Color,
  val titleFg: Color,
)

private val algoJson = Json {
  ignoreUnknownKeys = true
  isLenient = true
}

private fun sanitizeAlgoAsset(asset: String): String =
  asset.substringAfterLast('/').substringAfterLast('\\').trim()

private fun algoThemeColors(theme: String?): AlgoThemeColors =
  when (theme?.lowercase()) {
    "green" ->
      AlgoThemeColors(
        bg = Color(0xFFECFDF5),
        border = Color(0xFF34D399),
        badgeBg = Color(0xFF047857),
        badgeFg = Color.White,
        titleFg = Color(0xFF064E3B),
      )
    "blush" ->
      AlgoThemeColors(
        bg = Color(0xFFFFF7F7),
        border = Color(0xFFFCA5A5),
        badgeBg = Color(0xFFBE123C),
        badgeFg = Color.White,
        titleFg = Color(0xFF881337),
      )
    "red" ->
      AlgoThemeColors(
        bg = Color(0xFFFEF2F2),
        border = Color(0xFFF87171),
        badgeBg = Color(0xFFB91C1C),
        badgeFg = Color.White,
        titleFg = Color(0xFF7F1D1D),
      )
    "amber" ->
      AlgoThemeColors(
        bg = Color(0xFFFFFBEB),
        border = Color(0xFFFBBF24),
        badgeBg = Color(0xFFB45309),
        badgeFg = Color.White,
        titleFg = Color(0xFF78350F),
      )
    "teal" ->
      AlgoThemeColors(
        bg = Color(0xFFF0FDFA),
        border = Color(0xFF2DD4BF),
        badgeBg = Color(0xFF0F766E),
        badgeFg = Color.White,
        titleFg = Color(0xFF134E4A),
      )
    "violet" ->
      AlgoThemeColors(
        bg = Color(0xFFF5F3FF),
        border = Color(0xFFA78BFA),
        badgeBg = Color(0xFF6D28D9),
        badgeFg = Color.White,
        titleFg = Color(0xFF4C1D95),
      )
    else ->
      AlgoThemeColors(
        bg = Color(0xFFEFF6FF),
        border = Color(0xFF60A5FA),
        badgeBg = Color(0xFF1D4ED8),
        badgeFg = Color.White,
        titleFg = Color(0xFF1E3A8A),
      )
  }

private fun branchToneColor(tone: String?): Color =
  when (tone?.lowercase()) {
    "red" -> Color(0xFFDC2626)
    "blue" -> Color(0xFF2563EB)
    "green" -> Color(0xFF16A34A)
    "teal" -> Color(0xFF0D9488)
    "amber" -> Color(0xFFD97706)
    "violet" -> Color(0xFF7C3AED)
    "dark" -> Color(0xFF1E293B)
    else -> Color(0xFF475569)
  }

private fun algoIcon(name: String?): ImageVector? =
  when (name?.lowercase()) {
    "phone" -> Icons.Rounded.Phone
    "clock" -> Icons.Rounded.Schedule
    "lungs" -> Icons.Rounded.Air
    "bolt" -> Icons.Rounded.Bolt
    "heart" -> Icons.Rounded.Favorite
    "alert" -> Icons.Rounded.WarningAmber
    "child" -> Icons.Rounded.ChildCare
    else -> null
  }

private fun compactAlgoSurfaceText(raw: String): String {
  var text =
    raw
      .replace("Succinylcholine", "Suxaméthonium")
      .replace("succinylcholine", "suxaméthonium")
      .replace(Regex("""Bolus\s+(?:d['’])?adrénaline"""), "Adrénaline")
      .replace(Regex("""bolus\s+(?:d['’])?adrénaline"""), "adrénaline")
      .replace(Regex("""[Vv]oie veineuse périphérique"""), "VVP")

  val verboseKeywords =
    Regex(
      """délai|quadriceps|deltoïde|prudence|aspiration|chirurgie|relâcher|surpression|si brady|\bSFAR\b|\bAHA\b|\bESAIC\b|\bPOQI\b|\bERC\b|compresse""",
      RegexOption.IGNORE_CASE,
    )
  val maxClauseRegex = Regex("""\bmax\b[^,;]*""", RegexOption.IGNORE_CASE)
  val parenRegex = Regex("""\*?\(([^)]+)\)\*?""")

  text =
    parenRegex.replace(text) { match ->
      val full = match.value
      val inner = match.groupValues[1]
      val plain = inner.replace("**", "").replace("*", "").trim()
      val isItalic = full.startsWith("*") && full.endsWith("*")
      if (Regex("""\bmax\b""", RegexOption.IGNORE_CASE).containsMatchIn(plain) && plain.length > 22) {
        val cap = maxClauseRegex.find(inner)?.value?.trim()?.trimEnd('*', ' ') ?: return@replace ""
        val cleanCap = if (cap.count { it == '*' } % 2 != 0) cap.replace("**", "") else cap
        if (isItalic) "*($cleanCap)*" else "($cleanCap)"
      } else if (plain.length > 22 || verboseKeywords.containsMatchIn(plain)) {
        ""
      } else {
        full
      }
    }

  return text
    .replace(Regex("""[ \t]{2,}"""), " ")
    .replace(Regex("""\s+([.,;:])"""), "$1")
    .trim()
}

private fun parseAlgoInlineMarkdown(text: String): AnnotatedString = buildAnnotatedString {
  var i = 0
  while (i < text.length) {
    if (i + 1 < text.length && text[i] == '*' && text[i + 1] == '*') {
      val end = text.indexOf("**", i + 2)
      if (end != -1) {
        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
          append(text.substring(i + 2, end))
        }
        i = end + 2
        continue
      }
    }
    if (text[i] == '*') {
      val end = text.indexOf('*', i + 1)
      if (end != -1) {
        withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
          append(text.substring(i + 1, end))
        }
        i = end + 1
        continue
      }
    }
    append(text[i])
    i++
  }
}

private fun JsonObject.str(key: String): String? =
  (this[key] as? JsonPrimitive)?.contentOrNull

private fun JsonObject.bool(key: String): Boolean =
  (this[key] as? JsonPrimitive)?.booleanOrNull ?: false

private fun JsonObject.strList(key: String): List<String> =
  (this[key] as? JsonArray)?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }.orEmpty()

private fun JsonObject.objList(key: String): List<JsonObject> =
  (this[key] as? JsonArray)?.mapNotNull { it as? JsonObject }.orEmpty()

private fun JsonObject.parseInlineTable(key: String): AlgoTable? {
  val obj = this[key] as? JsonObject ?: return null
  val title = obj.str("title").orEmpty()
  val headers = obj.strList("headers")
  val rows =
    (obj["rows"] as? JsonArray)?.map { rowEl ->
      rowEl.jsonArray.map { cell -> (cell as? JsonPrimitive)?.contentOrNull.orEmpty() }
    }.orEmpty()
  return AlgoTable(title = title, headers = headers, rows = rows)
}

private const val SVG_MIN_SCALE = 0.6f
private const val SVG_MAX_SCALE = 8f

/**
 * Carte pour un diagramme SVG stocké dans assets/diagrams/.
 * Le decoding est assuré par Coil + AndroidSVG ; le zoom/pan est géré
 * directement par Compose (pincez pour zoomer, glissez pour déplacer,
 * double-tap ou bouton centre pour réinitialiser).
 */
@Composable
private fun SvgAlgorithmCard(
  asset: String,
  fallbackTitle: String,
  accentColor: Color,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val imageLoader =
    remember {
      ImageLoader.Builder(context)
        .components { add(SvgDecoder.Factory()) }
        .build()
    }
  val painter =
    rememberAsyncImagePainter(
      model =
        ImageRequest.Builder(context)
          .data("file:///android_asset/diagrams/$asset")
          .build(),
      imageLoader = imageLoader,
    )
  val painterState = painter.state
  var scale by remember(asset) { mutableStateOf(1f) }
  var offset by remember(asset) { mutableStateOf(Offset.Zero) }

  Surface(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp)),
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(12.dp),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = fallbackTitle,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = accentColor,
          modifier = Modifier.weight(1f),
        )
        IconButton(onClick = { scale = (scale / 1.3f).coerceIn(SVG_MIN_SCALE, SVG_MAX_SCALE) }) {
          Text(text = "−", style = MaterialTheme.typography.titleLarge)
        }
        IconButton(onClick = { scale = (scale * 1.3f).coerceIn(SVG_MIN_SCALE, SVG_MAX_SCALE) }) {
          Text(text = "+", style = MaterialTheme.typography.titleLarge)
        }
        IconButton(
          onClick = {
            scale = 1f
            offset = Offset.Zero
          }
        ) {
          Text(text = "⟲", style = MaterialTheme.typography.titleMedium)
        }
      }

      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .heightIn(min = 220.dp, max = 460.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
            .pointerInput(asset) {
              detectTransformGestures { _, pan, zoom, _ ->
                val previous = scale
                val next = (previous * zoom).coerceIn(SVG_MIN_SCALE, SVG_MAX_SCALE)
                val ratio = next / previous
                scale = next
                offset = (offset + pan) * ratio
              }
            }
            .pointerInput(asset) {
              detectTapGestures(
                onDoubleTap = {
                  scale = 1f
                  offset = Offset.Zero
                }
              )
            },
      ) {
        Image(
          painter = painter,
          contentDescription = fallbackTitle,
          contentScale = ContentScale.Fit,
          modifier =
            Modifier
              .fillMaxSize()
              .graphicsLayer {
                scaleX = scale
                scaleY = scale
                translationX = offset.x
                translationY = offset.y
              },
        )
        if (painterState is AsyncImagePainter.State.Error) {
          Text(
            text = "Diagramme introuvable ($asset)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.Center).padding(16.dp),
          )
        }
      }

      Text(
        text = "Pincez pour zoomer · glissez pour déplacer",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 6.dp),
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NativeAlgorithmView(
  asset: String,
  fallbackTitle: String,
  accentColor: Color,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val safeAsset = remember(asset) { sanitizeAlgoAsset(asset) }

  if (safeAsset.endsWith(".svg", ignoreCase = true)) {
    SvgAlgorithmCard(
      asset = safeAsset,
      fallbackTitle = fallbackTitle,
      accentColor = accentColor,
      modifier = modifier,
    )
    return
  }

  val algoDoc =
    remember(safeAsset) {
      runCatching {
          val raw = context.assets.open("diagrams/$safeAsset").bufferedReader().use { it.readText() }
          algoJson.decodeFromString<AlgoDocument>(raw)
        }
        .getOrNull()
    }

  var selectedNodeId by remember(safeAsset) { mutableStateOf<String?>(null) }

  Surface(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp)),
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(12.dp),
  ) {
    if (algoDoc == null) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = fallbackTitle,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = accentColor,
        )
        Text(
          text = "Algorithme introuvable ($safeAsset)",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      return@Surface
    }

    val ruleMap = remember { emptyMap<String, String>() }

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
      val isCompact = maxWidth < 480.dp
      Column(
        modifier = Modifier.fillMaxWidth().padding(if (isCompact) 7.dp else 12.dp),
        verticalArrangement = Arrangement.spacedBy(if (isCompact) 6.dp else 8.dp),
      ) {
        algoDoc.layout.forEach { element ->
          RenderAlgoElement(
            element = element,
            doc = algoDoc,
            activeBranch = "all",
            ruleMap = ruleMap,
            accentColor = accentColor,
            isCompact = isCompact,
            onSelectBranch = {},
            onOpenNode = { nodeId ->
              if (algoDoc.nodes.containsKey(nodeId)) {
                selectedNodeId = nodeId
              }
            },
          )
        }

        AlgoFooterBlock(footer = algoDoc.footer)
      }
    }
  }

  selectedNodeId?.let { nodeId ->
    val detail = algoDoc?.nodes?.get(nodeId)
    if (detail != null) {
      val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
      ModalBottomSheet(
        onDismissRequest = { selectedNodeId = null },
        sheetState = sheetState,
      ) {
        AlgoNodeDetailSheet(
          detail = detail,
          onClose = { selectedNodeId = null },
        )
      }
    }
  }
}

@Composable
private fun RenderAlgoElement(
  element: JsonObject,
  doc: AlgoDocument,
  activeBranch: String,
  ruleMap: Map<String, String>,
  accentColor: Color,
  isCompact: Boolean,
  onSelectBranch: (String) -> Unit,
  onOpenNode: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  when (element.str("type")) {
    "group" -> {
      val key = element.str("key").orEmpty()
      val rule = ruleMap[key] ?: "normal"
      val alpha =
        when (rule) {
          "dim" -> 0.28f
          "soft" -> 0.72f
          else -> 1f
        }
      val hlColor =
        when {
          rule.startsWith("hl-") -> branchToneColor(rule.removePrefix("hl-"))
          else -> null
        }
      val groupMod =
        modifier
          .fillMaxWidth()
          .alpha(alpha)
          .let { m ->
            if (hlColor != null) {
              m.clip(RoundedCornerShape(12.dp))
                .border(2.dp, hlColor, RoundedCornerShape(12.dp))
                .background(hlColor.copy(alpha = 0.05f))
                .padding(if (isCompact) 6.dp else 8.dp)
            } else {
              m
            }
          }
      Column(modifier = groupMod, verticalArrangement = Arrangement.spacedBy(5.dp)) {
        element.objList("children").forEach { child ->
          RenderAlgoElement(
            element = child,
            doc = doc,
            activeBranch = activeBranch,
            ruleMap = ruleMap,
            accentColor = accentColor,
            isCompact = isCompact,
            onSelectBranch = onSelectBranch,
            onOpenNode = onOpenNode,
          )
        }
      }
    }

    "box" -> {
      val nodeId = element.str("node")
      val hasDetail = nodeId != null && doc.nodes.containsKey(nodeId)
      val colors = algoThemeColors(element.str("theme"))
      val compact = element.bool("compact")
      val small = element.bool("small")
      val hPad = if (isCompact) 8.dp else 11.dp
      val vPad = if (isCompact) 6.dp else if (compact) 8.dp else 10.dp
      val bodySize = if (isCompact || small) 11.5.sp else 12.sp
      val bodyLine = if (isCompact || small) 14.sp else 15.sp
      val titleSize = if (isCompact) 12.sp else 13.sp
      Surface(
        modifier =
          modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .border(1.2.dp, colors.border, RoundedCornerShape(10.dp))
            .let { m -> if (hasDetail) m.clickable { onOpenNode(nodeId!!) } else m },
        color = colors.bg,
        shape = RoundedCornerShape(10.dp),
      ) {
        Column(
          modifier = Modifier.padding(horizontal = hPad, vertical = vPad),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          val step = element.str("step")
          val tag = element.str("tag")
          if (!step.isNullOrBlank() || !tag.isNullOrBlank() || hasDetail) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                if (!step.isNullOrBlank()) {
                  Text(
                    text = step,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.badgeFg,
                    modifier =
                      Modifier.background(colors.badgeBg, RoundedCornerShape(5.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                  )
                }
                if (!tag.isNullOrBlank()) {
                  Text(
                    text = tag,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.titleFg,
                    modifier =
                      Modifier.background(colors.border.copy(alpha = 0.25f), RoundedCornerShape(5.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                  )
                }
              }
              if (hasDetail) {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                  contentDescription = "Détails",
                  tint = colors.badgeBg,
                  modifier = Modifier.size(16.dp),
                )
              }
            }
          }

          val title = element.str("title")
          val iconVec = algoIcon(element.str("icon"))
          if (!title.isNullOrBlank()) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              if (iconVec != null) {
                Icon(
                  imageVector = iconVec,
                  contentDescription = null,
                  tint = colors.badgeBg,
                  modifier = Modifier.size(if (isCompact || small) 15.dp else 18.dp),
                )
              }
              Text(
                text = parseAlgoInlineMarkdown(compactAlgoSurfaceText(title)),
                fontSize = titleSize,
                lineHeight = 14.5.sp,
                fontWeight = FontWeight.Bold,
                color = colors.titleFg,
              )
            }
          }

          element.str("sub")?.takeIf { it.isNotBlank() }?.let { sub ->
            val cleanSub = compactAlgoSurfaceText(sub)
            if (cleanSub.isNotBlank()) {
              Text(
                text = parseAlgoInlineMarkdown(cleanSub),
                fontSize = bodySize,
                lineHeight = bodyLine,
                color = colors.titleFg.copy(alpha = 0.88f),
              )
            }
          }

          element.objList("iconLines").forEach { line ->
            val lineIcon = algoIcon(line.str("icon"))
            val bold = line.bool("bold")
            val text = compactAlgoSurfaceText(line.str("text").orEmpty())
            if (text.isNotBlank()) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                if (lineIcon != null) {
                  Icon(
                    imageVector = lineIcon,
                    contentDescription = null,
                    tint = colors.badgeBg,
                    modifier = Modifier.size(14.dp),
                  )
                }
                Text(
                  text = parseAlgoInlineMarkdown(text),
                  fontSize = bodySize,
                  lineHeight = bodyLine,
                  fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
                  color = colors.titleFg,
                )
              }
            }
          }

          val bullets = element.strList("bullets").map(::compactAlgoSurfaceText).filter { it.isNotBlank() }
          if (bullets.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
              bullets.forEach { bullet ->
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                  Text(text = "•", fontSize = bodySize, lineHeight = bodyLine, fontWeight = FontWeight.Bold, color = colors.badgeBg)
                  Text(
                    text = parseAlgoInlineMarkdown(bullet),
                    fontSize = bodySize,
                    lineHeight = bodyLine,
                    color = colors.titleFg,
                  )
                }
              }
            }
          }

          element.str("note")?.takeIf { it.isNotBlank() }?.let { note ->
            val cleanNote = compactAlgoSurfaceText(note)
            if (cleanNote.isNotBlank()) {
              Text(
                text = parseAlgoInlineMarkdown(cleanNote),
                fontSize = 11.sp,
                lineHeight = 13.5.sp,
                color = colors.titleFg.copy(alpha = 0.85f),
              )
            }
          }

          element.parseInlineTable("miniTable")?.let { mini ->
            AlgoTableCard(table = mini, headerColor = colors.badgeBg)
          }

          element.str("illustration")?.takeIf { it.isNotBlank() }?.let { ill ->
            NativeIllustration(assetPath = ill)
          }
        }
      }
    }

    "split" -> {
      val nodeId = element.str("node")
      val hasDetail = nodeId != null && doc.nodes.containsKey(nodeId)
      val colors = algoThemeColors(element.str("theme"))
      val iconVec = algoIcon(element.str("icon"))
      Surface(
        modifier =
          modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .border(
              width = 1.dp,
              color = colors.border,
              shape = RoundedCornerShape(10.dp),
            )
            .clickable(enabled = hasDetail) {
              if (hasDetail) onOpenNode(nodeId!!)
            },
        color = colors.badgeBg,
        shape = RoundedCornerShape(10.dp),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = if (isCompact) 10.dp else 12.dp, vertical = if (isCompact) 7.dp else 9.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          if (iconVec != null) {
            Icon(imageVector = iconVec, contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
          }
          Column(modifier = Modifier.weight(1f)) {
            element.str("title")?.let { t ->
              Text(
                text = parseAlgoInlineMarkdown(compactAlgoSurfaceText(t)),
                fontSize = if (isCompact) 12.sp else 13.sp,
                lineHeight = 14.5.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
              )
            }
            element.str("sub")?.takeIf { it.isNotBlank() }?.let { s ->
              val cleanSub = compactAlgoSurfaceText(s)
              if (cleanSub.isNotBlank()) {
                Text(
                  text = parseAlgoInlineMarkdown(cleanSub),
                  fontSize = 11.sp,
                  lineHeight = 13.sp,
                  color = Color.White.copy(alpha = 0.9f),
                )
              }
            }
          }
          if (hasDetail) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
              contentDescription = "Détails",
              tint = Color.White,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }
    }

    "arrow" -> {
      val sm = element.bool("sm")
      Box(
        modifier = modifier.fillMaxWidth().height(if (sm) 14.dp else 18.dp),
        contentAlignment = Alignment.Center,
      ) {
        Canvas(modifier = Modifier.width(16.dp).fillMaxHeight()) {
          val cx = size.width / 2f
          drawLine(
            color = Color(0xFF94A3B8),
            start = Offset(cx, 0f),
            end = Offset(cx, size.height - 4f),
            strokeWidth = 3f,
          )
          val head = Path().apply {
            moveTo(cx - 6f, size.height - 8f)
            lineTo(cx, size.height - 1f)
            lineTo(cx + 6f, size.height - 8f)
          }
          drawPath(head, color = Color(0xFF64748B), style = Stroke(width = 3f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
      }
    }

    "fork" -> {
      if (isCompact) {
        Box(
          modifier = modifier.fillMaxWidth().height(16.dp),
          contentAlignment = Alignment.Center,
        ) {
          Canvas(modifier = Modifier.width(16.dp).fillMaxHeight()) {
            val cx = size.width / 2f
            drawLine(Color(0xFF94A3B8), Offset(cx, 0f), Offset(cx, size.height - 4f), strokeWidth = 3f)
            val head = Path().apply {
              moveTo(cx - 6f, size.height - 8f)
              lineTo(cx, size.height - 1f)
              lineTo(cx + 6f, size.height - 8f)
            }
            drawPath(head, color = Color(0xFF64748B), style = Stroke(width = 3f, cap = StrokeCap.Round, join = StrokeJoin.Round))
          }
        }
      } else {
        val ways = (element["ways"] as? JsonPrimitive)?.intOrNull ?: 2
        Box(modifier = modifier.fillMaxWidth().height(20.dp)) {
          Canvas(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
            val midX = size.width / 2f
            val midY = size.height / 2f
            val lineColor = Color(0xFF94A3B8)
            drawLine(lineColor, Offset(midX, 0f), Offset(midX, midY), strokeWidth = 3f)
            val xs =
              if (ways <= 2) listOf(size.width * 0.25f, size.width * 0.75f)
              else List(ways) { i -> size.width * ((i + 0.5f) / ways.toFloat()) }
            drawLine(lineColor, Offset(xs.first(), midY), Offset(xs.last(), midY), strokeWidth = 3f)
            xs.forEach { x ->
              drawLine(lineColor, Offset(x, midY), Offset(x, size.height), strokeWidth = 3f)
            }
          }
        }
      }
    }

    "cols" -> {
      val columnsArray = element["columns"] as? JsonArray ?: JsonArray(emptyList())
      val columns = columnsArray.map { col -> col.jsonArray.mapNotNull { it as? JsonObject } }
      if (isCompact) {
        Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          columns.forEachIndexed { colIdx, colItems ->
            if (colIdx > 0) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant)
                Text(
                  text = "OU",
                  fontSize = 10.sp,
                  fontWeight = FontWeight.ExtraBold,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier =
                    Modifier.clip(RoundedCornerShape(999.dp))
                      .background(MaterialTheme.colorScheme.surfaceVariant)
                      .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(999.dp))
                      .padding(horizontal = 9.dp, vertical = 2.dp),
                )
                HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant)
              }
            }
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
              colItems.forEach { itemObj ->
                RenderAlgoElement(
                  element = itemObj,
                  doc = doc,
                  activeBranch = activeBranch,
                  ruleMap = ruleMap,
                  accentColor = accentColor,
                  isCompact = true,
                  onSelectBranch = onSelectBranch,
                  onOpenNode = onOpenNode,
                )
              }
            }
          }
        }
      } else {
        val chunks = if (columns.size <= 3) listOf(columns) else columns.chunked(2)
        Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          chunks.forEach { rowCols ->
            Row(
              modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              rowCols.forEach { colItems ->
                Column(
                  modifier = Modifier.weight(1f),
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  colItems.forEach { itemObj ->
                    RenderAlgoElement(
                      element = itemObj,
                      doc = doc,
                      activeBranch = activeBranch,
                      ruleMap = ruleMap,
                      accentColor = accentColor,
                      isCompact = false,
                      onSelectBranch = onSelectBranch,
                      onOpenNode = onOpenNode,
                    )
                  }
                }
              }
              if (rowCols.size == 1 && columns.size > 1) {
                Spacer(modifier = Modifier.weight(1f))
              }
            }
          }
        }
      }
    }

    "side_pair" -> {
      val leftEl = element["leftEl"] as? JsonObject
      val rightEl = element["rightEl"] as? JsonObject
      if (!isCompact) {
        Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          if (leftEl != null) {
            Box(modifier = Modifier.weight(1.3f)) {
              RenderAlgoElement(leftEl, doc, activeBranch, ruleMap, accentColor, false, onSelectBranch, onOpenNode)
            }
          }
          if (rightEl != null) {
            Box(modifier = Modifier.weight(1f)) {
              RenderAlgoElement(rightEl, doc, activeBranch, ruleMap, accentColor, false, onSelectBranch, onOpenNode)
            }
          }
        }
      } else {
        Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          if (leftEl != null) {
            RenderAlgoElement(leftEl, doc, activeBranch, ruleMap, accentColor, true, onSelectBranch, onOpenNode)
          }
          if (rightEl != null) {
            RenderAlgoElement(rightEl, doc, activeBranch, ruleMap, accentColor, true, onSelectBranch, onOpenNode)
          }
        }
      }
    }

    "divider" -> {
      val text = element.str("text").orEmpty()
      Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outline)
        if (text.isNotBlank()) {
          Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
          HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outline)
        }
      }
    }

    "gap" -> Spacer(modifier = modifier.height(6.dp))

    "poster_table" -> {
      element.parseInlineTable("table")?.let { table ->
        val title = element.str("title").orEmpty()
        AlgoTableCard(table = table.copy(title = title.ifBlank { table.title }), headerColor = accentColor)
      }
    }
  }
}

@Composable
private fun AlgoTableCard(
  table: AlgoTable,
  headerColor: Color,
) {
  val scroll = rememberScrollState()
  Column(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(8.dp))
        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
        .background(MaterialTheme.colorScheme.surface),
  ) {
    if (table.title.isNotBlank()) {
      Text(
        text = table.title,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = Color.White,
        modifier = Modifier.fillMaxWidth().background(headerColor).padding(horizontal = 10.dp, vertical = 6.dp),
      )
    }
    Column(modifier = Modifier.horizontalScroll(scroll)) {
      if (table.headers.isNotEmpty()) {
        Row(modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant)) {
          table.headers.forEach { header ->
            Text(
              text = parseAlgoInlineMarkdown(header),
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.width(110.dp).padding(horizontal = 8.dp, vertical = 6.dp),
            )
          }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      }
      table.rows.forEachIndexed { idx, row ->
        Row {
          row.forEach { cell ->
            Text(
              text = parseAlgoInlineMarkdown(cell),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.width(110.dp).padding(horizontal = 8.dp, vertical = 6.dp),
            )
          }
        }
        if (idx < table.rows.lastIndex) {
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
      }
    }
  }
}

@Composable
private fun AlgoFooterBlock(footer: JsonElement?) {
  val lines =
    when (footer) {
      is JsonPrimitive -> listOfNotNull(footer.contentOrNull)
      is JsonArray -> footer.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }
      else -> emptyList()
    }
  if (lines.isNotEmpty()) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .padding(top = 6.dp)
          .clip(RoundedCornerShape(8.dp))
          .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
          .padding(10.dp),
      verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      lines.forEach { line ->
        Text(
          text = parseAlgoInlineMarkdown(line),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun AlgoNodeDetailSheet(
  detail: AlgoNodeDetail,
  onClose: () -> Unit,
) {
  val colors = algoThemeColors(detail.theme)
  val expandedAcc = remember(detail.title) { mutableStateMapOf<Int, Boolean>() }

  Column(
    modifier =
      Modifier.fillMaxWidth()
        .navigationBarsPadding()
        .verticalScroll(rememberScrollState()),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().background(colors.badgeBg).padding(horizontal = 16.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        if (detail.badge.isNotBlank()) {
          Text(
            text = detail.badge,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = Color.White.copy(alpha = 0.85f),
          )
        }
        Text(
          text = detail.title,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = Color.White,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
      IconButton(onClick = onClose) {
        Icon(Icons.Rounded.Close, contentDescription = "Fermer", tint = Color.White)
      }
    }

    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      detail.danger?.takeIf { it.isNotBlank() }?.let { danger ->
        AlgoBannerBox(label = "ALERTE CRITIQUE", text = danger, isDanger = true)
      }
      detail.warn?.takeIf { it.isNotBlank() }?.let { warn ->
        AlgoBannerBox(label = "ATTENTION", text = warn, isDanger = false)
      }
      detail.callout?.let { callout ->
        AlgoBannerBox(
          label = callout.label.ifBlank { if (callout.tone == "danger") "ALERTE" else "REPÈRE" },
          text = callout.text,
          isDanger = callout.tone == "danger",
        )
      }

      if (detail.points.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          detail.points.forEach { pt ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Text("•", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = colors.badgeBg)
              Text(
                text = parseAlgoInlineMarkdown(pt),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }

      detail.tables.forEach { table ->
        AlgoTableCard(table = table, headerColor = colors.badgeBg)
      }

      if (detail.accordions.isNotEmpty()) {
        detail.accordions.forEachIndexed { idx, acc ->
          val open = expandedAcc[idx] == true
          Surface(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(10.dp)),
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(10.dp),
          ) {
            Column(modifier = Modifier.fillMaxWidth()) {
              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .clickable { expandedAcc[idx] = !open }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                if (acc.group.isNotBlank()) {
                  Text(
                    text = acc.group,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.badgeFg,
                    modifier =
                      Modifier.background(colors.badgeBg, RoundedCornerShape(5.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                  )
                }
                Text(
                  text = acc.title,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.SemiBold,
                  color = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.weight(1f),
                )
                Icon(
                  imageVector = if (open) Icons.Rounded.KeyboardArrowDown else Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                  contentDescription = null,
                  tint = colors.badgeBg,
                )
              }
              if (open && acc.points.isNotEmpty()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  acc.points.forEach { pt ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                      Text("•", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = colors.badgeBg)
                      Text(
                        text = parseAlgoInlineMarkdown(pt),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }
      Spacer(modifier = Modifier.height(12.dp))
    }
  }
}

@Composable
private fun AlgoBannerBox(label: String, text: String, isDanger: Boolean) {
  val bg = if (isDanger) Color(0xFFFEF2F2) else Color(0xFFFFFBEB)
  val border = if (isDanger) Color(0xFFFCA5A5) else Color(0xFFFCD34D)
  val fg = if (isDanger) Color(0xFF991B1B) else Color(0xFF92400E)
  Column(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(10.dp))
        .background(bg)
        .border(1.dp, border, RoundedCornerShape(10.dp))
        .padding(12.dp),
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Text(text = label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = fg)
    Text(text = parseAlgoInlineMarkdown(text), style = MaterialTheme.typography.bodySmall, color = fg)
  }
}

@Composable
private fun NativeIllustration(assetPath: String) {
  when (assetPath.substringAfterLast('/')) {
    "illus_capno_7cycles.svg" -> {
      Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Column(
          modifier =
            Modifier.weight(1.4f)
              .clip(RoundedCornerShape(8.dp))
              .background(Color(0xFFECFDF5))
              .border(1.dp, Color(0xFF2E7D4F), RoundedCornerShape(8.dp))
              .padding(6.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text("CO₂ > 7,5 mmHg (> 1 kPa)", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF166534))
          Canvas(modifier = Modifier.fillMaxWidth().height(28.dp)) {
            val path = Path().apply {
              moveTo(4f, size.height - 4f)
              val w = (size.width - 8f) / 7f
              for (c in 0 until 7) {
                val x0 = 4f + c * w
                lineTo(x0 + w * 0.15f, size.height - 4f)
                lineTo(x0 + w * 0.25f, 4f)
                lineTo(x0 + w * 0.7f, 4f)
                lineTo(x0 + w * 0.8f, size.height - 4f)
              }
            }
            drawPath(path, color = Color(0xFF15803D), style = Stroke(width = 3f, join = StrokeJoin.Round))
          }
          Text("≥ 7 cycles soutenus = OK", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF14532D))
        }
        Column(
          modifier =
            Modifier.weight(1f)
              .clip(RoundedCornerShape(8.dp))
              .background(Color(0xFFFEF2F2))
              .border(1.dp, Color(0xFFB42336), RoundedCornerShape(8.dp))
              .padding(6.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text("Plat / décroissant", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF991B1B))
          Canvas(modifier = Modifier.fillMaxWidth().height(28.dp)) {
            val path = Path().apply {
              moveTo(4f, size.height - 4f)
              lineTo(size.width * 0.2f, size.height - 14f)
              lineTo(size.width * 0.35f, size.height - 4f)
              lineTo(size.width * 0.5f, size.height - 9f)
              lineTo(size.width * 0.65f, size.height - 4f)
              lineTo(size.width - 4f, size.height - 4f)
            }
            drawPath(path, color = Color(0xFFB42336), style = Stroke(width = 3f, join = StrokeJoin.Round))
          }
          Text("Absent = RETIRER", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF7F1D1D))
        }
      }
    }

    "illus_ped_depth.svg" -> {
      Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(
          Triple("Nourrisson", "≥ 1/3 ≈ 4 cm", "2 pouces encerclants"),
          Triple("Enfant", "≥ 1/3 ≈ 5 cm", "1 ou 2 mains (max 6)"),
        ).forEach { (who, depth, note) ->
          Row(
            modifier =
              Modifier.weight(1f)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFFFFF7F7))
                .border(1.dp, Color(0xFFCE8A84), RoundedCornerShape(8.dp))
                .padding(6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Canvas(modifier = Modifier.size(34.dp, 26.dp)) {
              drawOval(Color(0xFFFDE8EC))
              drawOval(Color(0xFFB42336), style = Stroke(width = 2f))
              drawLine(Color(0xFF9E1B32), Offset(size.width / 2f, 2f), Offset(size.width / 2f, size.height * 0.42f), strokeWidth = 3f)
            }
            Column {
              Text(who, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4A0B14))
              Text(depth, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF9E1B32))
              Text(note, fontSize = 8.sp, color = Color(0xFF525D6B))
            }
          }
        }
      }
    }

    "illus_lud_uterus.svg" -> {
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .padding(top = 4.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFFFDFAF9))
            .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(8.dp))
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Canvas(modifier = Modifier.size(72.dp, 46.dp)) {
          drawRoundRect(Color(0xFFF6E4DC), cornerRadius = CornerRadius(12f, 12f))
          drawCircle(Color(0xFFBFDBFE), radius = 6f, center = Offset(size.width * 0.35f, size.height * 0.55f))
          drawOval(
            color = Color(0xFFF9C5CC),
            topLeft = Offset(size.width * 0.42f, size.height * 0.18f),
            size = Size(size.width * 0.45f, size.height * 0.64f),
          )
          drawLine(
            color = Color(0xFF9E1B32),
            start = Offset(size.width * 0.16f, size.height * 0.5f),
            end = Offset(size.width * 0.4f, size.height * 0.5f),
            strokeWidth = 3.5f,
            cap = StrokeCap.Round,
          )
        }
        Column {
          Text("Latéro-déviation utérine à G", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF9E1B32))
          Text("Décubitus dorsal strict (MCE optimal) · VCI décomprimée", fontSize = 9.sp, color = Color(0xFF475569))
        }
      }
    }

    "illus_scalpel_10.svg" -> {
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .padding(top = 4.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFFFFF5F6))
            .border(1.dp, Color(0xFFB42336), RoundedCornerShape(8.dp))
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Canvas(modifier = Modifier.size(44.dp, 36.dp)) {
          drawRoundRect(Color(0xFFF6E4DC), cornerRadius = CornerRadius(8f, 8f))
          drawLine(
            color = Color(0xFFB42336),
            start = Offset(size.width * 0.5f, size.height * 0.85f),
            end = Offset(size.width * 0.5f, size.height * 0.15f),
            strokeWidth = 3.5f,
            cap = StrokeCap.Round,
          )
        }
        Column {
          Text("Lame bistouri n° 10 (≠ n° 23)", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF7F1D1D))
          Text("Incision verticale médiane ≤ 8 cm (caudo-crâniale) · Mandrin + sonde 6,0 mm", fontSize = 9.sp, color = Color(0xFF475569))
        }
      }
    }
  }
}
