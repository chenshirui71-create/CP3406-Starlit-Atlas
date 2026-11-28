package au.edu.jcu.shiruichen.starlitatlas.ui.privacy

import au.edu.jcu.shiruichen.starlitatlas.data.repository.PrivacyRepository
import au.edu.jcu.shiruichen.starlitatlas.domain.model.*
import au.edu.jcu.shiruichen.starlitatlas.util.MainDispatcherRule
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class PrivacyViewModelTest {
    @get:Rule val main = MainDispatcherRule()

    @Test
    fun `counts describe stored rows without deleting on entry`() {
        val repository = FakePrivacy()
        val vm = PrivacyViewModel(repository)
        assertEquals(2, vm.state.value.counts.history.quizRounds)
        assertEquals(0, repository.deletions)
        assertTrue(vm.state.value.countsAvailable)
    }

    @Test
    fun `failed count load does not claim that zero records are stored`() {
        val repository =
            object : PrivacyRepository {
                override val counts = flow<StoredDataCounts> { error("Read error") }

                override suspend fun deleteLearningHistory() = Unit

                override suspend fun clearWeatherCache() = Unit
            }
        val vm = PrivacyViewModel(repository)
        assertNotNull(vm.state.value.error)
        assertFalse(vm.state.value.countsAvailable)
    }

    @Test
    fun `duplicate confirmation while deleting starts one operation`() = runTest {
        val repository = FakePrivacy().apply { gate = CompletableDeferred() }
        val vm = PrivacyViewModel(repository)
        vm.deleteHistory()
        vm.deleteHistory()
        assertEquals(1, repository.deletions)
        repository.gate!!.complete(Unit)
        assertTrue(vm.state.value.historyDeleted)
        vm.handledDeletion()
        assertFalse(vm.state.value.historyDeleted)
    }

    @Test
    fun `deletion failure is visible and can be retried`() = runTest {
        val repository = FakePrivacy().apply { fail = true }
        val vm = PrivacyViewModel(repository)
        vm.deleteHistory()
        assertNotNull(vm.state.value.error)
        assertFalse(vm.state.value.historyDeleted)
        repository.fail = false
        vm.deleteHistory()
        assertTrue(vm.state.value.historyDeleted)
    }

    @Test
    fun `weather clearing does not report a learning history reset`() = runTest {
        val repository = FakePrivacy()
        val vm = PrivacyViewModel(repository)
        vm.clearWeather()
        assertEquals(1, repository.clears)
        assertFalse(vm.state.value.historyDeleted)
        assertEquals(2, vm.state.value.counts.history.quizRounds)
    }

    private class FakePrivacy : PrivacyRepository {
        override val counts = MutableStateFlow(StoredDataCounts(HistoryCounts(2, 8, 1), 2))
        var deletions = 0
        var clears = 0
        var fail = false
        var gate: CompletableDeferred<Unit>? = null

        override suspend fun deleteLearningHistory() {
            deletions++
            gate?.await()
            if (fail) error("Disk error")
            counts.value = counts.value.copy(history = HistoryCounts())
        }

        override suspend fun clearWeatherCache() {
            clears++
            counts.value = counts.value.copy(weatherEntries = 0)
        }
    }
}
