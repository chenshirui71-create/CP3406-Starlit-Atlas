package au.edu.jcu.shiruichen.starlitatlas.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import au.edu.jcu.shiruichen.starlitatlas.domain.model.Difficulty

/** Preferences for motion, sound and difficulty. Links to the privacy and data control screen. */
@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
    onPrivacy: () -> Unit = {}
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    // The slider keeps its own value while dragging and saves once when the drag ends.
    var sliderValue by remember(settings.volume) { mutableFloatStateOf(settings.volume) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(text = "Settings", style = MaterialTheme.typography.headlineLarge)
        OutlinedButton(onClick = onPrivacy, modifier = Modifier.fillMaxWidth()) { Text("Privacy & data") }

        SettingSwitchRow(
            title = "Calm mode",
            description = "Stops the drifting stars and screen animations.",
            checked = settings.calmMode,
            onCheckedChange = viewModel::setCalmMode
        )
        SettingSwitchRow(
            title = "Sound effects",
            description = "Soft tones when you answer or earn a badge.",
            checked = settings.soundEffects,
            onCheckedChange = viewModel::setSoundEffects
        )
        SettingSwitchRow(
            title = "Ambient music",
            description = "Quiet space ambience while you explore. Off by default.",
            checked = settings.ambientMusic,
            onCheckedChange = viewModel::setAmbientMusic
        )

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = "Volume", style = MaterialTheme.typography.titleMedium)
            Slider(
                value = sliderValue,
                onValueChange = { sliderValue = it },
                onValueChangeFinished = { viewModel.setVolume(sliderValue) },
                valueRange = 0f..1f,
                modifier = Modifier.semantics {
                    contentDescription = "Volume ${(sliderValue * 100).toInt()} percent"
                }
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = "Difficulty", style = MaterialTheme.typography.titleMedium)
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                Difficulty.entries.forEachIndexed { index, difficulty ->
                    SegmentedButton(
                        selected = difficulty == settings.difficulty,
                        onClick = { viewModel.setDifficulty(difficulty) },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = Difficulty.entries.size
                        ),
                        label = { Text(difficulty.displayName()) }
                    )
                }
            }
        }
    }
}

/** A labelled switch whose whole row is the touch target, which also helps screen readers. */
@Composable
private fun SettingSwitchRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        // The row handles the toggle, so the switch itself is not separately clickable.
        Switch(checked = checked, onCheckedChange = null)
    }
}

private fun Difficulty.displayName(): String =
    name.lowercase().replaceFirstChar { it.uppercase() }
