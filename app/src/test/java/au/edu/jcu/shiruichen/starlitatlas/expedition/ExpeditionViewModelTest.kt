package au.edu.jcu.shiruichen.starlitatlas.expedition

import androidx.lifecycle.SavedStateHandle
import au.edu.jcu.shiruichen.starlitatlas.data.repository.IssRepository
import au.edu.jcu.shiruichen.starlitatlas.domain.model.HistoryClearedException
import au.edu.jcu.shiruichen.starlitatlas.util.MainDispatcherRule
import io.mockk.*
import java.io.IOException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

/** Exercises user intents through a fake repository boundary, without Room or a live service. */
class ExpeditionViewModelTest {
    @get:Rule val main = MainDispatcherRule()

    private fun repository(): ExpeditionRepository =
        mockk<ExpeditionRepository>(relaxed = true).also {
            every { it.journal } returns flowOf(Journal())
            every { it.favorites } returns flowOf(emptyList())
            every { it.forecasts } returns flowOf(emptyList())
            every { it.presetForecasts } returns flowOf(emptyList())
            every { it.latestIss } returns MutableStateFlow(null)
            every { it.daily } returns MutableStateFlow(null)
            every { it.dailyImage } returns MutableStateFlow(null)
            coEvery { it.historyRevision() } returns 0L
        }

    private fun viewModel(
        repo: ExpeditionRepository,
        saved: SavedStateHandle = SavedStateHandle(),
    ): ExpeditionViewModel {
        val iss = mockk<IssRepository>(relaxed = true)
        every { iss.cachedPosition() } returns null
        return ExpeditionViewModel(repo, iss, saved)
    }

    @Test
    fun `opening explorer does not request online content`() {
        val repo = repository()
        val vm = viewModel(repo)
        assertNull(vm.selected.value)
        assertFalse(vm.busy.value)
        coVerify(exactly = 0) {
            repo.search(any())
            repo.loadApod()
            repo.orbitPositions(any())
        }
    }

    @Test
    fun `area selection rounds coordinates and survives recreation`() {
        val repo = repository()
        val saved = SavedStateHandle()
        val vm = viewModel(repo, saved)
        vm.select(Area("Singapore", 1.3521, 103.8198, "Asia/Singapore"))
        assertEquals(1.4, vm.selected.value!!.latitude, 0.000001)
        assertEquals(103.8, vm.selected.value!!.longitude, 0.000001)
        assertEquals(vm.selected.value, viewModel(repo, saved).selected.value)
        coVerify(exactly = 0) { repo.loadArea(any()) }
    }

    @Test
    fun `repeated search is single flight and cancellation restores controls`() = runTest {
        val repo = repository()
        val gate = CompletableDeferred<List<Area>>()
        coEvery { repo.search(any()) } coAnswers { gate.await() }
        val vm = viewModel(repo)
        vm.search("Singapore")
        vm.search("Brisbane")
        coVerify(exactly = 1) { repo.search(any()) }
        assertTrue(vm.busy.value)
        vm.cancelOperation()
        assertFalse(vm.busy.value)
        assertNull(vm.error.value)
        assertTrue(vm.places.value.isEmpty())
    }

    @Test
    fun `failed forecast retains previous data and permits retry`() = runTest {
        val repo = repository()
        val area = Area("Singapore", 1.3, 103.8, "Asia/Singapore")
        val expected = AreaForecast(area, "2026-11-28", 1L, 20, 10, null, null)
        coEvery { repo.loadArea(any()) } returns (expected to false)
        val vm = viewModel(repo)
        vm.select(area)
        vm.loadArea()
        coEvery { repo.loadArea(any()) } throws IOException("Offline")
        vm.loadArea()
        assertEquals(expected, vm.forecast.value)
        assertNotNull(vm.error.value)
        assertFalse(vm.busy.value)
        coEvery { repo.loadArea(any()) } returns (expected to true)
        vm.loadArea()
        assertTrue(vm.cached.value)
        assertNull(vm.error.value)
    }

    @Test
    fun `recognition locks first answer and restores round identity`() {
        val repo = repository()
        val saved = SavedStateHandle()
        val vm = viewModel(repo, saved)
        val id = vm.roundId
        vm.choose("orion", "orion")
        vm.choose("orion", "crux")
        assertEquals(listOf(RecognitionAnswer("orion", "orion")), vm.answers.value)
        val restored = viewModel(repo, saved)
        assertEquals(id, restored.roundId)
        assertEquals(vm.answers.value, restored.answers.value)
    }

    @Test
    fun `deleted history rejects stale completion without marking round done`() = runTest {
        val repo = repository()
        coEvery { repo.saveRecognition(any(), any(), any(), any()) } throws
            HistoryClearedException()
        val vm = viewModel(repo)
        patterns.forEach { vm.choose(it.id, it.id) }
        vm.finish()
        assertFalse(vm.completed.value)
        assertNotNull(vm.error.value)
        assertFalse(vm.busy.value)
        coVerify(exactly = 1) { repo.saveRecognition(any(), any(), any(), 0L) }
    }
}
