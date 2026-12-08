package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.IeltsCurriculumData
import com.example.model.ThinkingFramework
import com.example.ui.components.ArgumentChainRow
import com.example.ui.components.DoneTogglePill
import com.example.ui.components.SectionLabel
import com.example.ui.components.VocabPairList
import com.example.ui.theme.LocalIeltsColors
import com.example.ui.viewmodel.FrameworkStudyMode

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThinkingFrameworksScreen(
    selectedFrameworkId: String,
    studyMode: FrameworkStudyMode,
    doneMap: Map<String, Boolean>,
    onSelectFramework: (String) -> Unit,
    onSelectMode: (FrameworkStudyMode) -> Unit,
    onToggleDone: (String, Boolean) -> Unit,
    onPracticeWriting: (String, String) -> Unit
) {
    val ext = LocalIeltsColors.current
    val frameworks = IeltsCurriculumData.thinkingFrameworks
    val active = frameworks.firstOrNull { it.id == selectedFrameworkId } ?: frameworks.first()
    val isDone = doneMap["K${active.id}"] == true

    var isFlipped by remember(active.id) { mutableStateOf(false) }
    val revealedCloze = remember(active.id) { mutableStateMapOf<Int, Boolean>() }

    Column(modifier = Modifier.fillMaxSize()) {
        // Selector strip for P1..P10 and Mode tabs
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                frameworks.forEach { fw ->
                    val selected = fw.id == active.id
                    val doneFw = doneMap["K${fw.id}"] == true
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectFramework(fw.id) },
                        label = {
                            Text(if (doneFw) "✓ ${fw.id} ${fw.shortName}" else "${fw.id} ${fw.shortName}")
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("framework_chip_${fw.id}")
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FrameworkStudyMode.entries.forEach { mode ->
                    val sel = mode == studyMode
                    FilterChip(
                        selected = sel,
                        onClick = { onSelectMode(mode) },
                        label = { Text(mode.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondary,
                            selectedLabelColor = MaterialTheme.colorScheme.onSecondary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("framework_mode_${mode.name.lowercase()}")
                    )
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Header Card
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, ext.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = "Khung ${active.id}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }

                            DoneTogglePill(
                                isDone = isDone,
                                doneLabel = "Đã thuộc",
                                todoLabel = "Đánh dấu thuộc",
                                testTag = "toggle_framework_${active.id}",
                                onToggle = { onToggleDone("K${active.id}", isDone) }
                            )
                        }

                        Text(
                            text = active.name,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "❓ ${active.question}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Mode-specific interactive card
            item {
                when (studyMode) {
                    FrameworkStudyMode.FLASHCARD -> {
                        FlashcardPanel(
                            framework = active,
                            isFlipped = isFlipped,
                            onFlip = { isFlipped = !isFlipped }
                        )
                    }
                    FrameworkStudyMode.CLOZE -> {
                        ClozePanel(
                            framework = active,
                            revealedMap = revealedCloze,
                            onToggleBlank = { idx ->
                                revealedCloze[idx] = !(revealedCloze[idx] ?: false)
                            },
                            onToggleAll = {
                                val tokens = parseClozeParts(active.clozeText).count { it.second }
                                val anyHidden = (0 until tokens).any { revealedCloze[it] != true }
                                for (i in 0 until tokens) {
                                    revealedCloze[i] = anyHidden
                                }
                            }
                        )
                    }
                    FrameworkStudyMode.VOCAB -> {
                        VocabModePanel(framework = active)
                    }
                }
            }

            // Always show Argument Axis VN / EN & Background Knowledge when not redundant, or as reference
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, ext.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        SectionLabel("TRỤC LẬP LUẬN SONG NGỮ (VN / EN)")
                        active.chainsVn.forEachIndexed { idx, vnNodes ->
                            ArgumentChainRow(
                                nodes = vnNodes,
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            val enNodes = active.chainsEn.getOrNull(idx)
                            if (!enNodes.isNullOrEmpty()) {
                                ArgumentChainRow(
                                    nodes = enNodes,
                                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                            if (idx < active.chainsVn.lastIndex) {
                                Spacer(modifier = Modifier.height(4.dp))
                            }
                        }

                        SectionLabel("KIẾN THỨC NỀN")
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            active.background.forEach { bg ->
                                Text(
                                    text = "• $bg",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Matched Forecast Questions
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, ext.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        SectionLabel("ĐỀ FORECAST ÁP DỤNG ĐƯỢC (${active.matchedQuestions.size})")
                        active.matchedQuestions.forEach { match ->
                            val fullQuestion = IeltsCurriculumData.questionMap[match.questionNumber]
                                ?: "IELTS Writing Task 2 Question ${match.questionNumber}"
                            val qCode = "Q${match.questionNumber}"
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(12.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "$qCode · ${fullQuestion.substringBefore(":")}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "💡 ${match.hint}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    OutlinedButton(
                                        onClick = { onPracticeWriting(qCode, fullQuestion) },
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            contentColor = MaterialTheme.colorScheme.primary
                                        )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.EditNote,
                                            contentDescription = "Luyện viết $qCode",
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Viết", style = MaterialTheme.typography.labelMedium)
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
private fun FlashcardPanel(
    framework: ThinkingFramework,
    isFlipped: Boolean,
    onFlip: () -> Unit
) {
    val ext = LocalIeltsColors.current
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isFlipped) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onFlip)
            .testTag("framework_flashcard")
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(18.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isFlipped) "MẶT SAU · TƯ DUY & TỪ KHÓA" else "MẶT TRƯỚC · CÂU HỎI GỐC",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Flip,
                            contentDescription = "Lật thẻ",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Chạm để lật",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }

            if (!isFlipped) {
                Text(
                    text = framework.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = framework.question,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(spring(stiffness = Spring.StiffnessMedium)),
                    exit = fadeOut()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        framework.chainsVn.forEach { branch ->
                            ArgumentChainRow(
                                nodes = branch,
                                containerColor = MaterialTheme.colorScheme.surface,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        SectionLabel("CỤM BAND 7.5+ CẦN NHỚ")
                        VocabPairList(
                            items = framework.advancedVocab,
                            accentColor = ext.roseAccent
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ClozePanel(
    framework: ThinkingFramework,
    revealedMap: Map<Int, Boolean>,
    onToggleBlank: (Int) -> Unit,
    onToggleAll: () -> Unit
) {
    val ext = LocalIeltsColors.current
    val parts = remember(framework.clozeText) { parseClozeParts(framework.clozeText) }
    var blankIdx = 0

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, ext.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                SectionLabel("ĐỤC LỖ GHI NHỚ (CHẠM VÀO Ô HỒNG)")
                TextButton(
                    onClick = onToggleAll,
                    modifier = Modifier.testTag("cloze_toggle_all")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Visibility,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Hiện / ẩn hết")
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                parts.forEach { (text, isBlank) ->
                    if (!isBlank) {
                        Text(
                            text = text,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                    } else {
                        val idx = blankIdx++
                        val shown = revealedMap[idx] == true
                        Surface(
                            color = if (shown) ext.roseContainer else ext.roseAccent,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onToggleBlank(idx) }
                                .testTag("cloze_blank_$idx")
                        ) {
                            Text(
                                text = if (shown) text else "• ".repeat(text.length.coerceIn(4, 12)).trim(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (shown) ext.onRoseContainer else Color.White,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VocabModePanel(framework: ThinkingFramework) {
    val ext = LocalIeltsColors.current
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, ext.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            SectionLabel("TỪ VỰNG NỀN")
            VocabPairList(
                items = framework.basicVocab,
                accentColor = MaterialTheme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.height(4.dp))
            SectionLabel("CỤM NÂNG CẤP BAND 7.5+")
            VocabPairList(
                items = framework.advancedVocab,
                accentColor = ext.roseAccent
            )
        }
    }
}

private fun parseClozeParts(raw: String): List<Pair<String, Boolean>> {
    val regex = Regex("\\{\\{(.+?)\\}\\}")
    val out = mutableListOf<Pair<String, Boolean>>()
    var last = 0
    regex.findAll(raw).forEach { m ->
        if (m.range.first > last) {
            val plain = raw.substring(last, m.range.first).trim()
            if (plain.isNotEmpty()) out.add(plain to false)
        }
        out.add(m.groupValues[1] to true)
        last = m.range.last + 1
    }
    if (last < raw.length) {
        val tail = raw.substring(last).trim()
        if (tail.isNotEmpty()) out.add(tail to false)
    }
    return out
}
