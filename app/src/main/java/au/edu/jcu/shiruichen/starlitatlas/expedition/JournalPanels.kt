package au.edu.jcu.shiruichen.starlitatlas.expedition

import android.Manifest
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.*
import androidx.lifecycle.compose.*
import au.edu.jcu.shiruichen.starlitatlas.ui.components.*
import au.edu.jcu.shiruichen.starlitatlas.ui.theme.*
import java.time.*
import java.util.Locale

val badgeNames =
    linkedMapOf(
        "first_quiz" to "First discovery",
        "pattern_explorer" to "Pattern explorer",
        "orbit_navigator" to "Orbit navigator",
        "ten_questions" to "Ten small steps",
        "three_days" to "Three-day explorer",
    )
val badgeRules =
    mapOf(
        "first_quiz" to "Complete one concept quiz",
        "pattern_explorer" to "Complete one visual recognition round",
        "orbit_navigator" to "Complete one ISS prediction challenge",
        "ten_questions" to "Answer ten questions across completed activities",
        "three_days" to "Complete an activity on three consecutive local dates",
    )

@Composable
fun ExtendedProgressPanel(vm: ExpeditionViewModel = hiltViewModel()) {
    val journal by vm.journal.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    var expanded by rememberSaveable { mutableStateOf(false) }
    val owner = LocalLifecycleOwner.current
    var today by remember { mutableStateOf(LocalDate.now()) }
    LaunchedEffect(owner) {
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                today = LocalDate.now()
                kotlinx.coroutines.delay(30000)
            }
        }
    }
    val dates =
        journal.days.mapNotNull { runCatching { LocalDate.parse(it.date) }.getOrNull() }.toSet()
    val streak = activeStreak(dates, today)
    AtlasPanel {
        Text(
            "Your explorer journal",
            style = MaterialTheme.typography.titleLarge,
            color = AtlasGold,
        )
        AtlasPair(
            first = { m ->
                Column(m) {
                    AtlasGlyph("moon", Modifier.size(30.dp))
                    Text(
                        "$streak ${if(streak==1)"day" else "days"}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = AtlasGold,
                    )
                    Text("Current learning streak")
                }
            },
            second = { m ->
                Column(m) {
                    AtlasGlyph("compass", Modifier.size(30.dp))
                    Text(
                        "${journal.badges.size} / ${badgeNames.size}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = AtlasGold,
                    )
                    Text("Badges unlocked")
                }
            },
            minimumPairWidth = 280.dp,
        )
        Text(
            "Foreground learning time: ${journal.activeSeconds/60}m ${journal.activeSeconds%60}s",
            style = MaterialTheme.typography.titleMedium,
            color = AtlasMint,
        )
        OutlinedButton(onClick = { expanded = !expanded }) {
            Text(if (expanded) "Hide milestones" else "View badges and star patterns")
        }
        if (expanded) {
            Text(
                "Completed activities count by your device's local date. A streak can include yesterday when today has no activity. Taking a break never removes earned badges.",
                style = MaterialTheme.typography.bodySmall,
            )
            Text(
                "Counts time while a Learn activity is visible and resumed, saved in short intervals. This is not a measurement of attention; a sudden process exit may lose the last interval.",
                style = MaterialTheme.typography.bodySmall,
            )
            badgeNames.forEach { (id, name) ->
                val earned = journal.badges.firstOrNull { it.id == id }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AtlasGlyph(
                        if (earned != null) "compass" else "moon",
                        Modifier.size(30.dp),
                        if (earned != null) AtlasGold else AtlasGoldMuted,
                    )
                    Column(Modifier.weight(1f)) {
                        Text(
                            "$name · ${if(earned==null)"Not yet" else "Unlocked"}",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(badgeRules.getValue(id), style = MaterialTheme.typography.bodySmall)
                        earned?.let {
                            Text(
                                Instant.ofEpochMilli(it.unlockedAt)
                                    .atZone(ZoneId.systemDefault())
                                    .toLocalDate()
                                    .toString(),
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }
                }
            }
            Text(
                "Star-pattern practice",
                style = MaterialTheme.typography.titleLarge,
                color = AtlasGold,
            )
            val answers = journal.recognition.flatMap { vm.decodeAnswers(it.answers) }
            patterns.forEach { p ->
                val records = answers.filter { it.pattern == p.id }
                val correct = records.count { it.pattern == it.selected }
                val accuracy = if (records.isEmpty()) null else correct * 100 / records.size
                Text(
                    "${p.name} · ${if(accuracy==null)"No practice yet" else "$correct / ${records.size} correct ($accuracy%)"}"
                )
                LinearProgressIndicator(
                    progress = { ((accuracy ?: 0) / 100f) },
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    if (records.size >= 3 && (accuracy ?: 0) >= 80)
                        "Familiar in these practice rounds"
                    else "Keep exploring",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Text(
                "Familiar means at least three attempts and 80% historical recognition accuracy in these simplified drawings. It is not proof of real-sky mastery.",
                style = MaterialTheme.typography.bodySmall,
            )
            Text(
                "Recent active dates",
                style = MaterialTheme.typography.titleLarge,
                color = AtlasGold,
            )
            journal.days.takeLast(7).reversed().forEach {
                Text(
                    "${it.date} · ${it.questions} questions · ${it.seconds}s recorded quiz/pattern session time"
                )
            }
            Text(
                "Session time includes pauses. ISS prediction duration is not measured; these totals are not active study time.",
                style = MaterialTheme.typography.bodySmall,
            )
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    }
}

@Composable
fun HomeSummaryPanel(
    onApod: () -> Unit,
    onSky: () -> Unit,
    vm: ExpeditionViewModel = hiltViewModel(),
) {
    val forecasts by vm.forecasts.collectAsStateWithLifecycle()
    val presets by vm.presets.collectAsStateWithLifecycle()
    val snapshot by vm.snapshot.collectAsStateWithLifecycle()
    val busy by vm.busy.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    val daily by vm.daily.collectAsStateWithLifecycle()
    val dailyImage by vm.dailyImage.collectAsStateWithLifecycle()
    val owner = LocalLifecycleOwner.current
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(owner) {
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            vm.refreshSnapshot()
            while (true) {
                now = System.currentTimeMillis()
                kotlinx.coroutines.delay(30000)
            }
        }
    }
    val saved =
        (forecasts +
                presets.map {
                    AreaForecast(
                        Area(it.city.label, it.city.latitude, it.city.longitude, it.city.zone),
                        it.planningDate,
                        it.fetchedAtMillis,
                        it.averageCloud,
                        it.maximumRain,
                        it.sunsetSeconds,
                        it.sunriseSeconds,
                    )
                })
            .filter { it.tonight(now) && now - it.fetched in 0..86400000L }
            .maxByOrNull { it.fetched }
    AtlasPanel {
        Text("Tonight at a glance", style = MaterialTheme.typography.titleLarge, color = AtlasGold)
        if (saved == null)
            Text(
                "No forecast loaded for tonight. Update the summary for Singapore, or choose another area in Tonight's sky."
            )
        else {
            Text("${saved.area.name} · ${saved.date}")
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                AtlasGauge(saved.score, Modifier.size(62.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        saved.score?.let { "Planning score $it / 100" }
                            ?: "Planning score unavailable",
                        color = AtlasGold,
                    )
                    Text(
                        "Cloud ${saved.cloud?.let{"$it%"}?:"—"} · Rain ${saved.rain?.let{"$it%"}?:"—"}"
                    )
                }
            }
            Text(
                "Simple weather-based learning rule; not a validated visibility or safety score. Open Tonight's sky for the formula and limits.",
                style = MaterialTheme.typography.bodySmall,
            )
            Text(
                "Saved at ${Instant.ofEpochMilli(saved.fetched)}${if(now-saved.fetched>=900000)" · older than 15 minutes" else ""}",
                style = MaterialTheme.typography.bodySmall,
            )
        }
        AtlasRule()
        Text("ISS snapshot", style = MaterialTheme.typography.titleMedium, color = AtlasGold)
        snapshot?.let {
            Text(
                String.format(
                    Locale.ENGLISH,
                    "%.2f° latitude · %.2f° longitude",
                    it.latitude,
                    it.longitude,
                )
            )
            Text(
                "At ${Instant.ofEpochSecond(it.timestampSeconds)} · provider-computed, not a sighting forecast",
                style = MaterialTheme.typography.bodySmall,
            )
        } ?: Text("No station snapshot loaded in this session.")
        OutlinedButton(onClick = onSky) { Text("Plan tonight") }
        AtlasButton(vm::summary, enabled = !busy) {
            Text(if (busy) "Updating…" else "Update sky & ISS summary")
        }
        Text(
            "This button connects to Open-Meteo (Singapore area) and wheretheiss.at. No background polling or learner records are sent.",
            style = MaterialTheme.typography.bodySmall,
        )
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    }
    AtlasPanel {
        Text(
            "A picture, a new question",
            style = MaterialTheme.typography.titleLarge,
            color = AtlasGold,
        )
        if (dailyImage != null)
            androidx.compose.foundation.Image(
                dailyImage!!.asImageBitmap(),
                contentDescription = daily?.title?.let(::apodPlain) ?: "Loaded NASA APOD image",
                modifier = Modifier.fillMaxWidth().height(160.dp),
            )
        daily?.let {
            Text(apodPlain(it.title))
            Text("NASA APOD · ${it.date}", style = MaterialTheme.typography.labelSmall)
        } ?: Text("Open NASA's daily astronomy story and build your own local collection.")
        AtlasButton(onApod) { Text("Explore daily astronomy picture") }
    }
}

@Composable
fun AdditionalPrivacyPanel(vm: ExpeditionViewModel = hiltViewModel()) {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    var allowed by remember { mutableStateOf(false) }
    var confirm by rememberSaveable { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val operationError by vm.error.collectAsStateWithLifecycle()
    val favorites by vm.favorites.collectAsStateWithLifecycle()
    val journal by vm.journal.collectAsStateWithLifecycle()
    val forecasts by vm.forecasts.collectAsStateWithLifecycle()
    LaunchedEffect(owner) {
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            allowed =
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                ) == PackageManager.PERMISSION_GRANTED
        }
    }
    AtlasPanel {
        Text(
            "Additional local data",
            style = MaterialTheme.typography.titleLarge,
            color = AtlasGold,
        )
        Text(
            "${journal.recognition.size} pattern rounds · ${journal.badges.size} earned badges · ${journal.days.size} active dates"
        )
        Text("${favorites.size} APOD favourites · ${forecasts.size} searched-area forecast entries")
        Text(
            "Approximate location permission: ${if(allowed)"Allowed" else "Not allowed"}. Requested only when you choose Use approximate location. No precise or background permission is requested."
        )
        OutlinedButton(
            onClick = {
                error =
                    runCatching {
                            context.startActivity(
                                Intent(
                                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                    Uri.parse("package:${context.packageName}"),
                                )
                            )
                        }
                        .exceptionOrNull()
                        ?.let { "Could not open Android settings." }
            }
        ) {
            Text("Manage or revoke location permission")
        }
        Text(
            "Revoking permission stops future location access. It does not delete a previously selected coarse area or weather cache. Use cache clearing or full reset for stored data.",
            style = MaterialTheme.typography.bodySmall,
        )
        Text(
            "City search sends the typed name to Open-Meteo Geocoding/GeoNames. Forecast loading sends rounded area coordinates. APOD sends a NASA API key; optional image/video opening contacts the named media host. All providers receive IP/request metadata. No guesses, badges or favourites are uploaded."
        )
        OutlinedButton(onClick = vm::clearAreaCache) { Text("Clear additional weather cache") }
        AtlasButton({ confirm = true }, danger = true) { Text("Reset all local app data") }
        Text(
            "Full reset uses Android's app-data reset: removes all learning records, favourites, cached forecasts, preferences and saved navigation state. It closes the app; reopen it to start again. Bundled content stays installed. Provider logs are not erased.",
            style = MaterialTheme.typography.bodySmall,
        )
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        operationError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    }
    if (confirm)
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text("Reset everything on this device?") },
            text = {
                Text(
                    "All local records, favourites, settings and cached data will be removed. The app will close. This cannot be undone. You can manage location permission separately in Android settings."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirm = false
                        try {
                            val manager =
                                context.getSystemService(Context.ACTIVITY_SERVICE)
                                    as ActivityManager
                            if (!manager.clearApplicationUserData())
                                error =
                                    "Android could not reset app data. Use Android settings → Storage → Clear data."
                        } catch (_: Exception) {
                            error =
                                "Reset unavailable. Use Android settings → Storage → Clear data."
                        }
                    }
                ) {
                    Text("Reset all data")
                }
            },
            dismissButton = { TextButton(onClick = { confirm = false }) { Text("Cancel") } },
        )
}
