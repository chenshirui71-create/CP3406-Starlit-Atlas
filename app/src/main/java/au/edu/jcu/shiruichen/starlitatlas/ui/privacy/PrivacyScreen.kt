package au.edu.jcu.shiruichen.starlitatlas.ui.privacy

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import au.edu.jcu.shiruichen.starlitatlas.ui.components.AtlasButton
import au.edu.jcu.shiruichen.starlitatlas.ui.components.AtlasHeader
import au.edu.jcu.shiruichen.starlitatlas.ui.components.ParchmentCard
import au.edu.jcu.shiruichen.starlitatlas.ui.components.StudyPage

@Composable
fun PrivacyScreen(
    onBack: () -> Unit,
    onHistoryDeleted: () -> Unit,
    viewModel: PrivacyViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var settingsError by remember { mutableStateOf(false) }
    LaunchedEffect(state.historyDeleted) {
        if (state.historyDeleted) {
            viewModel.handledDeletion()
            onHistoryDeleted()
        }
    }
    BackHandler(enabled = state.deleting) {}
    PrivacyContent(
        state,
        viewModel::retry,
        viewModel::deleteHistory,
        viewModel::clearWeather,
        onBack,
        {
            settingsError =
                runCatching {
                        context.startActivity(
                            Intent(
                                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                    Uri.parse("package:${context.packageName}"),
                                )
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    }
                    .isFailure
        },
        settingsError,
        extra = { au.edu.jcu.shiruichen.starlitatlas.expedition.AdditionalPrivacyPanel() },
    )
}

@Composable
fun PrivacyContent(
    state: PrivacyUiState,
    onRetry: () -> Unit,
    onDeleteHistory: () -> Unit,
    onClearWeather: () -> Unit,
    onBack: () -> Unit,
    onAppSettings: () -> Unit,
    settingsError: Boolean = false,
    extra: @Composable () -> Unit = {},
) {
    var confirm by rememberSaveable { mutableStateOf(false) }
    var showNetwork by rememberSaveable { mutableStateOf(false) }
    val enabled = !state.loading && !state.deleting
    StudyPage {
        TextButton(onClick = onBack, enabled = !state.deleting) { Text("Back") }
        AtlasHeader(
            "Privacy & data",
            "IV-A",
            "Your learning stays on this device. Online activities are optional.",
            "instrument",
        )
        if (state.loading || state.deleting) CircularProgressIndicator()
        state.error?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
            TextButton(onClick = onRetry, enabled = !state.deleting) { Text("Retry data check") }
        }
        state.message?.let { Text(it) }
        if (!state.loading && state.countsAvailable) {
            ParchmentCard(title = "Your saved activity") {
                Text(
                    "${state.counts.history.quizRounds} quiz rounds • ${state.counts.history.answers} saved answers"
                )
                Text(
                    "${state.counts.history.predictions} ISS challenges • ${state.counts.weatherEntries} weather cache entries"
                )
            }
        }
        OutlinedButton(
            onClick = { showNetwork = !showNetwork },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(if (showNetwork) "Hide network details" else "What is sent online?")
        }
        if (showNetwork) {
            Text("Offline guide, quizzes and progress: no network request.")
            Text(
                "ISS feed and challenge: satellite ID, sample timestamps and units go to api.wheretheiss.at. Your guesses and scores are not uploaded."
            )
            Text(
                "Sky forecast: the chosen Singapore or Brisbane city-area coordinates, time zone and requested forecast fields go to api.open-meteo.com. Optional device areas are rounded before use; see the additional disclosure below."
            )
            Text(
                "Online providers receive your IP address and standard request details. These are feature disclosures, not a log of every request. Clearing local data does not erase provider logs."
            )
        }
        Text(
            "Location access is optional in the observing-area screen. No precise or background permission is requested."
        )
        OutlinedButton(onClick = onAppSettings, enabled = !state.deleting) {
            Text("Review Android app settings")
        }
        if (settingsError) Text("Android app settings could not be opened on this device.")
        AtlasButton(
            onClick = { confirm = true },
            enabled = enabled,
            danger = true,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Delete learning history")
        }
        Text(
            "Removes saved quiz rounds, answers, ISS results, visual recognition rounds, derived badges and daily statistics. Ends unfinished rounds. Keeps the bundled guide, questions, preferences, APOD favourites and weather cache.",
            style = MaterialTheme.typography.bodySmall,
        )
        OutlinedButton(
            onClick = onClearWeather,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Clear weather cache")
        }
        Text(
            "Removes preset-city forecasts. Searched-area forecasts have a separate clear button below. It does not reset quiz or ISS results. A new explicit forecast load may save another cache entry.",
            style = MaterialTheme.typography.bodySmall,
        )
        extra()
    }
    if (confirm)
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text("Delete saved learning history?") },
            text = {
                Text(
                    "This cannot be undone. Quiz answers, ISS results, visual rounds, badges and daily statistics will be deleted, unfinished rounds will end, and you will return Home. The guide, favourites and your settings remain."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirm = false
                        onDeleteHistory()
                    }
                ) {
                    Text("Delete history")
                }
            },
            dismissButton = { TextButton(onClick = { confirm = false }) { Text("Cancel") } },
        )
}
