package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.IeltsCurriculumData
import com.example.model.ForecastGroup
import com.example.model.MatchLevel
import com.example.ui.components.ArgumentChainRow
import com.example.ui.components.DoneTogglePill
import com.example.ui.components.MatchLevelBadge
import com.example.ui.components.SectionLabel
import com.example.ui.components.VocabPairList
import com.example.ui.theme.LocalIeltsColors
import com.example.ui.viewmodel.IeltsViewModel

@Composable
fun ForecastTopicsScreen(
    selectedTopic: String,
    matchFilter: MatchLevel?,
    hideDone: Boolean,
    searchQuery: String,
    doneMap: Map<String, Boolean>,
    onSelectTopic: (String) -> Unit,
    onSelectMatchFilter: (MatchLevel?) -> Unit,
    onToggleHideDone: () -> Unit,
    onSearchChange: (String) -> Unit,
    onToggleGroupDone: (String, Boolean) -> Unit,
    onPracticeWriting: (String, String) -> Unit
) {
    val allTopicOptions = IeltsCurriculumData.topics + IeltsViewModel.ALL_MATCHED_TOPIC

    val filteredGroups = IeltsCurriculumData.forecastGroups.filter { group ->
        val topicOk = if (selectedTopic == IeltsViewModel.ALL_MATCHED_TOPIC) {
            group.matchLevel != MatchLevel.NEW
        } else {
            group.topic == selectedTopic
        }
        val matchOk = matchFilter == null || group.matchLevel == matchFilter
        val doneOk = !hideDone || doneMap[group.id] != true
        val queryOk = searchQuery.isBlank() || run {
            val q = searchQuery.lowercase()
            group.name.lowercase().contains(q) ||
                group.topic.lowercase().contains(q) ||
                group.example.lowercase().contains(q) ||
                group.questions.any { it.code.lowercase().contains(q) || it.text.lowercase().contains(q) } ||
                group.vocab.any { it.phrase.lowercase().contains(q) || it.meaning.lowercase().contains(q) }
        }
        topicOk && matchOk && doneOk && queryOk
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Topic tabs & search controls
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                allTopicOptions.forEach { topic ->
                    val selected = topic == selectedTopic
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectTopic(topic) },
                        label = { Text(topic) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("topic_chip_${topic.hashCode()}")
                    )
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Tìm đề Q1–Q29, từ vựng, chủ đề...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Tìm kiếm đề forecast"
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("forecast_search_input")
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                FilterChip(
                    selected = matchFilter == null,
                    onClick = { onSelectMatchFilter(null) },
                    label = { Text("Tất cả") },
                    modifier = Modifier.testTag("filter_match_all")
                )
                MatchLevel.entries.forEach { level ->
                    FilterChip(
                        selected = matchFilter == level,
                        onClick = { onSelectMatchFilter(level) },
                        label = { Text(level.label) },
                        modifier = Modifier.testTag("filter_match_${level.code}")
                    )
                }
                FilterChip(
                    selected = hideDone,
                    onClick = onToggleHideDone,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.VisibilityOff,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text("Ẩn đã học") },
                    modifier = Modifier.testTag("filter_hide_done")
                )
            }
        }

        if (filteredGroups.isEmpty()) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp)
            ) {
                Text(
                    text = "Không có nhóm đề phù hợp",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Thử bỏ lọc 'Ẩn đã học' hoặc xóa từ khóa tìm kiếm.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredGroups, key = { it.id }) { group ->
                    ForecastGroupCard(
                        group = group,
                        isDone = doneMap[group.id] == true,
                        onToggleDone = { onToggleGroupDone(group.id, doneMap[group.id] == true) },
                        onPracticeWriting = onPracticeWriting
                    )
                }
            }
        }
    }
}

@Composable
private fun ForecastGroupCard(
    group: ForecastGroup,
    isDone: Boolean,
    onToggleDone: () -> Unit,
    onPracticeWriting: (String, String) -> Unit
) {
    val ext = LocalIeltsColors.current
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, ext.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("forecast_card_${group.id}")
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
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MatchLevelBadge(group.matchLevel)
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CalendarToday,
                                contentDescription = null,
                                modifier = Modifier.size(13.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = group.day,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                DoneTogglePill(
                    isDone = isDone,
                    doneLabel = "Đã học xong",
                    todoLabel = "Đánh dấu học",
                    testTag = "toggle_done_${group.id}",
                    onToggle = onToggleDone
                )
            }

            Text(
                text = "${group.id} · ${group.name}",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Questions inside group with one-tap Writing practice button
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                group.questions.forEach { q ->
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = q.code,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = q.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            OutlinedButton(
                                onClick = { onPracticeWriting(q.code, q.text) },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier.testTag("write_from_${q.code}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.EditNote,
                                    contentDescription = "Viết bài cho ${q.code}",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Viết", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            SectionLabel("TRỤC LẬP LUẬN")
            ArgumentChainRow(
                nodes = group.axis,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            )

            SectionLabel("VOCAB BAND 8.0+")
            VocabPairList(
                items = group.vocab,
                accentColor = MaterialTheme.colorScheme.primary
            )

            SectionLabel("VERSATILE EXAMPLE")
            Surface(
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = group.example,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }
}
