package au.edu.jcu.shiruichen.starlitatlas.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import au.edu.jcu.shiruichen.starlitatlas.data.local.DataStoreSettingsRepository
import au.edu.jcu.shiruichen.starlitatlas.domain.model.Difficulty
import au.edu.jcu.shiruichen.starlitatlas.domain.model.UserSettings
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** Runs the real repository against a real DataStore file in a temporary folder. */
class DataStoreSettingsRepositoryTest {

    @get:Rule val temporaryFolder = TemporaryFolder()

    @Test
    fun `an empty store returns the default settings`() = runTest {
        val dataStore =
            PreferenceDataStoreFactory.create(scope = backgroundScope) {
                temporaryFolder.newFile("empty.preferences_pb")
            }
        val repository = DataStoreSettingsRepository(dataStore)

        assertEquals(UserSettings(), repository.settings.first())
    }

    @Test
    fun `saved values are read back`() = runTest {
        val dataStore =
            PreferenceDataStoreFactory.create(scope = backgroundScope) {
                temporaryFolder.newFile("saved.preferences_pb")
            }
        val repository = DataStoreSettingsRepository(dataStore)

        repository.setCalmMode(true)
        repository.setSoundEffects(false)
        repository.setAmbientMusic(true)
        repository.setVolume(0.25f)
        repository.setDifficulty(Difficulty.EASY)

        val expected =
            UserSettings(
                calmMode = true,
                soundEffects = false,
                ambientMusic = true,
                volume = 0.25f,
                difficulty = Difficulty.EASY,
            )
        assertEquals(expected, repository.settings.first())
    }

    @Test
    fun `an unrecognised stored difficulty falls back to medium`() = runTest {
        val dataStore =
            PreferenceDataStoreFactory.create(scope = backgroundScope) {
                temporaryFolder.newFile("corrupt.preferences_pb")
            }
        dataStore.edit { it[stringPreferencesKey("difficulty")] = "IMPOSSIBLE" }
        val repository = DataStoreSettingsRepository(dataStore)

        assertEquals(Difficulty.MEDIUM, repository.settings.first().difficulty)
    }
}
