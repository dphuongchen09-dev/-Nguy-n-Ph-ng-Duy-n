package com.example.ui.screens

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.IeltsCurriculumData
import com.example.ui.components.DoneTogglePill
import com.example.ui.components.PentagonDiagramCanvas
import com.example.ui.components.SectionLabel
import com.example.ui.components.VocabPairList
import com.example.ui.theme.LocalIeltsColors
import com.example.ui.viewmodel.ToolboxTab

@Composable
fun ToolboxScreen(
    activeTab: ToolboxTab,
    exampleTopic: String,
    selectedDimensionIndex: Int,
    doneMap: Map<String, Boolean>,
    onSelectTab: (ToolboxTab) -> Unit,
    onSelectExampleTopic: (String) -> Unit,
    onSelectDimension: (Int) -> Unit,
    onToggleRoadmapDay: (String, Boolean) -> Unit,
    onOpenFramework: (String) -> Unit,
    onOpenTopic: (String) -> Unit,
    onPracticeWriting: (String, String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            ToolboxTab.entries.forEach { tab ->
                FilterChip(
                    selected = tab == activeTab,
                    onClick = { onSelectTab(tab) },
                    label = { Text(tab.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.testTag("toolbox_tab_${tab.name.lowercase()}")
                )
            }
        }

        when (activeTab) {
            ToolboxTab.FIVE_DIMENSIONS -> FiveDimensionsView(
                selectedTopic = exampleTopic,
                selectedDimIndex = selectedDimensionIndex,
                onSelectTopic = onSelectExampleTopic,
                onSelectDim = onSelectDimension,
                onPracticeWriting = onPracticeWriting
            )
            ToolboxTab.LINKING -> LinkingWordsView()
            ToolboxTab.TEMPLATES -> SentenceTemplatesView()
            ToolboxTab.ROADMAP -> StudyRoadmapView(
                doneMap = doneMap,
                onToggleDay = onToggleRoadmapDay,
                onOpenFramework = onOpenFramework,
                onOpenTopic = onOpenTopic
            )
        }
    }
}

@Composable
private fun FiveDimensionsView(
    selectedTopic: String,
    selectedDimIndex: Int,
    onSelectTopic: (String) -> Unit,
    onSelectDim: (Int) -> Unit,
    onPracticeWriting: (String, String) -> Unit
) {
    val ext = LocalIeltsColors.current
    val dimensions = IeltsCurriculumData.dimensions
    val examples = IeltsCurriculumData.fiveDimensionExamples[selectedTopic].orEmpty()
    val matchingQuestions = IeltsCurriculumData.forecastGroups
        .filter { it.topic == selectedTopic }
        .flatMap { it.questions }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                IeltsCurriculumData.topics.forEach { topic ->
                    FilterChip(
                        selected = topic == selectedTopic,
                        onClick = { onSelectTopic(topic) },
                        label = { Text(topic) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondary,
                            selectedLabelColor = MaterialTheme.colorScheme.onSecondary
                        )
                    )
                }
            }
        }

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
                    SectionLabel("EXAMPLE ĐA NĂNG · SƠ ĐỒ 5 CHIỀU")
                    Text(
                        text = "Chạm từng chiều trên ngũ giác để xem ví dụ dùng chung cho mọi đề trong topic $selectedTopic.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    PentagonDiagramCanvas(
                        labels = dimensions.map { it.emoji to it.label },
                        selectedIndex = selectedDimIndex,
                        onSelect = onSelectDim
                    )

                    val dim = dimensions.getOrNull(selectedDimIndex)
                    val activeEx = examples.getOrNull(selectedDimIndex).orEmpty()
                    if (dim != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "${dim.emoji} Góc nhìn ${dim.label}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = activeEx,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, ext.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    SectionLabel("CẢ 5 CHIỀU")
                    examples.forEachIndexed { idx, exText ->
                        val d = dimensions[idx]
                        val isSel = idx == selectedDimIndex
                        Surface(
                            color = if (isSel) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelectDim(idx) }
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "${d.emoji} ${d.label}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = exText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, ext.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    SectionLabel("ÁP DỤNG CHO CÁC ĐỀ (${matchingQuestions.size})")
                    matchingQuestions.forEach { q ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onPracticeWriting(q.code, q.text) }
                                .padding(vertical = 6.dp, horizontal = 4.dp)
                        ) {
                            Text(
                                text = "${q.code} · ${q.text.substringBefore(":")}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Filled.EditNote,
                                contentDescription = "Viết bài ${q.code}",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LinkingWordsView() {
    val ext = LocalIeltsColors.current
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SectionLabel("CÔNG THỨC CHUỖI NHÂN – QUẢ")
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Owing to [cause], [effect 1]; as a result, [effect 2]; this, in turn, leads to [effect 3].",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        itemsIndexed(IeltsCurriculumData.linkingGroups) { _, group ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, ext.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = group.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    VocabPairList(
                        items = group.phrases,
                        accentColor = MaterialTheme.colorScheme.secondary
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Ví dụ: ${group.example}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SentenceTemplatesView() {
    val ext = LocalIeltsColors.current
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Surface(
                color = ext.roseContainer,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "🟪 Khung ngữ pháp cố định · 🟨 Chỗ trống [...] để lắp ý tưởng từ Khung tư duy gốc.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.onRoseContainer,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        itemsIndexed(IeltsCurriculumData.sentenceTemplates) { index, section ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, ext.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    SectionLabel("${index + 1}. ${section.title}")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        section.segments.forEach { seg ->
                            Surface(
                                color = if (seg.isBlank) ext.amberContainer else ext.roseContainer.copy(alpha = 0.7f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = seg.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (seg.isBlank) ext.onAmberContainer else ext.onRoseContainer,
                                    fontWeight = if (seg.isBlank) FontWeight.SemiBold else FontWeight.Normal,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudyRoadmapView(
    doneMap: Map<String, Boolean>,
    onToggleDay: (String, Boolean) -> Unit,
    onOpenFramework: (String) -> Unit,
    onOpenTopic: (String) -> Unit
) {
    val ext = LocalIeltsColors.current
    val roadmap = IeltsCurriculumData.studyRoadmap2612
    val completedDays = roadmap.count { doneMap["DAY_${it.dayNumber}"] == true }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.CalendarMonth,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Lộ trình ôn thi 26/12 (11 ngày tăng tốc)",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Text(
                        text = "Hoàn thành $completedDays/${roadmap.size} ngày · Mỗi ngày ghép 1 nhóm đề Forecast + 1 Khung tư duy gốc.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                    )
                    LinearProgressIndicator(
                        progress = { if (roadmap.isNotEmpty()) completedDays.toFloat() / roadmap.size else 0f },
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(999.dp))
                    )
                }
            }
        }

        itemsIndexed(roadmap) { _, plan ->
            val key = "DAY_${plan.dayNumber}"
            val isDone = doneMap[key] == true
            val group = IeltsCurriculumData.forecastGroups.firstOrNull { it.id == plan.forecastGroupId }
            val fw = IeltsCurriculumData.thinkingFrameworks.firstOrNull { it.id == plan.frameworkId }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, ext.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(14.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = plan.dayLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        DoneTogglePill(
                            isDone = isDone,
                            doneLabel = "Xong ngày ${plan.dayNumber}",
                            todoLabel = "Đánh dấu xong",
                            testTag = "roadmap_toggle_$key",
                            onToggle = { onToggleDay(key, isDone) }
                        )
                    }

                    Text(
                        text = plan.focusTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (group != null) {
                            OutlinedButton(
                                onClick = { onOpenTopic(group.topic) },
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.secondary
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "${group.id}: ${group.questions.joinToString(",") { it.code }}",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                        if (fw != null) {
                            OutlinedButton(
                                onClick = { onOpenFramework(fw.id) },
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "${fw.id}: ${fw.shortName}",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
