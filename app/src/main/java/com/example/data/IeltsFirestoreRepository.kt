package com.example.data

import android.content.Context
import com.example.R
import com.example.model.AiGradingResult
import com.example.model.EssayRecordEntity
import com.example.model.StudyProgressEntity
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class IeltsFirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Vui lòng đăng nhập Google để đồng bộ dữ liệu.")

    fun observeStudyProgress(userId: String): Flow<List<StudyProgressEntity>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "User ID mismatch." }
        val path = "users/$uid/study_progress"
        emitAll(
            db.collection("users").document(uid).collection("study_progress")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        StudyProgressEntity::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun setStudyProgress(
        userId: String,
        itemKey: String,
        category: String,
        completed: Boolean,
        notes: String? = null
    ): Result<Unit> {
        var docPath = "users/$userId/study_progress/$itemKey"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            require(itemKey.isNotBlank() && itemKey.length <= 64) { "Invalid itemKey." }
            require(category in listOf("forecast", "framework", "planner")) { "Invalid category." }
            val cleanNotes = notes?.take(1000)

            val docRef = db.collection("users").document(uid)
                .collection("study_progress").document(itemKey)
            docPath = docRef.path

            val existingSnap = docRef.get().await()
            if (existingSnap.exists()) {
                val updateMap = mapOf(
                    "completed" to completed,
                    "notes" to cleanNotes,
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.update(updateMap).await()
            } else {
                val createMap = mapOf(
                    "userId" to uid,
                    "itemKey" to itemKey,
                    "category" to category,
                    "completed" to completed,
                    "notes" to cleanNotes,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(createMap).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observeEssays(userId: String): Flow<List<EssayRecordEntity>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "User ID mismatch." }
        val path = "users/$uid/essays"
        emitAll(
            db.collection("users").document(uid).collection("essays")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        EssayRecordEntity::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveEssayRecord(
        userId: String,
        questionCode: String,
        promptText: String,
        essayText: String,
        wordCount: Int,
        gradingResult: AiGradingResult
    ): Result<Unit> {
        var docPath = "users/$userId/essays"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val trimmedEssay = essayText.trim().take(15000)
            require(trimmedEssay.length >= 10) { "Bài viết cần ít nhất 10 ký tự để lưu." }

            val docRef = db.collection("users").document(uid)
                .collection("essays").document()
            docPath = docRef.path

            val payload = mapOf(
                "userId" to uid,
                "questionCode" to questionCode.trim().take(32).ifBlank { "CUSTOM" },
                "promptText" to promptText.trim().take(1200).ifBlank { "IELTS Writing Task 2" },
                "essayText" to trimmedEssay,
                "wordCount" to wordCount.coerceIn(0, 5000),
                "overallBand" to gradingResult.overallBand.coerceIn(0.0, 9.0),
                "taskResponseBand" to gradingResult.taskResponseBand.coerceIn(0.0, 9.0),
                "coherenceBand" to gradingResult.coherenceBand.coerceIn(0.0, 9.0),
                "lexicalBand" to gradingResult.lexicalBand.coerceIn(0.0, 9.0),
                "grammarBand" to gradingResult.grammarBand.coerceIn(0.0, 9.0),
                "summaryFeedback" to gradingResult.summaryFeedback.take(6000),
                "strengths" to gradingResult.strengths.take(10),
                "improvements" to gradingResult.improvements.take(10),
                "upgradedSentences" to gradingResult.upgradedSentences.take(10),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteEssayRecord(userId: String, essayId: String): Result<Unit> {
        var docPath = "users/$userId/essays/$essayId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user delete." }
            require(essayId.isNotBlank()) { "Essay ID must not be blank." }
            val docRef = db.collection("users").document(uid)
                .collection("essays").document(essayId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
