package au.edu.jcu.shiruichen.starlitatlas.expedition

import android.os.SystemClock
import androidx.compose.runtime.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.*

/** Records resumed Learn-graph time only; background time is never counted as active study. */
@HiltViewModel
class StudyTimerViewModel @Inject constructor(private val repository: ExpeditionRepository) :
    ViewModel() {
    suspend fun record(seconds: Long) {
        if (seconds > 0)
            try {
                repository.recordActive(seconds.coerceAtMost(60))
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                /* A failed time write must not interrupt the lesson. */
            }
    }
}

/**
 * Counts visible, resumed Learn-graph time. It does not infer attention or use background tracking.
 */
@Composable
fun StudyTimer(learning: Boolean, vm: StudyTimerViewModel = hiltViewModel()) {
    val owner = LocalLifecycleOwner.current
    LaunchedEffect(owner, learning) {
        if (learning)
            owner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                var last = SystemClock.elapsedRealtime()
                try {
                    while (true) {
                        delay(10000)
                        val now = SystemClock.elapsedRealtime()
                        val seconds = (now - last) / 1000
                        last += seconds * 1000
                        vm.record(seconds)
                    }
                } finally {
                    val seconds = (SystemClock.elapsedRealtime() - last) / 1000
                    withContext(NonCancellable) { runCatching { vm.record(seconds) } }
                }
            }
    }
}
