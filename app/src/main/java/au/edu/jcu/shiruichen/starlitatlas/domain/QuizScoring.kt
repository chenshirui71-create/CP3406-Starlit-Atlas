package au.edu.jcu.shiruichen.starlitatlas.domain

import au.edu.jcu.shiruichen.starlitatlas.domain.model.*

/** Grades by stable question ID, never by list order or a score supplied by the UI. */
object QuizScoring {
    fun grade(questions: List<QuizQuestion>, selections: List<QuizSelection>): QuizScore {
        require(questions.isNotEmpty()) { "A round needs at least one question." }
        require(questions.map { it.id }.distinct().size == questions.size) {
            "Duplicate question IDs."
        }
        require(selections.map { it.questionId }.distinct().size == selections.size) {
            "Duplicate answers."
        }
        require(selections.map { it.questionId }.toSet() == questions.map { it.id }.toSet()) {
            "Answer every question exactly once."
        }
        val chosen = selections.associateBy { it.questionId }
        val answers =
            questions.map { question ->
                require(
                    question.options.size >= 2 && question.correctIndex in question.options.indices
                )
                val index = chosen.getValue(question.id).selectedIndex
                require(index in question.options.indices) { "Invalid option index." }
                GradedAnswer(question.id, index, index == question.correctIndex)
            }
        return QuizScore(answers.count { it.correct }, questions.size, answers)
    }
}
