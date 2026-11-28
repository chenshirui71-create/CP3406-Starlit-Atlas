package au.edu.jcu.shiruichen.starlitatlas.data

import au.edu.jcu.shiruichen.starlitatlas.data.local.*
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class SeedContentTest {
    @Test
    fun bundledQuestionBankHasValidReferencesAndAllDifficultyPools() {
        val source =
            requireNotNull(javaClass.classLoader?.getResourceAsStream("learning_content.json"))
        val seed = source.bufferedReader().use { Json.decodeFromString<SeedContent>(it.readText()) }
        seed.validate()
        assertEquals(24, seed.questions.size)
        assertEquals(8, seed.objects.size)
    }

    @Test
    fun optionsPreservePunctuationThroughRoomConverter() {
        val options =
            listOf("Earth, our home", "Venus: hot", "A \"quoted\" option", "Line one\nLine two")
        val converter = LearningConverters()
        assertEquals(options, converter.jsonToOptions(converter.optionsToJson(options)))
    }
}
