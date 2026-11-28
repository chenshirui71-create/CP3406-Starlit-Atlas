package au.edu.jcu.shiruichen.starlitatlas.ui.prediction

import androidx.lifecycle.SavedStateHandle
import au.edu.jcu.shiruichen.starlitatlas.data.repository.PredictionRepository
import au.edu.jcu.shiruichen.starlitatlas.domain.model.*
import au.edu.jcu.shiruichen.starlitatlas.util.MainDispatcherRule
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class PredictionViewModelTest {
    @get:Rule val main = MainDispatcherRule()
    private val round =
        PredictionRound(
            "round-1",
            IssPosition(0.0, 0.0, 408.0, 1000),
            IssPosition(10.0, 20.0, 408.0, 1600),
            IssPosition(20.0, 40.0, 408.0, 2200),
        )

    @Test
    fun `challenge starts only after user action`() = runTest {
        val repository = FakeRepository()
        val vm = PredictionViewModel(repository, SavedStateHandle())
        assertEquals(0, repository.prepared)
        vm.start()
        assertEquals(round, vm.state.value.round)
    }

    @Test
    fun `submit needs a valid guess and locks saved result`() = runTest {
        val repository = FakeRepository()
        val vm = PredictionViewModel(repository, SavedStateHandle())
        vm.start()
        vm.submit()
        assertEquals(0, repository.saved)
        vm.choose(100.0, 0.0)
        assertNull(vm.state.value.guess)
        vm.choose(20.0, 40.0)
        vm.submit()
        vm.submit()
        assertEquals(1, repository.saved)
        assertEquals(100, vm.state.value.record?.score)
        vm.choose(0.0, 0.0)
        assertEquals(GeoGuess(20.0, 40.0), vm.state.value.guess)
    }

    @Test
    fun `rotation state restores the same round and saved record`() = runTest {
        val repository = FakeRepository()
        val saved = SavedStateHandle()
        val vm = PredictionViewModel(repository, saved)
        vm.start()
        vm.choose(20.0, 40.0)
        vm.submit()
        val restored = PredictionViewModel(repository, saved)
        assertEquals("round-1", restored.state.value.record?.sessionId)
        assertEquals(1, repository.prepared)
    }

    @Test
    fun `save failure retains guess for a retry`() = runTest {
        val repository = FakeRepository().apply { fail = true }
        val vm = PredictionViewModel(repository, SavedStateHandle())
        vm.start()
        vm.choose(20.0, 40.0)
        vm.submit()
        assertNotNull(vm.state.value.error)
        assertEquals(GeoGuess(20.0, 40.0), vm.state.value.guess)
        repository.fail = false
        vm.submit()
        assertNotNull(vm.state.value.record)
    }

    @Test
    fun `repeated taps while saving create only one submission`() = runTest {
        val repository = FakeRepository().apply { gate = CompletableDeferred() }
        val vm = PredictionViewModel(repository, SavedStateHandle())
        vm.start()
        vm.choose(20.0, 40.0)
        vm.submit()
        vm.submit()
        assertEquals(1, repository.saved)
        repository.gate!!.complete(Unit)
        assertFalse(vm.state.value.saving)
    }

    @Test
    fun `restored challenge from before deletion is discarded`() = runTest {
        val repository = FakeRepository()
        val saved = SavedStateHandle()
        val vm = PredictionViewModel(repository, saved)
        vm.start()
        vm.choose(20.0, 40.0)
        repository.revision = 1
        val restored = PredictionViewModel(repository, saved)
        assertNull(restored.state.value.round)
        assertNull(restored.state.value.guess)
        assertNotNull(restored.state.value.error)
        assertEquals(0, repository.saved)
    }

    private inner class FakeRepository : PredictionRepository {
        var prepared = 0
        var saved = 0
        var fail = false
        var revision = 0L

        override suspend fun currentHistoryRevision() = revision

        var gate: CompletableDeferred<Unit>? = null
        var record: PredictionAttempt? = null
        override val summary = MutableStateFlow(PredictionSummary())
        override val recent = MutableStateFlow<List<PredictionAttempt>>(emptyList())

        override suspend fun prepare(): PredictionRound {
            prepared++
            return round
        }

        override suspend fun find(id: String) = record

        override suspend fun save(round: PredictionRound, guess: GeoGuess): PredictionAttempt {
            saved++
            gate?.await()
            if (fail) throw IllegalStateException("Disk error")
            val error =
                PredictionScoring.errorKm(
                    guess,
                    GeoGuess(round.target.latitude, round.target.longitude),
                )
            return PredictionAttempt(
                    round.id,
                    1000,
                    round.current.timestampSeconds,
                    round.target.timestampSeconds,
                    round.current.latitude,
                    round.current.longitude,
                    guess.latitude,
                    guess.longitude,
                    round.target.latitude,
                    round.target.longitude,
                    error,
                    PredictionScoring.points(error),
                )
                .also { record = it }
        }
    }
}
