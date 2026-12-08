package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class MatchLevel(val code: String, val label: String) {
    FULL("g", "Khớp 100%"),
    PARTIAL("y", "Khớp 1 phần"),
    NEW("n", "Đề mới");

    companion object {
        fun fromCode(code: String): MatchLevel =
            entries.firstOrNull { it.code == code } ?: NEW
    }
}

data class VocabPair(
    val phrase: String,
    val meaning: String
)

data class ForecastQuestion(
    val code: String,
    val text: String
)

data class ForecastGroup(
    val id: String,
    val topic: String,
    val name: String,
    val matchLevel: MatchLevel,
    val day: String,
    val questions: List<ForecastQuestion>,
    val axis: List<String>,
    val vocab: List<VocabPair>,
    val example: String
)

data class MatchedQuestionHint(
    val questionNumber: String,
    val hint: String
)

data class ThinkingFramework(
    val id: String,
    val name: String,
    val question: String,
    val chainsVn: List<List<String>>,
    val chainsEn: List<List<String>>,
    val background: List<String>,
    val clozeText: String,
    val basicVocab: List<VocabPair>,
    val advancedVocab: List<VocabPair>,
    val matchedQuestions: List<MatchedQuestionHint>
) {
    val shortName: String
        get() = name.substringBefore(" (")
}

data class LinkingGroup(
    val title: String,
    val example: String,
    val phrases: List<VocabPair>
)

data class TemplateSegment(
    val text: String,
    val isBlank: Boolean
)

data class TemplateSection(
    val title: String,
    val segments: List<TemplateSegment>
)

data class DimensionInfo(
    val emoji: String,
    val label: String
)

data class StudyDayPlan(
    val dayNumber: Int,
    val dayLabel: String,
    val forecastGroupId: String,
    val frameworkId: String,
    val focusTitle: String
)

@Keep
@IgnoreExtraProperties
data class StudyProgressEntity(
    @DocumentId val id: String = "",
    val userId: String = "",
    val itemKey: String = "",
    val category: String = "forecast",
    val completed: Boolean = false,
    val notes: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class EssayRecordEntity(
    @DocumentId val id: String = "",
    val userId: String = "",
    val questionCode: String = "",
    val promptText: String = "",
    val essayText: String = "",
    val wordCount: Long = 0L,
    val overallBand: Double = 0.0,
    val taskResponseBand: Double = 0.0,
    val coherenceBand: Double = 0.0,
    val lexicalBand: Double = 0.0,
    val grammarBand: Double = 0.0,
    val summaryFeedback: String = "",
    val strengths: List<String> = emptyList(),
    val improvements: List<String> = emptyList(),
    val upgradedSentences: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class AiGradingResult(
    val overallBand: Double,
    val taskResponseBand: Double,
    val coherenceBand: Double,
    val lexicalBand: Double,
    val grammarBand: Double,
    val summaryFeedback: String,
    val strengths: List<String>,
    val improvements: List<String>,
    val upgradedSentences: List<String>
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface GradingUiState {
    data object Idle : GradingUiState
    data object Loading : GradingUiState
    data class Streaming(val statusMessage: String, val receivedChars: Int) : GradingUiState
    data class Success(val result: AiGradingResult, val savedToCloud: Boolean) : GradingUiState
    data class Error(val message: String) : GradingUiState
}
