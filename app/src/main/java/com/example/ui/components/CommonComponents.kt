package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.MatchLevel
import com.example.model.VocabPair
import com.example.ui.theme.LocalIeltsColors
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold,
        modifier = modifier
    )
}

@Composable
fun MatchLevelBadge(level: MatchLevel, modifier: Modifier = Modifier) {
    val ext = LocalIeltsColors.current
    val (bg, fg) = when (level) {
        MatchLevel.FULL -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        MatchLevel.PARTIAL -> ext.amberContainer to ext.onAmberContainer
        MatchLevel.NEW -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(999.dp),
        modifier = modifier
    ) {
        Text(
            text = level.label,
            style = MaterialTheme.typography.labelMedium,
            color = fg,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun DoneTogglePill(
    isDone: Boolean,
    doneLabel: String,
    todoLabel: String,
    testTag: String,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor by animateColorAsState(
        targetValue = if (isDone) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        label = "done_pill_bg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (isDone) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "done_pill_fg"
    )
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (isDone) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline
        ),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onToggle)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Icon(
                imageVector = if (isDone) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                contentDescription = if (isDone) doneLabel else todoLabel,
                tint = contentColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (isDone) doneLabel else todoLabel,
                style = MaterialTheme.typography.labelMedium,
                color = contentColor
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ArgumentChainRow(
    nodes: List<String>,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        nodes.forEachIndexed { index, node ->
            if (index > 0) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(16.dp)
                        .align(Alignment.CenterVertically)
                )
            }
            Surface(
                color = containerColor,
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = node,
                    style = MaterialTheme.typography.bodySmall,
                    color = contentColor,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
fun VocabPairList(
    items: List<VocabPair>,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        items.forEach { pair ->
            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = pair.phrase,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = pair.meaning,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun FrameworkBadgeMedallion(
    code: String,
    title: String,
    isCompleted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalIeltsColors.current
    val circleColor = if (isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
    val leafColor = if (isCompleted) MaterialTheme.colorScheme.tertiary else ext.cardBorder
    val iconColor = if (isCompleted) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
            .padding(6.dp)
            .testTag("badge_${code.lowercase()}")
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(54.dp)
        ) {
            Canvas(modifier = Modifier.size(54.dp)) {
                val r = size.minDimension / 2f
                val center = Offset(size.width / 2f, size.height / 2f)
                // Laurel arc accents on left and right
                drawArc(
                    color = leafColor,
                    startAngle = 125f,
                    sweepAngle = 70f,
                    useCenter = false,
                    topLeft = Offset(center.x - r + 2f, center.y - r + 2f),
                    size = androidx.compose.ui.geometry.Size((r - 2f) * 2f, (r - 2f) * 2f),
                    style = Stroke(width = 4.dp.toPx())
                )
                drawArc(
                    color = leafColor,
                    startAngle = -15f,
                    sweepAngle = 70f,
                    useCenter = false,
                    topLeft = Offset(center.x - r + 2f, center.y - r + 2f),
                    size = androidx.compose.ui.geometry.Size((r - 2f) * 2f, (r - 2f) * 2f),
                    style = Stroke(width = 4.dp.toPx())
                )
                // Inner medallion
                drawCircle(
                    color = circleColor,
                    radius = r * 0.72f,
                    center = center
                )
            }
            Text(
                text = if (isCompleted) "★" else code,
                style = MaterialTheme.typography.labelLarge,
                color = iconColor,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun PentagonDiagramCanvas(
    labels: List<Pair<String, String>>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val outline = MaterialTheme.colorScheme.outline
    val surfaceColor = MaterialTheme.colorScheme.surface
    val selectedContainer = MaterialTheme.colorScheme.primaryContainer

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .height(270.dp)
    ) {
        Canvas(
            modifier = Modifier
                .size(240.dp)
        ) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val radius = size.minDimension * 0.36f
            val pts = (0 until 5).map { i ->
                val angle = -Math.PI / 2.0 + i * 2.0 * Math.PI / 5.0
                Offset(
                    x = cx + (radius * cos(angle)).toFloat(),
                    y = cy + (radius * sin(angle)).toFloat()
                )
            }
            // Outer pentagon ring
            for (i in 0 until 5) {
                val next = (i + 1) % 5
                drawLine(
                    color = outline,
                    start = pts[i],
                    end = pts[next],
                    strokeWidth = 2.dp.toPx()
                )
            }
            // Spokes from center
            pts.forEachIndexed { idx, p ->
                val isSelected = idx == selectedIndex
                drawLine(
                    color = if (isSelected) primary else outline.copy(alpha = 0.7f),
                    start = Offset(cx, cy),
                    end = p,
                    strokeWidth = if (isSelected) 3.dp.toPx() else 1.5.dp.toPx()
                )
            }
            // Center hub
            drawCircle(
                color = secondary.copy(alpha = 0.16f),
                radius = 30.dp.toPx(),
                center = Offset(cx, cy)
            )
            drawCircle(
                color = primary,
                radius = 24.dp.toPx(),
                center = Offset(cx, cy)
            )
        }

        // Center label
        Text(
            text = "5D",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onPrimary,
            fontWeight = FontWeight.Bold
        )

        // Interactive dimension chips positioned around the pentagon
        val offsets = listOf(
            Alignment.TopCenter,
            Alignment.CenterEnd,
            Alignment.BottomEnd,
            Alignment.BottomStart,
            Alignment.CenterStart
        )
        labels.forEachIndexed { idx, (emoji, label) ->
            val isSel = idx == selectedIndex
            Surface(
                color = if (isSel) selectedContainer else surfaceColor,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(
                    width = if (isSel) 2.dp else 1.dp,
                    color = if (isSel) primary else outline
                ),
                shadowElevation = if (isSel) 4.dp else 1.dp,
                modifier = Modifier
                    .align(offsets[idx])
                    .padding(
                        top = if (idx == 0) 4.dp else 0.dp,
                        bottom = if (idx == 2 || idx == 3) 4.dp else 0.dp,
                        start = if (idx == 3 || idx == 4) 6.dp else 0.dp,
                        end = if (idx == 1 || idx == 2) 6.dp else 0.dp
                    )
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onSelect(idx) }
                    .testTag("dimension_node_$idx")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Text(text = emoji, style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isSel) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }
    }
}
