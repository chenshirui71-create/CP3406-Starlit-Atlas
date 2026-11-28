package au.edu.jcu.shiruichen.starlitatlas.ui.iss

import androidx.lifecycle.SavedStateHandle
import au.edu.jcu.shiruichen.starlitatlas.data.repository.IssRepository
import au.edu.jcu.shiruichen.starlitatlas.domain.model.IssPosition
import au.edu.jcu.shiruichen.starlitatlas.domain.model.LatitudeRegion
import au.edu.jcu.shiruichen.starlitatlas.util.MainDispatcherRule
import java.io.IOException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class IssViewModelTest {
    @get:Rule val main = MainDispatcherRule()

    @Test
    fun `opening lab does not start network requests`() {
        val repository = FakeIssRepository()
        val vm = IssViewModel(repository, SavedStateHandle())
        assertEquals(0, repository.requests)
        assertNull(vm.state.value.position)
    }

    @Test
    fun `failed refresh keeps last sample and shows recoverable error`() = runTest {
        val repository = FakeIssRepository()
        val vm = IssViewModel(repository, SavedStateHandle())
        vm.refresh()
        val old = vm.state.value.position
        repository.error = IOException("Offline")
        vm.refresh()
        assertEquals(old, vm.state.value.position)
        assertNotNull(vm.state.value.error)
        assertFalse(vm.state.value.loading)
    }

    @Test
    fun `challenge locks first choice and restores it for the same snapshot`() = runTest {
        val repository = FakeIssRepository()
        val saved = SavedStateHandle()
        val vm = IssViewModel(repository, saved)
        vm.refresh()
        vm.choose(LatitudeRegion.SOUTH)
        vm.choose(LatitudeRegion.NORTH)
        assertEquals(LatitudeRegion.SOUTH, vm.state.value.choice)
        vm.refresh()
        assertEquals(LatitudeRegion.SOUTH, vm.state.value.choice)
        assertEquals(LatitudeRegion.SOUTH, IssViewModel(repository, saved).state.value.choice)
    }

    @Test
    fun `new snapshot resets challenge`() = runTest {
        val repository = FakeIssRepository()
        val vm = IssViewModel(repository, SavedStateHandle())
        vm.refresh()
        vm.choose(LatitudeRegion.SOUTH)
        repository.next = IssPosition(25.0, 20.0, 400.0, 101)
        vm.refresh()
        assertNull(vm.state.value.choice)
    }

    @Test
    fun `repeated refresh taps do not launch concurrent calls`() = runTest {
        val repository = FakeIssRepository().apply { gate = CompletableDeferred() }
        val vm = IssViewModel(repository, SavedStateHandle())
        vm.refresh()
        vm.refresh()
        assertEquals(1, repository.requests)
        assertTrue(vm.state.value.loading)
        repository.gate!!.complete(Unit)
        assertFalse(vm.state.value.loading)
    }

    private class FakeIssRepository : IssRepository {
        var requests = 0
        var next = IssPosition(-24.5, 17.6, 408.0, 100)
        var cache: IssPosition? = null
        var error: Exception? = null
        var gate: CompletableDeferred<Unit>? = null

        override fun cachedPosition() = cache

        override suspend fun fetchPosition(): IssPosition {
            requests++
            gate?.await()
            error?.let { throw it }
            cache = next
            return next
        }
    }
}
