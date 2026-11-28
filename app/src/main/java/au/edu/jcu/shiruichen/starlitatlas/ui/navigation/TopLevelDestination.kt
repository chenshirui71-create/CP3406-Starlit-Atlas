package au.edu.jcu.shiruichen.starlitatlas.ui.navigation

/** Bespoke celestial instruments, with text labels retained for clear navigation. */
enum class TopLevelDestination(val route: Any, val label: String, val glyph: String) {
    HOME(HomeGraphRoute, "Home", "compass"),
    LEARN(LearnGraphRoute, "Learn", "chart"),
    STATS(StatsRoute, "Progress", "orbit"),
    SETTINGS(SettingsGraphRoute, "Settings", "instrument"),
}
