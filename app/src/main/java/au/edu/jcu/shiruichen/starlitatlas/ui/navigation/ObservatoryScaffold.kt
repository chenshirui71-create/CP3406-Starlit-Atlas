package au.edu.jcu.shiruichen.starlitatlas.ui.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import au.edu.jcu.shiruichen.starlitatlas.audio.*
import au.edu.jcu.shiruichen.starlitatlas.ui.components.*
import au.edu.jcu.shiruichen.starlitatlas.ui.theme.*

/** Phone instrument dock; a labelled rail at 600dp and above. */
@Composable
fun ObservatoryScaffold(
    selected: TopLevelDestination?,
    onSelect: (TopLevelDestination) -> Unit,
    content: @Composable () -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val compactRail = maxHeight < 520.dp
        if (maxWidth >= 600.dp)
            Row(Modifier.fillMaxSize()) {
                Surface(
                    Modifier.width(112.dp).fillMaxHeight(),
                    color = AtlasPanelInk.copy(alpha = .98f),
                    border = BorderStroke(.7.dp, AtlasLine),
                ) {
                    Column(
                        Modifier.statusBarsPadding()
                            .navigationBarsPadding()
                            .verticalScroll(rememberScrollState())
                            .padding(10.dp)
                            .selectableGroup(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(if (compactRail) 4.dp else 20.dp),
                    ) {
                        if (!compactRail) AtlasGlyph("instrument", Modifier.size(48.dp))
                        TopLevelDestination.entries.forEach {
                            NavInstrument(
                                it,
                                it == selected,
                                onSelect,
                                Modifier.fillMaxWidth(),
                                compact = compactRail,
                            )
                        }
                    }
                }
                Box(Modifier.weight(1f).fillMaxHeight()) { content() }
            }
        else
            Column(Modifier.fillMaxSize()) {
                Box(Modifier.weight(1f).fillMaxWidth()) { content() }
                Surface(
                    Modifier.fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    shape = CutCornerShape(14.dp),
                    color = AtlasPanelInk.copy(alpha = .98f),
                    border = BorderStroke(.8.dp, AtlasLine),
                ) {
                    Row(
                        Modifier.fillMaxWidth()
                            .padding(horizontal = 5.dp, vertical = 4.dp)
                            .selectableGroup()
                    ) {
                        TopLevelDestination.entries.forEach {
                            NavInstrument(it, it == selected, onSelect, Modifier.weight(1f))
                        }
                    }
                }
            }
    }
}

@Composable
private fun NavInstrument(
    destination: TopLevelDestination,
    selected: Boolean,
    onSelect: (TopLevelDestination) -> Unit,
    modifier: Modifier,
    compact: Boolean = false,
) {
    val audio = LocalAtlasAudio.current
    val tint = if (selected) AtlasGold else AtlasGoldMuted
    Column(
        modifier
            .testTag("nav-${destination.label.lowercase()}")
            .selectable(
                selected,
                role = Role.Tab,
                onClick = {
                    audio.play(AudioCue.TAP)
                    onSelect(destination)
                },
            )
            .heightIn(min = if (compact) 60.dp else 72.dp)
            .padding(horizontal = 2.dp, vertical = if (compact) 2.dp else 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(if (compact) 3.dp else 5.dp),
    ) {
        Box(
            Modifier.size(if (compact) 30.dp else 38.dp).drawBehind {
                if (selected) {
                    drawCircle(AtlasGold.copy(alpha = .11f))
                    drawCircle(AtlasGold.copy(alpha = .6f), style = Stroke(.7.dp.toPx()))
                }
            },
            contentAlignment = Alignment.Center,
        ) {
            AtlasGlyph(destination.glyph, Modifier.size(if (compact) 26.dp else 33.dp), tint)
        }
        Text(destination.label, style = MaterialTheme.typography.labelSmall, color = tint)
        if (selected) Box(Modifier.width(18.dp).height(1.dp).background(AtlasGold))
    }
}
