package au.edu.jcu.shiruichen.starlitatlas.ui.settings

import au.edu.jcu.shiruichen.starlitatlas.domain.model.Difficulty
import au.edu.jcu.shiruichen.starlitatlas.fake.FakeSettingsRepository
import au.edu.jcu.shiruichen.starlitatlas.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var viewModel: SettingsViewModel

    @Before
    fun setUp() {
        viewModel = SettingsViewModel(FakeSettingsRepository())
    }

    @Test
    fun `defaults are restrained - ambient music off and calm mode off`() {
        val settings = viewModel.settings.value
        assertFalse(settings.ambientMusic)
        assertFalse(settings.calmMode)
        assertEquals(Difficulty.MEDIUM, settings.difficulty)
    }

    @Test
    fun `turning on calm mode is reflected in settings`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.settings.collect { }
        }

        viewModel.setCalmMode(true)

        assertTrue(viewModel.settings.value.calmMode)
    }

    @Test
    fun `volume above range is clamped to one`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.settings.collect { }
        }

        viewModel.setVolume(1.7f)

        assertEquals(1f, viewModel.settings.value.volume, 0.0001f)
    }

    @Test
    fun `volume below range is clamped to zero`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.settings.collect { }
        }

        viewModel.setVolume(-3f)

        assertEquals(0f, viewModel.settings.value.volume, 0.0001f)
    }

    @Test
    fun `changing difficulty updates settings`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.settings.collect { }
        }

        viewModel.setDifficulty(Difficulty.HARD)

        assertEquals(Difficulty.HARD, viewModel.settings.value.difficulty)
    }
}
