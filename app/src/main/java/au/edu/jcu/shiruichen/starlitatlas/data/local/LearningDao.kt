package au.edu.jcu.shiruichen.starlitatlas.data.local

import androidx.room.*
import au.edu.jcu.shiruichen.starlitatlas.domain.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface LearningDao {
    @Query("SELECT * FROM quiz_attempt ORDER BY completedAt")
    fun allAttempts(): Flow<List<AttemptEntity>>

    @Query("SELECT * FROM quiz_attempt ORDER BY completedAt")
    suspend fun readAttempts(): List<AttemptEntity>

    @Query("SELECT COUNT(*) FROM quiz_question") suspend fun questionCount(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertObjects(rows: List<CelestialObjectEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertQuestions(rows: List<QuestionEntity>)

    @Query("SELECT * FROM celestial_object ORDER BY topic, name")
    fun observeObjects(): Flow<List<CelestialObjectEntity>>

    @Query(
        "SELECT * FROM quiz_question WHERE topic = :topic AND difficulty = :difficulty ORDER BY id"
    )
    suspend fun questions(topic: LearningTopic, difficulty: Difficulty): List<QuestionEntity>

    @Query("SELECT * FROM quiz_question WHERE id IN (:ids)")
    suspend fun questionsById(ids: List<String>): List<QuestionEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAttempt(row: AttemptEntity): Long

    @Insert suspend fun insertAnswers(rows: List<AnswerEntity>)

    @Transaction
    @Query("SELECT * FROM quiz_attempt WHERE sessionId = :id")
    fun observeResult(id: String): Flow<AttemptWithAnswers?>

    @Query(
        "SELECT COUNT(*) AS attempts, COALESCE(SUM(questionCount), 0) AS questions, COALESCE(SUM(correctCount), 0) AS correct, COALESCE(SUM(durationSeconds), 0) AS seconds FROM quiz_attempt"
    )
    fun observeSummary(): Flow<ProgressSummary>

    @Query(
        "SELECT topic, SUM(questionCount) AS questions, SUM(correctCount) AS correct FROM quiz_attempt GROUP BY topic"
    )
    fun observeTopics(): Flow<List<TopicProgress>>

    @Query("SELECT * FROM quiz_attempt ORDER BY completedAt DESC, sessionId LIMIT 10")
    fun observeRecent(): Flow<List<AttemptEntity>>
}
