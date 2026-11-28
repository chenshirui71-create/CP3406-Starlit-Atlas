package au.edu.jcu.shiruichen.starlitatlas.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import au.edu.jcu.shiruichen.starlitatlas.audio.*
import au.edu.jcu.shiruichen.starlitatlas.ui.components.StarfieldBackground
import au.edu.jcu.shiruichen.starlitatlas.ui.navigation.AtlasNavigation
import au.edu.jcu.shiruichen.starlitatlas.ui.settings.SettingsViewModel
import au.edu.jcu.shiruichen.starlitatlas.ui.theme.StarlitAtlasTheme

/** Root composable: applies the theme, paints the sky and hosts navigation on top of it. */
@Composable
fun AtlasApp() {
    // Calm mode is read here so it can switch off motion for every screen at once.
    val settingsViewModel: SettingsViewModel = hiltViewModel()
    val settings by settingsViewModel.settings.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val audio = remember(context) { AtlasAudioEngine(context) }
    SideEffect { audio.update(settings) }
    DisposableEffect(audio, lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> audio.setResumed(true)
                Lifecycle.Event.ON_PAUSE,
                Lifecycle.Event.ON_STOP -> audio.setResumed(false)
                else -> Unit
            }
        }
        lifecycle.addObserver(observer)
        audio.setResumed(lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
        onDispose {
            lifecycle.removeObserver(observer)
            audio.close()
        }
    }
    CompositionLocalProvider(LocalAtlasAudio provides audio) {
        StarlitAtlasTheme(reduceMotion = settings.calmMode) {
            Box(modifier = Modifier.fillMaxSize()) {
                StarfieldBackground()
                AtlasNavigation()
            }
        }
    }
}
