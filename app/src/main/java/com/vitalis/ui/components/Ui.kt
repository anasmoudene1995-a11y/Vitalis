package com.vitalis.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.vitalis.tools.ToolAlert

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailing: String? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        if (trailing != null) {
            Text(
                text = trailing,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Bandeau d'alerte clinique : la couleur porte le niveau, jamais la décoration. */
@Composable
fun AlertBanner(
    text: String,
    alert: ToolAlert,
    modifier: Modifier = Modifier,
) {
    if (text.isBlank() || alert == ToolAlert.NONE) return
    val colors = alertColors(alert)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.background, RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.foreground,
            fontWeight = FontWeight.Medium,
        )
    }
}

/**
 * Ne pas déstructurer un Pair<Color, Color> : `Color` possède déjà ses propres
 * component1()/component2() et la résolution serait ambiguë.
 */
private data class AlertColors(val background: Color, val foreground: Color)

@Composable
private fun alertColors(alert: ToolAlert): AlertColors = when (alert) {
    ToolAlert.DANGER -> AlertColors(
        MaterialTheme.colorScheme.errorContainer,
        MaterialTheme.colorScheme.onErrorContainer,
    )
    ToolAlert.WARNING -> AlertColors(Color(0xFFFFF4E0), Color(0xFF8A4B00))
    ToolAlert.INFO -> AlertColors(
        MaterialTheme.colorScheme.primaryContainer,
        MaterialTheme.colorScheme.onPrimaryContainer,
    )
    ToolAlert.NONE -> AlertColors(
        MaterialTheme.colorScheme.surface,
        MaterialTheme.colorScheme.onSurface,
    )
}

/** Petites étiquettes de contexte : source, catégorie, page, catégorie d'outil. */
@Composable
fun Tag(
    text: String,
    modifier: Modifier = Modifier,
    tone: TagTone = TagTone.NEUTRAL,
) {
    if (text.isBlank()) return
    val colors = when (tone) {
        TagTone.NEUTRAL -> AlertColors(
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant,
        )
        TagTone.ACCENT -> AlertColors(
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer,
        )
        TagTone.WARN -> AlertColors(Color(0xFFFBE7C6), Color(0xFF6B4300))
    }
    Box(
        modifier = modifier
            .background(colors.background, RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = colors.foreground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

enum class TagTone { NEUTRAL, ACCENT, WARN }

@Composable
fun DotSeparator(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(3.dp, 3.dp)
            .background(MaterialTheme.colorScheme.outline, CircleShape),
    )
}

@Composable
fun MetaRow(
    left: String,
    middle: String? = null,
    right: String? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (left.isNotBlank()) {
            Text(left, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
        if (!middle.isNullOrBlank()) {
            DotSeparator()
            Text(middle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
        if (!right.isNullOrBlank()) {
            DotSeparator()
            Text(right, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

/** Texte surligné : les termes de la recherche ressortent sans couleur saturée. */
@Composable
fun HighlightedText(
    text: String,
    ranges: List<IntRange>,
    modifier: Modifier = Modifier,
    style: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.bodyMedium,
    color: Color = MaterialTheme.colorScheme.onSurface,
    maxLines: Int = Int.MAX_VALUE,
) {
    val highlighted = MaterialTheme.colorScheme.primaryContainer
    val onHighlighted = MaterialTheme.colorScheme.onPrimaryContainer

    val annotated = buildAnnotatedString {
        append(text)
        for (range in ranges) {
            val from = range.first.coerceIn(0, text.length)
            val to = range.last + 1
            if (to <= from || from >= text.length) continue
            addStyle(
                SpanStyle(
                    background = highlighted,
                    color = onHighlighted,
                    fontWeight = FontWeight.SemiBold,
                ),
                from,
                minOf(to, text.length),
            )
        }
    }

    Text(
        text = annotated,
        modifier = modifier,
        style = style,
        color = color,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
fun EmptyState(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit = {},
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        icon()
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
    }
}

@Composable
fun Spacer8() = Spacer(Modifier.height(8.dp))

@Composable
fun Spacer16() = Spacer(Modifier.width(16.dp))
