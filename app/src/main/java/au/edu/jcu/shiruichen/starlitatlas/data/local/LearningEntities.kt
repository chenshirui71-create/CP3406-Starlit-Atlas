package au.edu.jcu.shiruichen.starlitatlas.data.local

import androidx.room.*
import au.edu.jcu.shiruichen.starlitatlas.domain.model.*
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Entity(tableName = "celestial_object")
data class CelestialObjectEntity(
    @PrimaryKey val id: String,
    val name: String,
    val topic: LearningTopic,
    val summary: String,
    val sourceUrl: String,
)

@Entity(
    tableName = "quiz_question",
    foreignKeys =
        [
            ForeignKey(
                entity = CelestialObjectEntity::class,
                parentColumns = ["id"],
                childColumns = ["objectId"],
                onDelete = ForeignKey.RESTRICT,
            )
        ],
    indices = [Index("objectId"), Index(value = ["topic", "difficulty"])],
)
data class QuestionEntity(
    @PrimaryKey val id: String,
    val objectId: String,
    val topic: LearningTopic,
    val difficulty: Difficulty,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val sourceUrl: String,
)

@Entity(tableName = "quiz_attempt")
data class AttemptEntity(
    @PrimaryKey val sessionId: String,
    val topic: LearningTopic,
    val difficulty: Difficulty,
    val completedAt: Long,
    val questionCount: Int,
    val correctCount: Int,
    val durationSeconds: Long,
)

@Entity(
    tableName = "answer_record",
    primaryKeys = ["sessionId", "questionId"],
    foreignKeys =
        [
            ForeignKey(
                entity = AttemptEntity::class,
                parentColumns = ["sessionId"],
                childColumns = ["sessionId"],
                onDelete = ForeignKey.CASCADE,
            )
        ],
    indices = [Index("sessionId")],
)
data class AnswerEntity(
    val sessionId: String,
    val questionId: String,
    val position: Int,
    val prompt: String,
    val selected: String,
    val correctAnswer: String,
    val explanation: String,
    val correct: Boolean,
)

data class AttemptWithAnswers(
    @Embedded val attempt: AttemptEntity,
    @Relation(parentColumn = "sessionId", entityColumn = "sessionId")
    val answers: List<AnswerEntity>,
)

/** JSON preserves commas and punctuation in answer options. No delimiter-based splitting. */
class LearningConverters {
    @TypeConverter fun topicToString(value: LearningTopic): String = value.name

    @TypeConverter fun stringToTopic(value: String): LearningTopic = LearningTopic.valueOf(value)

    @TypeConverter fun difficultyToString(value: Difficulty): String = value.name

    @TypeConverter fun stringToDifficulty(value: String): Difficulty = Difficulty.valueOf(value)

    @TypeConverter fun optionsToJson(value: List<String>): String = Json.encodeToString(value)

    @TypeConverter fun jsonToOptions(value: String): List<String> = Json.decodeFromString(value)
}

fun QuestionEntity.asModel() =
    QuizQuestion(
        id,
        objectId,
        topic,
        difficulty,
        prompt,
        options,
        correctIndex,
        explanation,
        sourceUrl,
    )

fun CelestialObjectEntity.asModel() = CelestialObject(id, name, topic, summary, sourceUrl)

fun AttemptEntity.asModel() =
    PracticeAttempt(
        sessionId,
        topic,
        difficulty,
        completedAt,
        questionCount,
        correctCount,
        durationSeconds,
    )
