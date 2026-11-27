package au.edu.jcu.shiruichen.starlitatlas.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

/** The four destinations shown in the bottom bar (phones) or navigation rail (large screens). */
enum class TopLevelDestination(
    val route: Any,
    val label: String,
    val icon: ImageVector
) {
    HOME(HomeGraphRoute, "Home", Icons.Filled.Home),
    LEARN(LearnGraphRoute, "Learn", Icons.Filled.School),
    STATS(StatsRoute, "Progress", Icons.Filled.Insights),
    SETTINGS(SettingsGraphRoute, "Settings", Icons.Filled.Settings)
}
