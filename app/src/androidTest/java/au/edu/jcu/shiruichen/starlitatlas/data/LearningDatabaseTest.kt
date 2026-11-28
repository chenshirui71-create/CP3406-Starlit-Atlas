package au.edu.jcu.shiruichen.starlitatlas.data

import androidx.room.Room
import androidx.room.withTransaction
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import au.edu.jcu.shiruichen.starlitatlas.data.local.*
import au.edu.jcu.shiruichen.starlitatlas.domain.model.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LearningDatabaseTest {
    private lateinit var database: AtlasDatabase
    private lateinit var repository: RoomLearningRepository

    @Before
    fun createDatabase() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, AtlasDatabase::class.java).build()
        repository = RoomLearningRepository(database, context)
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun seedIsIdempotent() = runBlocking {
        repository.questions(LearningTopic.PLANETS, Difficulty.EASY)
        repository.questions(LearningTopic.CONSTELLATIONS, Difficulty.HARD)
        assertEquals(24, database.learningDao().questionCount())
    }

    @Test
    fun completedRoundSavesRelationsAndCannotBeDoubleCounted() = runBlocking {
        val questions = repository.questions(LearningTopic.PLANETS, Difficulty.EASY)
        val choices = questions.map { QuizSelection(it.id, it.correctIndex) }
        repeat(2) {
            repository.saveAttempt(
                "same-session",
                LearningTopic.PLANETS,
                Difficulty.EASY,
                choices,
                60,
            )
        }
        val result = requireNotNull(repository.result("same-session").first())
        assertEquals(4, result.answers.size)
        assertEquals(4, result.attempt.correctCount)
        assertEquals(1, repository.summary.first().attempts)
        assertEquals(60L, repository.summary.first().seconds)
    }

    @Test
    fun failedChildInsertRollsBackTheWholeAttempt() = runBlocking {
        try {
            database.withTransaction {
                database
                    .learningDao()
                    .insertAttempt(
                        AttemptEntity(
                            "parent",
                            LearningTopic.PLANETS,
                            Difficulty.EASY,
                            1L,
                            1,
                            1,
                            1L,
                        )
                    )
                database
                    .learningDao()
                    .insertAnswers(
                        listOf(AnswerEntity("missing-parent", "q", 0, "Q", "A", "A", "Why", true))
                    )
            }
            fail("A missing parent must violate the foreign key.")
        } catch (_: android.database.sqlite.SQLiteConstraintException) {
            /* Expected. */
        }
        assertEquals(0, repository.summary.first().attempts)
    }

    @Test
    fun deletingAttemptCascadesToAnswers() = runBlocking {
        val questions = repository.questions(LearningTopic.PLANETS, Difficulty.EASY)
        repository.saveAttempt(
            "delete-me",
            LearningTopic.PLANETS,
            Difficulty.EASY,
            questions.map { QuizSelection(it.id, 0) },
            5,
        )
        database.openHelper.writableDatabase.execSQL(
            "DELETE FROM quiz_attempt WHERE sessionId = 'delete-me'"
        )
        database.openHelper.readableDatabase.query("SELECT COUNT(*) FROM answer_record").use {
            cursor ->
            cursor.moveToFirst()
            assertEquals(0, cursor.getInt(0))
        }
        assertNull(repository.result("delete-me").first())
    }
}
