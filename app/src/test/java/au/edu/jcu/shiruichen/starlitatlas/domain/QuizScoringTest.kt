package au.edu.jcu.shiruichen.starlitatlas.domain

import au.edu.jcu.shiruichen.starlitatlas.domain.model.*
import org.junit.Assert.*
import org.junit.Test

class QuizScoringTest {
    private fun question(id: String, correct: Int = 1) =
        QuizQuestion(
            id,
            "venus",
            LearningTopic.PLANETS,
            Difficulty.EASY,
            "Which planet?",
            listOf("Mercury", "Venus", "Mars", "Earth"),
            correct,
            "Atmospheres matter.",
            "https://science.nasa.gov/venus/venus-facts/",
        )

    @Test
    fun answersAreMatchedByIdNotOrder() {
        val result =
            QuizScoring.grade(
                listOf(question("a"), question("b", 2)),
                listOf(QuizSelection("b", 2), QuizSelection("a", 0)),
            )
        assertEquals(1, result.correct)
        assertEquals(2, result.total)
        assertEquals(listOf("a", "b"), result.answers.map { it.questionId })
    }

    @Test
    fun allCorrect() {
        assertEquals(
            1,
            QuizScoring.grade(listOf(question("a")), listOf(QuizSelection("a", 1))).correct,
        )
    }

    @Test
    fun allWrong() {
        assertEquals(
            0,
            QuizScoring.grade(listOf(question("a")), listOf(QuizSelection("a", 0))).correct,
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun missingAnswerIsRejected() {
        QuizScoring.grade(listOf(question("a")), emptyList())
    }

    @Test(expected = IllegalArgumentException::class)
    fun duplicateAnswerIsRejected() {
        QuizScoring.grade(
            listOf(question("a")),
            listOf(QuizSelection("a", 1), QuizSelection("a", 1)),
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun unknownQuestionIsRejected() {
        QuizScoring.grade(listOf(question("a")), listOf(QuizSelection("b", 1)))
    }

    @Test(expected = IllegalArgumentException::class)
    fun negativeOptionIsRejected() {
        QuizScoring.grade(listOf(question("a")), listOf(QuizSelection("a", -1)))
    }

    @Test(expected = IllegalArgumentException::class)
    fun optionPastEndIsRejected() {
        QuizScoring.grade(listOf(question("a")), listOf(QuizSelection("a", 4)))
    }

    @Test(expected = IllegalArgumentException::class)
    fun emptyRoundIsRejected() {
        QuizScoring.grade(emptyList(), emptyList())
    }

    @Test
    fun emptyProgressHasNoInventedAccuracy() {
        assertNull(ProgressSummary().accuracy)
    }
}
