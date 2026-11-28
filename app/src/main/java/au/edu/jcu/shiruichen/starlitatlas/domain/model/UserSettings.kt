package au.edu.jcu.shiruichen.starlitatlas.domain.model

/** How demanding quiz questions and prediction challenges are. */
enum class Difficulty {
    EASY,
    MEDIUM,
    HARD,
}

/**
 * User preferences that shape the experience.
 *
 * Defaults are deliberately restrained: ambient music is off until the user turns it on, and calm
 * mode is one switch away for anyone who finds motion distracting.
 */
data class UserSettings(
    val calmMode: Boolean = false,
    val soundEffects: Boolean = true,
    val ambientMusic: Boolean = false,
    val volume: Float = 0.6f,
    val difficulty: Difficulty = Difficulty.MEDIUM,
)
