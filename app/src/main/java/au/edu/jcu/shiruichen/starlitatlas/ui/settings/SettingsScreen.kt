package au.edu.jcu.shiruichen.starlitatlas.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import au.edu.jcu.shiruichen.starlitatlas.audio.*
import au.edu.jcu.shiruichen.starlitatlas.domain.model.Difficulty
import au.edu.jcu.shiruichen.starlitatlas.ui.components.*
import au.edu.jcu.shiruichen.starlitatlas.ui.theme.*

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
    onPrivacy: () -> Unit = {},
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val audio = LocalAtlasAudio.current
    var slider by remember(settings.volume) { mutableFloatStateOf(settings.volume) }
    StudyPage(modifier) {
        AtlasHeader("Settings", "IV", "Prepare your own observing environment.", "instrument")
        AtlasPanel {
            InstrumentSection("Sound & atmosphere", "audio")
            SettingSwitchRow(
                "Sound effects",
                "Soft tones for actions and answer feedback.",
                settings.soundEffects,
                viewModel::setSoundEffects,
            )
            SettingSwitchRow(
                "Ambient music",
                "Local space ambience. Off by default.",
                settings.ambientMusic,
                viewModel::setAmbientMusic,
            )
            AtlasRule()
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Volume", style = MaterialTheme.typography.titleMedium)
                Text(
                    "${(slider*100).toInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = AtlasGold,
                )
            }
            Slider(
                value = slider,
                onValueChange = { slider = it },
                onValueChangeFinished = { viewModel.setVolume(slider) },
                modifier =
                    Modifier.semantics {
                        contentDescription = "Volume ${(slider*100).toInt()} percent"
                    },
            )
            Text(audio.status, style = MaterialTheme.typography.bodyMedium, color = AtlasMint)
            OutlinedButton(
                onClick = { audio.play(AudioCue.CORRECT) },
                enabled = settings.soundEffects && settings.volume > 0f,
            ) {
                Text("Test sound")
            }
            Text(
                "Audio stays on this device and pauses outside the app. After another app takes audio focus, toggle music to resume.",
                style = MaterialTheme.typography.bodySmall,
            )
        }
        AtlasPanel {
            InstrumentSection("Motion & focus", "moon")
            SettingSwitchRow(
                "Calm mode",
                "Stops drifting stars, screen transitions and button scaling.",
                settings.calmMode,
                viewModel::setCalmMode,
            )
            Text("Sound is controlled separately.", style = MaterialTheme.typography.bodySmall)
        }
        AtlasPanel {
            InstrumentSection("Learning preferences", "chart")
            Text("Difficulty", style = MaterialTheme.typography.titleMedium)
            if (LocalDensity.current.fontScale > 1.3f)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Difficulty.entries.forEach { difficulty ->
                        DifficultyLabel(
                            difficulty,
                            settings.difficulty == difficulty,
                            { viewModel.setDifficulty(difficulty) },
                            Modifier.fillMaxWidth(),
                        )
                    }
                }
            else
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Difficulty.entries.forEach { difficulty ->
                        DifficultyLabel(
                            difficulty,
                            settings.difficulty == difficulty,
                            { viewModel.setDifficulty(difficulty) },
                            Modifier.weight(1f),
                        )
                    }
                }
        }
        AtlasPanel {
            InstrumentSection("Your data", "instrument")
            Text(
                "Review optional connections, stored records and deletion controls.",
                style = MaterialTheme.typography.bodyMedium,
            )
            AtlasButton(onPrivacy, Modifier.fillMaxWidth()) { Text("Privacy & data") }
        }
    }
}

@Composable
private fun InstrumentSection(title: String, glyph: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AtlasGlyph(glyph, Modifier.size(38.dp))
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            color = AtlasGold,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    description: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
) {
    Row(
        Modifier.fillMaxWidth()
            .toggleable(checked, role = Role.Switch, onValueChange = onChange)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked, onCheckedChange = null)
    }
}

@Composable
private fun DifficultyLabel(
    difficulty: Difficulty,
    selected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier,
) {
    Surface(
        onClick = onSelect,
        modifier =
            modifier.semantics {
                this.selected = selected
                role = Role.RadioButton
            },
        shape = MaterialTheme.shapes.small,
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else AtlasPanelInk,
        border = BorderStroke(if (selected) 1.dp else .6.dp, if (selected) AtlasGold else AtlasLine),
    ) {
        Column(
            Modifier.padding(horizontal = 6.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (selected) AtlasGlyph("compass", Modifier.size(18.dp))
            Text(
                difficulty.name.lowercase().replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) AtlasGold else AtlasIvory,
            )
        }
    }
}
