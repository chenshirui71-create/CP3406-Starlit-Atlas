package au.edu.jcu.shiruichen.starlitatlas.ui.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.navigation
import au.edu.jcu.shiruichen.starlitatlas.ui.privacy.PrivacyScreen
import au.edu.jcu.shiruichen.starlitatlas.ui.prediction.PredictionScreen
import au.edu.jcu.shiruichen.starlitatlas.ui.sky.SkyScreen
import au.edu.jcu.shiruichen.starlitatlas.ui.iss.IssScreen
import au.edu.jcu.shiruichen.starlitatlas.ui.quiz.QuizScreen
import au.edu.jcu.shiruichen.starlitatlas.ui.quiz.ResultScreen
import au.edu.jcu.shiruichen.starlitatlas.ui.home.HomeScreen
import au.edu.jcu.shiruichen.starlitatlas.ui.learn.LearnScreen
import au.edu.jcu.shiruichen.starlitatlas.ui.settings.SettingsScreen
import au.edu.jcu.shiruichen.starlitatlas.ui.stats.StatsScreen
import au.edu.jcu.shiruichen.starlitatlas.ui.theme.LocalReduceMotion

/**
 * App-wide navigation: an adaptive bar/rail around a type-safe [NavHost].
 * The scaffold switches between a bottom bar, a rail and a drawer based on window size.
 */
@Composable
fun AtlasNavigation() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val reduceMotion = LocalReduceMotion.current

    NavigationSuiteScaffold(
        containerColor = Color.Transparent,
        navigationSuiteItems = {
            TopLevelDestination.entries.forEach { destination ->
                item(
                    selected = currentDestination?.hierarchy
                        ?.any { it.hasRoute(destination.route::class) } == true,
                    onClick = {
                        navController.navigate(destination.route) {
                            // Keep one copy of each tab and restore its state when returning.
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Icon(destination.icon, contentDescription = null) },
                    label = { Text(destination.label) }
                )
            }
        }
    ) {
        NavHost(
            navController = navController,
            startDestination = HomeGraphRoute,
            enterTransition = {
                if (reduceMotion) EnterTransition.None else fadeIn(tween(350))
            },
            exitTransition = {
                if (reduceMotion) ExitTransition.None else fadeOut(tween(200))
            }
        ) {
            navigation<HomeGraphRoute>(startDestination = HomeRoute) {
                composable<HomeRoute> {
                    HomeScreen(
                        onSky = { navController.navigate(SkyRoute) { launchSingleTop = true } },
                        onIss = { navController.navigate(IssRoute) { launchSingleTop = true } },
                        onLearn = {
                            navController.navigate(LearnGraphRoute) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
                composable<SkyRoute> { SkyScreen(onBack = { navController.popBackStack() }) }
            }
            navigation<LearnGraphRoute>(startDestination = LearnRoute) {
                composable<LearnRoute> {
                    LearnScreen(
                        onIss = { navController.navigate(IssRoute) { launchSingleTop = true } },
                        onStart = { topic, difficulty ->
                            navController.navigate(QuizRoute(topic.name, difficulty.name))
                        }
                    )
                }
                composable<IssRoute> { IssScreen(onBack = { navController.popBackStack() },
                    onPrediction = { navController.navigate(PredictionRoute) { launchSingleTop = true } }) }
                composable<PredictionRoute> { PredictionScreen(onBack = { navController.popBackStack() }) }
                composable<QuizRoute> {
                    QuizScreen(onBack = { navController.popBackStack() }, onCompleted = { id ->
                        navController.navigate(QuizResultRoute(id)) { popUpTo<QuizRoute> { inclusive = true } }
                    })
                }
                composable<QuizResultRoute> { ResultScreen(onDone = { navController.popBackStack() }) }
            }
            composable<StatsRoute> { StatsScreen() }
            navigation<SettingsGraphRoute>(startDestination = SettingsRoute) {
                composable<SettingsRoute> {
                    SettingsScreen(onPrivacy = { navController.navigate(PrivacyRoute) { launchSingleTop = true } })
                }
                composable<PrivacyRoute> {
                    PrivacyScreen(onBack = { navController.popBackStack() }, onHistoryDeleted = {
                        // Drop saved tab stacks and active drafts after a confirmed deletion.
                        navController.clearBackStack<LearnGraphRoute>()
                        navController.clearBackStack<HomeGraphRoute>()
                        navController.clearBackStack<StatsRoute>()
                        navController.clearBackStack<SettingsGraphRoute>()
                        navController.navigate(HomeGraphRoute) {
                            popUpTo(navController.graph.id) { inclusive = true }
                            launchSingleTop = true
                        }
                    })
                }
            }
        }
    }
}
