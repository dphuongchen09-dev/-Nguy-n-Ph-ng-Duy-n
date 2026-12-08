package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Construction
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.IeltsCurriculumData
import com.example.model.UiState
import com.example.ui.viewmodel.IeltsViewModel
import com.example.ui.viewmodel.MainDestination

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainShell(
    viewModel: IeltsViewModel,
    isDarkMode: Boolean,
    onToggleTheme: () -> Unit,
    onSignOut: () -> Unit
) {
    val destination by viewModel.destination.collectAsStateWithLifecycle()
    val progressState by viewModel.studyProgressState.collectAsStateWithLifecycle()
    val essaysState by viewModel.essaysState.collectAsStateWithLifecycle()
    val selectedTopic by viewModel.selectedTopic.collectAsStateWithLifecycle()
    val matchFilter by viewModel.matchFilter.collectAsStateWithLifecycle()
    val hideDone by viewModel.hideDone.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedFrameworkId by viewModel.selectedFrameworkId.collectAsStateWithLifecycle()
    val frameworkMode by viewModel.frameworkMode.collectAsStateWithLifecycle()
    val toolboxTab by viewModel.toolboxTab.collectAsStateWithLifecycle()
    val exampleTopic by viewModel.exampleTopic.collectAsStateWithLifecycle()
    val selectedDimIndex by viewModel.selectedDimensionIndex.collectAsStateWithLifecycle()
    val selectedQuestionCode by viewModel.selectedQuestionCode.collectAsStateWithLifecycle()
    val promptText by viewModel.customPromptText.collectAsStateWithLifecycle()
    val essayDraft by viewModel.essayDraftText.collectAsStateWithLifecycle()
    val gradingState by viewModel.gradingUiState.collectAsStateWithLifecycle()
    val actionMessage by viewModel.actionMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(actionMessage) {
        val msg = actionMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearActionMessage()
        }
    }

    val doneMap: Map<String, Boolean> = when (val st = progressState) {
        is UiState.Success -> st.data
        else -> emptyMap()
    }
    val totalUnits = IeltsCurriculumData.forecastGroups.size + IeltsCurriculumData.thinkingFrameworks.size
    val totalDone = IeltsCurriculumData.forecastGroups.count { doneMap[it.id] == true } +
        IeltsCurriculumData.thinkingFrameworks.count { doneMap["K${it.id}"] == true }
    val essayCount = (essaysState as? UiState.Success)?.data?.size ?: 0

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 680.dp

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "IELTS Forecast",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = "⭐ $totalDone / $totalUnits",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = onToggleTheme,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("main_theme_toggle")
                        ) {
                            Icon(
                                imageVector = if (isDarkMode) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                contentDescription = if (isDarkMode) "Chuyển giao diện sáng" else "Chuyển giao diện tối"
                            )
                        }
                        IconButton(
                            onClick = onSignOut,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("sign_out_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "Đăng xuất"
                            )
                        }
                    },
                    modifier = Modifier.statusBarsPadding()
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        modifier = Modifier.navigationBarsPadding()
                    ) {
                        MainDestination.entries.forEach { dest ->
                            val selected = dest == destination
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.navigateTo(dest) },
                                icon = {
                                    Icon(
                                        imageVector = destIcon(dest, selected),
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label, maxLines = 1) },
                                modifier = Modifier.testTag("nav_${dest.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        modifier = Modifier
                            .fillMaxHeight()
                            .navigationBarsPadding()
                    ) {
                        Spacer(modifier = Modifier.weight(0.2f))
                        MainDestination.entries.forEach { dest ->
                            val selected = dest == destination
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.navigateTo(dest) },
                                icon = {
                                    Icon(
                                        imageVector = destIcon(dest, selected),
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag("rail_${dest.name.lowercase()}")
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                Box(
                    contentAlignment = Alignment.TopCenter,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 920.dp)
                    ) {
                        if (progressState is UiState.Loading) {
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Đang đồng bộ tiến độ...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else if (progressState is UiState.Error) {
                            Surface(
                                color = MaterialTheme.colorScheme.errorContainer,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = (progressState as UiState.Error).message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        when (destination) {
                            MainDestination.HOME -> HomeScreen(
                                doneMap = doneMap,
                                essayCount = essayCount,
                                onOpenTopic = viewModel::openTopic,
                                onOpenFramework = viewModel::openFramework,
                                onOpenToolbox = viewModel::openToolbox,
                                onNavigate = viewModel::navigateTo
                            )
                            MainDestination.FORECAST -> ForecastTopicsScreen(
                                selectedTopic = selectedTopic,
                                matchFilter = matchFilter,
                                hideDone = hideDone,
                                searchQuery = searchQuery,
                                doneMap = doneMap,
                                onSelectTopic = viewModel::selectTopic,
                                onSelectMatchFilter = viewModel::setMatchFilter,
                                onToggleHideDone = viewModel::toggleHideDone,
                                onSearchChange = viewModel::setSearchQuery,
                                onToggleGroupDone = { id, cur ->
                                    viewModel.toggleStudyItem(id, "forecast", cur)
                                },
                                onPracticeWriting = viewModel::openQuestionInWriting
                            )
                            MainDestination.FRAMEWORKS -> ThinkingFrameworksScreen(
                                selectedFrameworkId = selectedFrameworkId,
                                studyMode = frameworkMode,
                                doneMap = doneMap,
                                onSelectFramework = viewModel::selectFramework,
                                onSelectMode = viewModel::setFrameworkMode,
                                onToggleDone = { key, cur ->
                                    viewModel.toggleStudyItem(key, "framework", cur)
                                },
                                onPracticeWriting = viewModel::openQuestionInWriting
                            )
                            MainDestination.TOOLBOX -> ToolboxScreen(
                                activeTab = toolboxTab,
                                exampleTopic = exampleTopic,
                                selectedDimensionIndex = selectedDimIndex,
                                doneMap = doneMap,
                                onSelectTab = viewModel::setToolboxTab,
                                onSelectExampleTopic = viewModel::setExampleTopic,
                                onSelectDimension = viewModel::setSelectedDimension,
                                onToggleRoadmapDay = { key, cur ->
                                    viewModel.toggleStudyItem(key, "planner", cur)
                                },
                                onOpenFramework = viewModel::openFramework,
                                onOpenTopic = viewModel::openTopic,
                                onPracticeWriting = viewModel::openQuestionInWriting
                            )
                            MainDestination.WRITING -> WritingGraderScreen(
                                selectedQuestionCode = selectedQuestionCode,
                                promptText = promptText,
                                essayDraft = essayDraft,
                                gradingState = gradingState,
                                essaysState = essaysState,
                                onSelectQuestion = viewModel::setQuestionPrompt,
                                onPromptChange = { txt ->
                                    viewModel.setQuestionPrompt(selectedQuestionCode, txt)
                                },
                                onEssayChange = viewModel::updateEssayDraft,
                                onGradeClick = viewModel::gradeEssayWithAi,
                                onDeleteEssay = viewModel::deleteSavedEssay
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun destIcon(dest: MainDestination, selected: Boolean): ImageVector = when (dest) {
    MainDestination.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
    MainDestination.FORECAST -> if (selected) Icons.Filled.Book else Icons.Outlined.Book
    MainDestination.FRAMEWORKS -> if (selected) Icons.Filled.Psychology else Icons.Outlined.Psychology
    MainDestination.TOOLBOX -> if (selected) Icons.Filled.Construction else Icons.Outlined.Construction
    MainDestination.WRITING -> if (selected) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome
}
