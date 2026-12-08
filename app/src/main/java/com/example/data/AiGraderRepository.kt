package com.example.data

import android.util.Log
import com.example.model.AiGradingResult
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AiGraderRepository"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class AiGraderRepository {

    private val gradingSchema = Schema.obj(
        properties = mapOf(
            "overallBand" to Schema.double(description = "Overall IELTS Writing Task 2 band score from 0.0 to 9.0 in 0.5 steps"),
            "taskResponseBand" to Schema.double(description = "Task Response band score from 0.0 to 9.0 in 0.5 steps"),
            "coherenceBand" to Schema.double(description = "Coherence and Cohesion band score from 0.0 to 9.0 in 0.5 steps"),
            "lexicalBand" to Schema.double(description = "Lexical Resource band score from 0.0 to 9.0 in 0.5 steps"),
            "grammarBand" to Schema.double(description = "Grammatical Range and Accuracy band score from 0.0 to 9.0 in 0.5 steps"),
            "summaryFeedback" to Schema.string(description = "Concise examiner summary in Vietnamese with English terminology where helpful"),
            "strengths" to Schema.array(
                items = Schema.string(),
                description = "2 to 4 concrete strengths of the essay in Vietnamese"
            ),
            "improvements" to Schema.array(
                items = Schema.string(),
                description = "2 to 4 actionable improvements in Vietnamese"
            ),
            "upgradedSentences" to Schema.array(
                items = Schema.string(),
                description = "2 to 3 Band 8.0+ upgraded English sentence rewrites based on the student's ideas"
            )
        )
    )

    private val systemPrompt = content {
        text(
            "You are a senior IELTS Writing Task 2 Examiner supporting Vietnamese learners. " +
                "Evaluate essays strictly according to official IELTS Band Descriptors (Task Response, Coherence & Cohesion, " +
                "Lexical Resource, Grammatical Range & Accuracy). Give realistic half-band scores (e.g., 5.5, 6.0, 6.5, 7.0, 7.5, 8.0). " +
                "Write summaryFeedback, strengths, and improvements clearly in Vietnamese, and provide upgradedSentences in Band 8.0+ academic English."
        )
    }

    private fun gradingConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = gradingSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryGradingModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = gradingConfig(ThinkingLevel.LOW),
            systemInstruction = systemPrompt
        )
    }

    private val fallbackGradingModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = gradingConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun gradeEssayStream(
        questionPrompt: String,
        essayText: String,
        onChunkProgress: (Int) -> Unit
    ): AiGradingResult {
        val prompt = """
            IELTS Writing Task 2 Prompt:
            $questionPrompt

            Candidate Essay:
            $essayText
        """.trimIndent()

        val jsonString = runWithFallback(primaryGradingModel, fallbackGradingModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onChunkProgress(buffer.length)
                }
            }
            buffer.toString()
        }

        require(jsonString.isNotBlank()) { "AI trả về kết quả trống. Vui lòng thử lại." }
        return parseGradingJson(jsonString)
    }

    private fun parseGradingJson(rawJson: String): AiGradingResult {
        val json = JSONObject(rawJson)
        val strengthsArr = json.optJSONArray("strengths")
        val improvementsArr = json.optJSONArray("improvements")
        val upgradedArr = json.optJSONArray("upgradedSentences")

        val toList = { arr: org.json.JSONArray? ->
            if (arr == null) emptyList()
            else (0 until arr.length()).mapNotNull { idx ->
                arr.optString(idx).takeIf { it.isNotBlank() }
            }
        }

        return AiGradingResult(
            overallBand = json.optDouble("overallBand", 6.0).coerceIn(0.0, 9.0),
            taskResponseBand = json.optDouble("taskResponseBand", 6.0).coerceIn(0.0, 9.0),
            coherenceBand = json.optDouble("coherenceBand", 6.0).coerceIn(0.0, 9.0),
            lexicalBand = json.optDouble("lexicalBand", 6.0).coerceIn(0.0, 9.0),
            grammarBand = json.optDouble("grammarBand", 6.0).coerceIn(0.0, 9.0),
            summaryFeedback = json.optString("summaryFeedback", ""),
            strengths = toList(strengthsArr),
            improvements = toList(improvementsArr),
            upgradedSentences = toList(upgradedArr)
        )
    }
}
