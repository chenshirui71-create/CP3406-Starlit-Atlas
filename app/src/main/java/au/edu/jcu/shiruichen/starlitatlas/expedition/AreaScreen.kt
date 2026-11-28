package au.edu.jcu.shiruichen.starlitatlas.expedition

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.SystemClock
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import androidx.core.os.CancellationSignal
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import au.edu.jcu.shiruichen.starlitatlas.domain.MoonPhase
import au.edu.jcu.shiruichen.starlitatlas.ui.components.*
import au.edu.jcu.shiruichen.starlitatlas.ui.theme.*
import java.time.*
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.*

suspend fun coarseArea(context: Context): Area =
    withContext(Dispatchers.Main) {
        withTimeout(20000L) {
            suspendCancellableCoroutine { continuation ->
                val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
                val signal = CancellationSignal()
                continuation.invokeOnCancellation { signal.cancel() }
                try {
                    require(
                        ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.ACCESS_COARSE_LOCATION,
                        ) == PackageManager.PERMISSION_GRANTED
                    )
                    LocationManagerCompat.getCurrentLocation(
                        manager,
                        LocationManager.NETWORK_PROVIDER,
                        signal,
                        ContextCompat.getMainExecutor(context),
                    ) { location ->
                        if (continuation.isActive) {
                            if (
                                location == null ||
                                    SystemClock.elapsedRealtimeNanos() -
                                        location.elapsedRealtimeNanos > 120000000000L
                            )
                                continuation.resumeWithException(
                                    IllegalStateException("Approximate location unavailable")
                                )
                            else
                                continuation.resume(
                                    Area(
                                            "Approximate device area",
                                            location.latitude,
                                            location.longitude,
                                        )
                                        .blurred()
                                )
                        }
                    }
                } catch (e: Exception) {
                    if (continuation.isActive) continuation.resumeWithException(e)
                }
            }
        }
    }

@Composable
fun AreaScreen(onBack: () -> Unit, vm: ExpeditionViewModel = hiltViewModel()) {
    val places by vm.places.collectAsStateWithLifecycle()
    val area by vm.selected.collectAsStateWithLifecycle()
    val forecast by vm.forecast.collectAsStateWithLifecycle()
    val cached by vm.cached.collectAsStateWithLifecycle()
    val busy by vm.busy.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }
    var locating by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    fun locate() {
        if (locating || busy) return
        locating = true
        message = null
        scope.launch {
            try {
                vm.select(coarseArea(context))
                message =
                    "Area rounded to 0.1°. Review it, then press Load. No forecast request has been sent yet."
            } catch (e: CancellationException) {
                if (e is TimeoutCancellationException)
                    message = "Location timed out. You can search for a city instead."
                else throw e
            } catch (_: Exception) {
                message =
                    "Approximate location unavailable. Turn on device location or search for a city."
            } finally {
                locating = false
            }
        }
    }
    val permission =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { allowed ->
            if (allowed) locate()
            else
                message =
                    "Location declined. City search and all offline learning remain available. You can change permission in Android app settings."
        }
    StudyPage {
        TextButton(onClick = onBack) { Text("Back to tonight's sky") }
        AtlasHeader(
            "Choose your observing area",
            "I-B",
            "A city search or one optional approximate fix.",
            "compass",
        )
        Text(
            "Search sends your typed city name to Open-Meteo Geocoding. Location is optional: only approximate foreground access is requested, rounded to 0.1° before storage or weather requests. No movement history is kept."
        )
        OutlinedTextField(
            value = query,
            onValueChange = { query = it.take(80) },
            label = { Text("City name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        AtlasButton(
            { vm.search(query) },
            enabled = !busy && !locating && query.trim().length >= 2,
        ) {
            Text("Search cities")
        }
        places.forEach { place ->
            OutlinedButton(
                onClick = { vm.select(place) },
                enabled = !busy && !locating,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(place.name)
            }
        }
        OutlinedButton(
            onClick = {
                if (
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_COARSE_LOCATION,
                    ) == PackageManager.PERMISSION_GRANTED
                )
                    locate()
                else permission.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
            },
            enabled = !busy && !locating,
        ) {
            Text(if (locating) "Finding approximate area…" else "Use approximate location")
        }
        message?.let { Text(it) }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        if (busy || locating) CircularProgressIndicator()
        area?.let { selection ->
            AtlasPanel {
                Text(selection.name, style = MaterialTheme.typography.titleLarge, color = AtlasGold)
                Text(
                    String.format(
                        Locale.ENGLISH,
                        "Area centre: %.1f°, %.1f°",
                        selection.latitude,
                        selection.longitude,
                    )
                )
                Text(
                    "This is a coarse area, not your exact observing spot. Pressing Load sends these coordinates and forecast fields to Open-Meteo. IP/request metadata is also visible to providers."
                )
                AtlasButton(vm::loadArea, enabled = !busy && !locating) {
                    Text("Load selected area's sky")
                }
            }
        }
        forecast?.let { data ->
            val now = System.currentTimeMillis()
            if (!data.tonight(now)) Text("This saved night has ended. Load a forecast for tonight.")
            else {
                AtlasPanel {
                    Text(
                        "${data.area.name} · ${data.date}",
                        style = MaterialTheme.typography.titleLarge,
                        color = AtlasGold,
                    )
                    Text(
                        "${if(cached)"Saved forecast (may be an older fallback)" else "Online forecast"} · fetched ${Instant.ofEpochMilli(data.fetched)}"
                    )
                    PlanningScore(data.cloud, data.rain)
                    Text(
                        "Cloud: ${data.cloud?.let{"$it%"}?:"Unavailable"} · Max hourly rain chance: ${data.rain?.let{"$it%"}?:"Unavailable"}"
                    )
                    val format =
                        DateTimeFormatter.ofPattern("dd MMM HH:mm", Locale.ENGLISH)
                            .withZone(ZoneId.of(data.area.zone))
                    Text(
                        "Sunset: ${data.sunset?.let{format.format(Instant.ofEpochSecond(it))}?:"Unavailable"}"
                    )
                    Text(
                        "Next sunrise: ${data.sunrise?.let{format.format(Instant.ofEpochSecond(it))}?:"Unavailable"}"
                    )
                    Text(
                        "Time zone: ${data.area.zone}. Window: 18:00–06:00, not astronomical darkness."
                    )
                    Text(
                        "Moon: ${MoonPhase.label(LocalDate.parse(data.date).atTime(21,0).atZone(ZoneId.of(data.area.zone)).toInstant())} (local mean-cycle estimate, not visibility)."
                    )
                }
            }
        }
        OutlinedButton(onClick = vm::clearAreaCache, enabled = !busy) {
            Text("Clear searched-area weather cache")
        }
        Text(
            "Cache is rounded by area, reused for 15 minutes, and pruned after 24 hours on the next load. City search results are not persisted. Your last selected coarse area survives normal screen restoration; full reset removes it.",
            style = MaterialTheme.typography.bodySmall,
        )
        Text(
            "Open-Meteo weather: CC BY 4.0 · open-meteo.com. Geocoding: Open-Meteo / GeoNames (CC BY). Local conditions can differ.",
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
fun PlanningScore(cloud: Int?, rain: Int?) {
    val score = observingScore(cloud, rain)
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        AtlasGauge(score, Modifier.size(76.dp))
        Column(Modifier.weight(1f)) {
            Text(
                "Planning score",
                style = MaterialTheme.typography.labelMedium,
                color = AtlasGoldMuted,
            )
            Text(
                score?.let { "$it / 100" } ?: "Unavailable",
                style = MaterialTheme.typography.headlineMedium,
                color = AtlasGold,
            )
        }
    }
    Text(
        "Educational rule: 100 − 0.8 × average cloud% − 0.2 × maximum hourly rain%. Higher means more favourable weather in this simple rule. Missing inputs give no score. It excludes Moon brightness, haze, light pollution and horizon obstructions; it is not a validated visibility or safety rating.",
        style = MaterialTheme.typography.bodySmall,
    )
}
