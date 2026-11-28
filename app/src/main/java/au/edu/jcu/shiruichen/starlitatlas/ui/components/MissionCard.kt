package au.edu.jcu.shiruichen.starlitatlas.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import au.edu.jcu.shiruichen.starlitatlas.ui.theme.*

@Composable
fun MissionCard(
    kicker: String,
    title: String,
    summary: String,
    art: String,
    action: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AtlasPanel(modifier) {
        Text(kicker, style = MaterialTheme.typography.labelSmall, color = AtlasGoldMuted)
        SkyArtwork(art, Modifier.fillMaxWidth().height(112.dp))
        ArtworkNote(
            if (art == "patterns") "Illustrative pattern • not a sky map"
            else "Teaching schematic • not to scale"
        )
        Text(title, style = MaterialTheme.typography.headlineSmall, color = AtlasGold)
        Text(summary, style = MaterialTheme.typography.bodyMedium)
        AtlasButton(onClick, Modifier.fillMaxWidth()) { Text(action) }
    }
}

@Composable
fun DetailPanel(
    title: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    OutlinedButton(
        onClick = onToggle,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
    ) {
        Text(if (expanded) "Hide $title" else title)
    }
    if (expanded) AtlasPanel { content() }
}
