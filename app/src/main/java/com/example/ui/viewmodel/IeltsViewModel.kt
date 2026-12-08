package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiGraderRepository
import com.example.data.IeltsCurriculumData
import com.example.data.IeltsFirestoreRepository
import com.example.model.EssayRecordEntity
import com.example.model.GradingUiState
import com.example.model.MatchLevel
import com.example.model.StudyProgressEntity
import com.example.model.UiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MainDestination(val label: String) {
    HOME("Home"),
    FORECAST("Forecast"),
    FRAMEWORKS("Tư duy"),
    TOOLBOX("Công cụ"),
    WRITING("AI Chấm")
}

enum class ToolboxTab(val label: String) {
    FIVE_DIMENSIONS("Example 5D"),
    LINKING("Từ nối"),
    TEMPLATES("Mẫu câu"),
    ROADMAP("Lộ trình 26/12")
}

enum class FrameworkStudyMode(val label: String) {
    FLASHCARD("Flashcard"),
    CLOZE("Đục lỗ"),
    VOCAB("Từ vựng")
}

class IeltsViewModel(
    private val firestoreRepository: IeltsFirestoreRepository,
    private val aiGraderRepository: AiGraderRepository,
    val currentUserId: String
) : ViewModel() {

    val studyProgressState: StateFlow<UiState<Map<String, Boolean>>> =
        firestoreRepository.observeStudyProgress(currentUserId)
            .map<List<StudyProgressEntity>, UiState<Map<String, Boolean>>> { items ->
                UiState.Success(items.associate { it.itemKey to it.completed })
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing study progress", rootError)
                emit(UiState.Error(rootError.message ?: "Không thể tải tiến độ học tập."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val essaysState: StateFlow<UiState<List<EssayRecordEntity>>> =
        firestoreRepository.observeEssays(currentUserId)
            .map<List<EssayRecordEntity>, UiState<List<EssayRecordEntity>>> { items ->
                UiState.Success(items)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing essays", rootError)
                emit(UiState.Error(rootError.message ?: "Không thể tải lịch sử bài viết."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    private val _destination = MutableStateFlow(MainDestination.HOME)
    val destination: StateFlow<MainDestination> = _destination.asStateFlow()

    private val _selectedTopic = MutableStateFlow(IeltsCurriculumData.topics.first())
    val selectedTopic: StateFlow<String> = _selectedTopic.asStateFlow()

    private val _matchFilter = MutableStateFlow<MatchLevel?>(null)
    val matchFilter: StateFlow<MatchLevel?> = _matchFilter.asStateFlow()

    private val _hideDone = MutableStateFlow(false)
    val hideDone: StateFlow<Boolean> = _hideDone.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedFrameworkId = MutableStateFlow(IeltsCurriculumData.thinkingFrameworks.first().id)
    val selectedFrameworkId: StateFlow<String> = _selectedFrameworkId.asStateFlow()

    private val _frameworkMode = MutableStateFlow(FrameworkStudyMode.FLASHCARD)
    val frameworkMode: StateFlow<FrameworkStudyMode> = _frameworkMode.asStateFlow()

    private val _toolboxTab = MutableStateFlow(ToolboxTab.FIVE_DIMENSIONS)
    val toolboxTab: StateFlow<ToolboxTab> = _toolboxTab.asStateFlow()

    private val _exampleTopic = MutableStateFlow(IeltsCurriculumData.topics.first())
    val exampleTopic: StateFlow<String> = _exampleTopic.asStateFlow()

    private val _selectedDimensionIndex = MutableStateFlow(0)
    val selectedDimensionIndex: StateFlow<Int> = _selectedDimensionIndex.asStateFlow()

    private val _selectedQuestionCode = MutableStateFlow("Q5")
    val selectedQuestionCode: StateFlow<String> = _selectedQuestionCode.asStateFlow()

    private val _customPromptText = MutableStateFlow(
        IeltsCurriculumData.allQuestions.firstOrNull { it.first == "Q5" }?.second.orEmpty()
    )
    val customPromptText: StateFlow<String> = _customPromptText.asStateFlow()

    private val _essayDraftText = MutableStateFlow("")
    val essayDraftText: StateFlow<String> = _essayDraftText.asStateFlow()

    private val _gradingUiState = MutableStateFlow<GradingUiState>(GradingUiState.Idle)
    val gradingUiState: StateFlow<GradingUiState> = _gradingUiState.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    fun navigateTo(dest: MainDestination) {
        _destination.value = dest
    }

    fun openTopic(topic: String) {
        _selectedTopic.value = topic
        _destination.value = MainDestination.FORECAST
    }

    fun openFramework(frameworkId: String) {
        _selectedFrameworkId.value = frameworkId
        _destination.value = MainDestination.FRAMEWORKS
    }

    fun openToolbox(tab: ToolboxTab) {
        _toolboxTab.value = tab
        _destination.value = MainDestination.TOOLBOX
    }

    fun openQuestionInWriting(code: String, prompt: String) {
        _selectedQuestionCode.value = code
        _customPromptText.value = prompt
        _gradingUiState.value = GradingUiState.Idle
        _destination.value = MainDestination.WRITING
    }

    fun selectTopic(topic: String) {
        _selectedTopic.value = topic
    }

    fun setMatchFilter(level: MatchLevel?) {
        _matchFilter.value = level
    }

    fun toggleHideDone() {
        _hideDone.value = !_hideDone.value
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectFramework(id: String) {
        _selectedFrameworkId.value = id
    }

    fun setFrameworkMode(mode: FrameworkStudyMode) {
        _frameworkMode.value = mode
    }

    fun setToolboxTab(tab: ToolboxTab) {
        _toolboxTab.value = tab
    }

    fun setExampleTopic(topic: String) {
        _exampleTopic.value = topic
    }

    fun setSelectedDimension(index: Int) {
        _selectedDimensionIndex.value = index.coerceIn(0, 4)
    }

    fun setQuestionPrompt(code: String, prompt: String) {
        _selectedQuestionCode.value = code
        _customPromptText.value = prompt
    }

    fun updateEssayDraft(text: String) {
        _essayDraftText.value = text
    }

    fun clearActionMessage() {
        _actionMessage.value = null
    }

    fun toggleStudyItem(itemKey: String, category: String, currentlyCompleted: Boolean) {
        viewModelScope.launch {
            val result = firestoreRepository.setStudyProgress(
                userId = currentUserId,
                itemKey = itemKey,
                category = category,
                completed = !currentlyCompleted
            )
            result.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Không thể lưu tiến độ."
            }
        }
    }

    fun gradeEssayWithAi() {
        val prompt = _customPromptText.value.trim()
        val essay = _essayDraftText.value.trim()
        if (prompt.isBlank()) {
            _gradingUiState.value = GradingUiState.Error("Vui lòng chọn hoặc nhập đề bài IELTS Task 2.")
            return
        }
        if (essay.length < 30) {
            _gradingUiState.value = GradingUiState.Error("Bài viết cần ít nhất 30 ký tự để AI chấm điểm chính xác.")
            return
        }

        val words = essay.split(Regex("\\s+")).count { it.isNotBlank() }

        viewModelScope.launch {
            _gradingUiState.value = GradingUiState.Loading
            try {
                val result = aiGraderRepository.gradeEssayStream(
                    questionPrompt = prompt,
                    essayText = essay,
                    onChunkProgress = { chars ->
                        _gradingUiState.value = GradingUiState.Streaming(
                            statusMessage = "Giám khảo AI đang phân tích bài viết...",
                            receivedChars = chars
                        )
                    }
                )
                val saveRes = firestoreRepository.saveEssayRecord(
                    userId = currentUserId,
                    questionCode = _selectedQuestionCode.value,
                    promptText = prompt,
                    essayText = essay,
                    wordCount = words,
                    gradingResult = result
                )
                if (saveRes.isFailure) {
                    _actionMessage.value = saveRes.exceptionOrNull()?.localizedMessage
                        ?: "Đã chấm điểm nhưng chưa thể lưu lên đám mây."
                }
                _gradingUiState.value = GradingUiState.Success(
                    result = result,
                    savedToCloud = saveRes.isSuccess
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI grading timed out", e)
                _gradingUiState.value = GradingUiState.Error("Quá thời gian phản hồi từ AI. Vui lòng thử lại.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI grading failed", e)
                _gradingUiState.value = GradingUiState.Error(
                    e.localizedMessage ?: "Không thể chấm bài lúc này. Vui lòng thử lại."
                )
            }
        }
    }

    fun deleteSavedEssay(essayId: String) {
        viewModelScope.launch {
            val res = firestoreRepository.deleteEssayRecord(currentUserId, essayId)
            res.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Không thể xóa bài viết."
            }
        }
    }

    companion object {
        private const val TAG = "IeltsViewModel"
        private const val STOP_TIMEOUT_MILLIS = 5000L
        const val ALL_MATCHED_TOPIC = "Tất cả đề khớp tư duy gốc"
    }
}
