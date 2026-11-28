package au.edu.jcu.shiruichen.starlitatlas.data.local

import au.edu.jcu.shiruichen.starlitatlas.domain.model.*
import kotlinx.serialization.Serializable

@Serializable
data class SeedContent(val objects: List<SeedObject>, val questions: List<SeedQuestion>) {
    fun validate() {
        require(objects.isNotEmpty() && questions.isNotEmpty())
        val ids = objects.map { it.id }
        require(ids.distinct().size == ids.size)
        require(questions.map { it.id }.distinct().size == questions.size)
        questions.forEach { q ->
            require(q.objectId in ids && q.options.size == 4 && q.options.distinct().size == 4)
            require(
                q.correctIndex in q.options.indices &&
                    q.explanation.isNotBlank() &&
                    q.sourceUrl.startsWith("https://")
            )
            require(objects.first { it.id == q.objectId }.topic == q.topic)
            LearningTopic.valueOf(q.topic)
            Difficulty.valueOf(q.difficulty)
        }
        LearningTopic.entries.forEach { topic ->
            Difficulty.entries.forEach { difficulty ->
                require(
                    questions.count {
                        it.topic == topic.name && it.difficulty == difficulty.name
                    } >= 4
                )
            }
        }
    }
}

@Serializable
data class SeedObject(
    val id: String,
    val name: String,
    val topic: String,
    val summary: String,
    val sourceUrl: String,
) {
    fun asEntity() =
        CelestialObjectEntity(id, name, LearningTopic.valueOf(topic), summary, sourceUrl)
}

@Serializable
data class SeedQuestion(
    val id: String,
    val objectId: String,
    val topic: String,
    val difficulty: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val sourceUrl: String,
) {
    fun asEntity() =
        QuestionEntity(
            id,
            objectId,
            LearningTopic.valueOf(topic),
            Difficulty.valueOf(difficulty),
            prompt,
            options,
            correctIndex,
            explanation,
            sourceUrl,
        )
}
