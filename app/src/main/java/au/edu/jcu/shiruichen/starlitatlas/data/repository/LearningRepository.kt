package au.edu.jcu.shiruichen.starlitatlas.data.repository

import au.edu.jcu.shiruichen.starlitatlas.domain.model.*
import kotlinx.coroutines.flow.Flow

interface LearningRepository {
    fun observeObjects(): Flow<List<CelestialObject>>

    suspend fun questions(topic: LearningTopic, difficulty: Difficulty): List<QuizQuestion>

    suspend fun restoreQuestions(ids: List<String>): List<QuizQuestion>

    suspend fun currentHistoryRevision(): Long

    suspend fun saveAttempt(
        sessionId: String,
        topic: LearningTopic,
        difficulty: Difficulty,
        selections: List<QuizSelection>,
        durationSeconds: Long,
        expectedRevision: Long = 0,
    )

    fun result(sessionId: String): Flow<PracticeResult?>

    val summary: Flow<ProgressSummary>
    val topics: Flow<List<TopicProgress>>
    val recent: Flow<List<PracticeAttempt>>
}
