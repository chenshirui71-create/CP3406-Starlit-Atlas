package au.edu.jcu.shiruichen.starlitatlas.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun MissionCard(kicker: String, title: String, summary: String, art: String, action: String,
    onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(modifier.fillMaxWidth(),shape=RoundedCornerShape(22.dp),color=Color(0xEE10172F),
        border=BorderStroke(1.dp,Brush.linearGradient(listOf(Color(0xFF496177),Color(0xFF30345F))))) {
        Column(Modifier.padding(16.dp), verticalArrangement=Arrangement.spacedBy(10.dp)) {
            SkyArtwork(art,Modifier.fillMaxWidth().height(116.dp))
            ArtworkNote(if(art=="patterns") "Illustrative pattern • not a sky map" else "Teaching schematic • not to scale")
            Text(kicker,style=MaterialTheme.typography.labelMedium,color=MaterialTheme.colorScheme.secondary)
            Text(title,style=MaterialTheme.typography.headlineSmall)
            Text(summary,style=MaterialTheme.typography.bodyMedium)
            AtlasButton(onClick,Modifier.fillMaxWidth()) { Text(action) }
        }
    }
}

@Composable
fun DetailPanel(title: String, expanded: Boolean, onToggle: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    OutlinedButton(onClick=onToggle,modifier=Modifier.fillMaxWidth()) { Text(if(expanded) "Hide $title" else title) }
    if(expanded) Column(verticalArrangement=Arrangement.spacedBy(10.dp),content=content)
}
