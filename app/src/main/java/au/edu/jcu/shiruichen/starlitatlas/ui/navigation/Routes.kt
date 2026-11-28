package au.edu.jcu.shiruichen.starlitatlas.ui.navigation

import kotlinx.serialization.Serializable

// Serializable destinations keep navigation arguments explicit. Quiz and result routes
// carry the values needed to restore a round without passing repository objects.

@Serializable data object HomeRoute

@Serializable data object LearnRoute

@Serializable data object StatsRoute

@Serializable data object SettingsRoute

@Serializable data object LearnGraphRoute

@Serializable data class QuizRoute(val topic: String, val difficulty: String)

@Serializable data class QuizResultRoute(val sessionId: String)

@Serializable data object IssRoute

@Serializable data object SkyRoute

@Serializable data object HomeGraphRoute

@Serializable data object PredictionRoute

@Serializable data object SettingsGraphRoute

@Serializable data object PrivacyRoute

@Serializable data object RecognitionRoute

@Serializable data object OrbitRoute

@Serializable data object InferenceRoute

@Serializable data object AreaRoute

@Serializable data object ApodRoute
