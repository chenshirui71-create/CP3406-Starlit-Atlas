package au.edu.jcu.shiruichen.starlitatlas.data.local

import android.content.Context
import androidx.room.withTransaction
import au.edu.jcu.shiruichen.starlitatlas.data.repository.LearningRepository
import au.edu.jcu.shiruichen.starlitatlas.domain.QuizScoring
import au.edu.jcu.shiruichen.starlitatlas.domain.model.*
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

@Singleton
class RoomLearningRepository
@Inject
constructor(private val database: AtlasDatabase, @ApplicationContext private val context: Context) :
    LearningRepository {
    private val dao = database.learningDao()
    private val seedLock = Mutex()

    private suspend fun seedIfNeeded() =
        seedLock.withLock {
            if (dao.questionCount() == 0) {
                val content =
                    withContext(Dispatchers.IO) {
                        context.assets.open("learning_content.json").bufferedReader().use {
                            Json.decodeFromString<SeedContent>(it.readText())
                        }
                    }
                content.validate()
                // Both tables appear together. A failed seed never leaves half a question bank.
                database.withTransaction {
                    dao.insertObjects(content.objects.map { it.asEntity() })
                    dao.insertQuestions(content.questions.map { it.asEntity() })
                }
            }
        }

    override fun observeObjects(): Flow<List<CelestialObject>> = flow {
        seedIfNeeded()
        emitAll(dao.observeObjects().map { rows -> rows.map { it.asModel() } })
    }

    override suspend fun questions(
        topic: LearningTopic,
        difficulty: Difficulty,
    ): List<QuizQuestion> {
        seedIfNeeded()
        return dao.questions(topic, difficulty).map { it.asModel() }
    }

    override suspend fun restoreQuestions(ids: List<String>): List<QuizQuestion> {
        seedIfNeeded()
        val byId = dao.questionsById(ids).associateBy { it.id }
        require(byId.size == ids.size) { "Some saved questions are unavailable." }
        return ids.map { byId.getValue(it).asModel() }
    }

    override suspend fun currentHistoryRevision(): Long =
        database.historyAdminDao().generation() ?: 0

    override suspend fun saveAttempt(
        sessionId: String,
        topic: LearningTopic,
        difficulty: Difficulty,
        selections: List<QuizSelection>,
        durationSeconds: Long,
        expectedRevision: Long,
    ) {
        require(sessionId.isNotBlank() && durationSeconds >= 0)
        val questions = restoreQuestions(selections.map { it.questionId })
        require(questions.all { it.topic == topic && it.difficulty == difficulty })
        val score = QuizScoring.grade(questions, selections)
        database.withTransaction {
            if (currentHistoryRevision() != expectedRevision) throw HistoryClearedException()
            val inserted =
                dao.insertAttempt(
                    AttemptEntity(
                        sessionId,
                        topic,
                        difficulty,
                        System.currentTimeMillis(),
                        score.total,
                        score.correct,
                        durationSeconds,
                    )
                )
            // Repeated taps/recreation use the same session ID and cannot double-count a round.
            if (inserted != -1L)
                dao.insertAnswers(
                    score.answers.mapIndexed { position, answer ->
                        val q = questions.first { it.id == answer.questionId }
                        AnswerEntity(
                            sessionId,
                            q.id,
                            position,
                            q.prompt,
                            q.options[answer.selectedIndex],
                            q.options[q.correctIndex],
                            q.explanation,
                            answer.correct,
                        )
                    }
                )
        }
    }

    override fun result(sessionId: String): Flow<PracticeResult?> =
        dao.observeResult(sessionId).map { row ->
            row?.let {
                PracticeResult(
                    it.attempt.asModel(),
                    it.answers
                        .sortedBy { answer -> answer.position }
                        .map { answer ->
                            AnswerReview(
                                answer.prompt,
                                answer.selected,
                                answer.correctAnswer,
                                answer.explanation,
                                answer.correct,
                            )
                        },
                )
            }
        }

    override val summary = dao.observeSummary()
    override val topics = dao.observeTopics()
    override val recent = dao.observeRecent().map { rows -> rows.map { it.asModel() } }
}
