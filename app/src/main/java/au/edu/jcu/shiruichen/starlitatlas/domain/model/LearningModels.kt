package au.edu.jcu.shiruichen.starlitatlas.domain.model

enum class LearningTopic(val label: String) {
    CONSTELLATIONS("Constellations"),
    PLANETS("Planets"),
}

data class CelestialObject(
    val id: String,
    val name: String,
    val topic: LearningTopic,
    val summary: String,
    val sourceUrl: String,
)

data class QuizQuestion(
    val id: String,
    val objectId: String,
    val topic: LearningTopic,
    val difficulty: Difficulty,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val sourceUrl: String,
)

data class QuizSelection(val questionId: String, val selectedIndex: Int)

data class GradedAnswer(val questionId: String, val selectedIndex: Int, val correct: Boolean)

data class QuizScore(val correct: Int, val total: Int, val answers: List<GradedAnswer>)

data class PracticeAttempt(
    val sessionId: String,
    val topic: LearningTopic,
    val difficulty: Difficulty,
    val completedAt: Long,
    val questionCount: Int,
    val correctCount: Int,
    val durationSeconds: Long,
)

data class AnswerReview(
    val prompt: String,
    val selected: String,
    val correctAnswer: String,
    val explanation: String,
    val correct: Boolean,
)

data class PracticeResult(val attempt: PracticeAttempt, val answers: List<AnswerReview>)

data class ProgressSummary(
    val attempts: Int = 0,
    val questions: Int = 0,
    val correct: Int = 0,
    val seconds: Long = 0,
) {
    val accuracy: Int?
        get() = if (questions == 0) null else (correct * 100.0 / questions).toInt()
}

data class TopicProgress(val topic: LearningTopic, val questions: Int, val correct: Int) {
    val accuracy: Int
        get() = if (questions == 0) 0 else (correct * 100.0 / questions).toInt()
}
