package au.edu.jcu.shiruichen.starlitatlas.ui.sky

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import au.edu.jcu.shiruichen.starlitatlas.domain.MoonPhase
import au.edu.jcu.shiruichen.starlitatlas.domain.model.SkyCity
import au.edu.jcu.shiruichen.starlitatlas.ui.components.AtlasButton
import au.edu.jcu.shiruichen.starlitatlas.ui.components.AtlasHeader
import au.edu.jcu.shiruichen.starlitatlas.ui.components.AtlasPair
import au.edu.jcu.shiruichen.starlitatlas.ui.components.ParchmentCard
import au.edu.jcu.shiruichen.starlitatlas.ui.components.StudyPage
import au.edu.jcu.shiruichen.starlitatlas.ui.theme.AtlasGold
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

@Composable
fun SkyScreen(
    onBack: () -> Unit,
    viewModel: SkyViewModel = hiltViewModel(),
    onArea: () -> Unit = {},
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val owner = LocalLifecycleOwner.current
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(owner) {
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (isActive) {
                nowMillis = System.currentTimeMillis()
                delay(30_000)
            }
        }
    }
    SkyContent(
        state,
        viewModel::selectCity,
        viewModel::load,
        viewModel::clearCache,
        onBack,
        nowMillis,
        onArea,
    )
}

@Composable
fun SkyContent(
    state: SkyUiState,
    onSelect: (SkyCity) -> Unit,
    onLoad: () -> Unit,
    onClear: () -> Unit,
    onBack: () -> Unit,
    nowMillis: Long = System.currentTimeMillis(),
    onArea: () -> Unit = {},
) {
    var expanded by rememberSaveable(state.city) { mutableStateOf(false) }
    val zone = ZoneId.of(state.city.zone)
    val today = state.city.localDate(nowMillis)
    StudyPage {
        TextButton(onClick = onBack) { Text("Back") }
        AtlasHeader(
            "Tonight's sky",
            "I-A",
            "Choose a city area. Explore a forecast before you head outside.",
            "moon",
        )
        OutlinedButton(onClick = onArea) { Text("Search cities or use approximate area") }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            SkyCity.entries.forEach { city ->
                FilterChip(
                    selected = state.city == city,
                    onClick = { onSelect(city) },
                    label = { Text(city.label) },
                )
            }
        }
        Text(
            "Open-Meteo receives the selected city-area coordinates and normal request metadata, " +
                "including your IP address. We do not use GPS or send quiz records. Choosing a city alone does not connect."
        )
        AtlasButton(
            onClick = onLoad,
            enabled = !state.loading,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(if (state.loading) "Loading…" else "Load tonight's forecast")
        }
        if (state.loading) CircularProgressIndicator()
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        state.message?.let { Text(it) }
        val result = state.result
        val forecast = result?.forecast
        // Avoid describing yesterday's forecast as tonight if the screen stays open past midnight.
        val currentNight = forecast?.planningDate == today.toString()
        if (result != null && forecast != null && currentNight) {
            val fetched =
                DateTimeFormatter.ofPattern("dd MMM, HH:mm", Locale.ENGLISH)
                    .withZone(zone)
                    .format(Instant.ofEpochMilli(forecast.fetchedAtMillis))
            Text(
                "${state.city.label} • ${forecast.planningDate}",
                style = MaterialTheme.typography.titleLarge,
            )
            Text("Fetched $fetched • ${state.city.zone}")
            val age = nowMillis - forecast.fetchedAtMillis
            Text(
                when {
                    result.stale -> "Older cached forecast — refresh failed"
                    age < 0 || age >= 15 * 60 * 1000L ->
                        "Saved forecast is older or the clock changed. Load again to update."
                    result.fromCache -> "Saved forecast • reused within 15 minutes"
                    else -> "Forecast loaded from Open-Meteo"
                }
            )
            result.notice?.let { Text(it) }
            ParchmentCard(title = forecast.cloudSummary) {
                Text("Planning window: 18:00–06:00, city local time.")
                AtlasPair(
                    first = { m -> ForecastReadout("Average cloud", forecast.averageCloud, m) },
                    second = { m -> ForecastReadout("Max rain chance", forecast.maximumRain, m) },
                )
                if (forecast.averageCloud == null || forecast.maximumRain == null)
                    Text(
                        "Unavailable values have incomplete forecast data.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                au.edu.jcu.shiruichen.starlitatlas.expedition.PlanningScore(
                    forecast.averageCloud,
                    forecast.maximumRain,
                )
                Text(
                    "This is a regional forecast, not a validated visibility or safety rating. Light pollution, haze, " +
                        "the horizon and local weather can change what you see."
                )
            }
            ParchmentCard(title = "Sunset and next sunrise") {
                Text("Sunset: ${formatEvent(forecast.sunsetSeconds, zone)}")
                Text("Next sunrise: ${formatEvent(forecast.sunriseSeconds, zone)}")
                Text(
                    "Sunset does not mark the end of astronomical twilight. This app does not calculate full darkness."
                )
            }
            OutlinedButton(onClick = { expanded = !expanded }, modifier = Modifier.fillMaxWidth()) {
                Text(if (expanded) "Hide hourly details" else "Show hourly details")
            }
            if (expanded) {
                forecast.hours.forEach { hour ->
                    val time =
                        DateTimeFormatter.ofPattern("dd MMM HH:mm", Locale.ENGLISH)
                            .withZone(zone)
                            .format(Instant.ofEpochSecond(hour.timestampSeconds))
                    Text(
                        "$time • cloud ${hour.cloudPercent?.let { "$it%" } ?: "Unavailable"} • rain ${hour.rainPercent?.let { "$it%" } ?: "Unavailable"}"
                    )
                }
                if (forecast.hours.isEmpty()) Text("Hourly data unavailable.")
            }
        } else if (forecast != null)
            Text("The displayed night has ended. Load a forecast for tonight.")
        val moonDate =
            if (forecast != null && currentNight) LocalDate.parse(forecast.planningDate) else today
        val moonTime = moonDate.atTime(21, 0).atZone(zone).toInstant()
        ParchmentCard(title = "Moon learning note") {
            Text(
                "${MoonPhase.label(moonTime)} • approximate phase at 21:00 on $moonDate (${state.city.zone})."
            )
            Text(
                "Calculated on your device using a mean 29.530588-day cycle. Actual cycles vary, " +
                    "so phase boundaries can differ. This does not predict moonrise or whether the Moon is above your horizon."
            )
            Text(
                "A bright Moon can make faint stars harder to see; it can also be an interesting observing target."
            )
        }
        OutlinedButton(onClick = onClear, enabled = !state.loading) { Text("Delete weather cache") }
        Text(
            "Cache entries are kept for up to 24 hours and pruned on the next forecast load. Yesterday's forecast is never reused as tonight's. Deleting this cache leaves quiz records intact.",
            style = MaterialTheme.typography.bodySmall,
        )
        Text(
            "Weather data: Open-Meteo.com • CC BY 4.0 • https://open-meteo.com/ • https://creativecommons.org/licenses/by/4.0/\n" +
                "City window, summaries and teaching notes are calculated by this app.\n" +
                "Moon references: NASA/GSFC phase tables and NASA Moon Phases.",
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

private fun formatEvent(seconds: Long?, zone: ZoneId): String =
    seconds?.let {
        DateTimeFormatter.ofPattern("dd MMM, HH:mm", Locale.ENGLISH)
            .withZone(zone)
            .format(Instant.ofEpochSecond(it))
    } ?: "Unavailable"

@Composable
private fun ForecastReadout(label: String, value: Int?, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall)
        Text(
            value?.let { "$it%" } ?: "Unavailable",
            style = MaterialTheme.typography.headlineMedium,
            color = AtlasGold,
        )
    }
}
