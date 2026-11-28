package au.edu.jcu.shiruichen.starlitatlas.ui.sky

import androidx.lifecycle.SavedStateHandle
import au.edu.jcu.shiruichen.starlitatlas.data.repository.SkyRepository
import au.edu.jcu.shiruichen.starlitatlas.domain.model.SkyCity
import au.edu.jcu.shiruichen.starlitatlas.domain.model.SkyLoad
import au.edu.jcu.shiruichen.starlitatlas.fake.SkyFixtures
import au.edu.jcu.shiruichen.starlitatlas.util.MainDispatcherRule
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class SkyViewModelTest {
    @get:Rule val main = MainDispatcherRule()

    @Test
    fun `opening and changing city do not connect without action`() {
        val repository = FakeSkyRepository()
        val vm = SkyViewModel(repository, SavedStateHandle())
        vm.selectCity(SkyCity.BRISBANE)
        assertEquals(0, repository.calls)
        assertNull(vm.state.value.result)
    }

    @Test
    fun `changing cities cancels pending request and cannot show old city result`() = runTest {
        val repository = FakeSkyRepository().apply { gate = CompletableDeferred() }
        val vm = SkyViewModel(repository, SavedStateHandle())
        vm.load()
        vm.selectCity(SkyCity.BRISBANE)
        repository.gate!!.complete(Unit)
        assertEquals(SkyCity.BRISBANE, vm.state.value.city)
        assertNull(vm.state.value.result)
        assertFalse(vm.state.value.loading)
    }

    @Test
    fun `clear removes displayed forecast and reports success`() = runTest {
        val repository = FakeSkyRepository()
        val vm = SkyViewModel(repository, SavedStateHandle())
        vm.load()
        assertNotNull(vm.state.value.result)
        vm.clearCache()
        assertTrue(repository.cleared)
        assertNull(vm.state.value.result)
        assertNotNull(vm.state.value.message)
    }

    private class FakeSkyRepository : SkyRepository {
        var calls = 0
        var cleared = false
        var gate: CompletableDeferred<Unit>? = null

        override suspend fun load(city: SkyCity): SkyLoad {
            calls++
            gate?.await()
            return SkyLoad(SkyFixtures.response(city).asModel(city, SkyFixtures.now), false, false)
        }

        override suspend fun clearCache() {
            cleared = true
        }
    }
}
