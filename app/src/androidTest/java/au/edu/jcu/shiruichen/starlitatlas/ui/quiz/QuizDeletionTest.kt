package au.edu.jcu.shiruichen.starlitatlas.ui.quiz

import androidx.lifecycle.SavedStateHandle
import androidx.test.platform.app.InstrumentationRegistry
import au.edu.jcu.shiruichen.starlitatlas.data.repository.LearningRepository
import au.edu.jcu.shiruichen.starlitatlas.domain.model.*
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.*
import org.junit.Test

class QuizDeletionTest {

    @Test
    fun clearedHistoryEndsOldQuizWithoutPromotingRevision() = onMain {
        val repository = FakeLearning()
        val vm =
            QuizViewModel(
                repository,
                SavedStateHandle(mapOf("topic" to "PLANETS", "difficulty" to "EASY")),
            )
        assertEquals(4, vm.state.value.questions.size)
        repeat(3) {
            vm.choose(0)
            vm.next()
        }
        vm.choose(0)
        repository.revision = 1
        vm.next()
        assertTrue(vm.state.value.questions.isEmpty())
        assertTrue(vm.state.value.error!!.contains("History was deleted"))
        assertEquals(0, repository.saved)
    }

    @Test
    fun newQuizAfterClearingUsesCurrentRevision() = onMain {
        val repository = FakeLearning().apply { revision = 1 }
        val vm =
            QuizViewModel(
                repository,
                SavedStateHandle(mapOf("topic" to "PLANETS", "difficulty" to "EASY")),
            )
        repeat(4) {
            vm.choose(0)
            vm.next()
        }
        assertEquals(1, repository.saved)
        assertNotNull(vm.state.value.completedId)
    }

    // Route decoding uses Android Bundle/NavType; exercise real Android instead of JVM stubs.
    private fun onMain(block: () -> Unit) =
        InstrumentationRegistry.getInstrumentation().runOnMainSync(block)

    private class FakeLearning : LearningRepository {
        var revision = 0L
        var saved = 0
        private val bank =
            (1..4).map {
                QuizQuestion(
                    "q$it",
                    "planet",
                    LearningTopic.PLANETS,
                    Difficulty.EASY,
                    "Question $it",
                    listOf("A", "B", "C", "D"),
                    0,
                    "Explanation",
                    "https://science.nasa.gov/",
                )
            }

        override fun observeObjects() = flowOf(emptyList<CelestialObject>())

        override suspend fun questions(topic: LearningTopic, difficulty: Difficulty) = bank

        override suspend fun restoreQuestions(ids: List<String>) =
            ids.map { id -> bank.first { it.id == id } }

        override suspend fun currentHistoryRevision() = revision

        override suspend fun saveAttempt(
            sessionId: String,
            topic: LearningTopic,
            difficulty: Difficulty,
            selections: List<QuizSelection>,
            durationSeconds: Long,
            expectedRevision: Long,
        ) {
            if (revision != expectedRevision) throw HistoryClearedException()
            saved++
        }

        override fun result(sessionId: String) = flowOf<PracticeResult?>(null)

        override val summary = flowOf(ProgressSummary())
        override val topics = flowOf(emptyList<TopicProgress>())
        override val recent = flowOf(emptyList<PracticeAttempt>())
    }
}
