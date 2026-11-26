package au.edu.jcu.shiruichen.starlitatlas.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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

    StarlitAtlasTheme(reduceMotion = settings.calmMode) {
        Box(modifier = Modifier.fillMaxSize()) {
            StarfieldBackground()
            AtlasNavigation()
        }
    }
}
