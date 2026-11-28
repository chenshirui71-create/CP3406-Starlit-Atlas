package au.edu.jcu.shiruichen.starlitatlas.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import au.edu.jcu.shiruichen.starlitatlas.R
import au.edu.jcu.shiruichen.starlitatlas.ui.components.*
import au.edu.jcu.shiruichen.starlitatlas.ui.theme.*

@Composable
fun HomeScreen(modifier: Modifier = Modifier,onLearn: () -> Unit = {},onIss: () -> Unit = {},onSky: () -> Unit = {},onApod: () -> Unit = {}) {
    StudyPage(modifier) {
        Row(horizontalArrangement=Arrangement.spacedBy(10.dp),verticalAlignment=androidx.compose.ui.Alignment.CenterVertically) {
            AtlasGlyph("compass",Modifier.size(30.dp))
            Text("I / THE CELESTIAL ATLAS",style=MaterialTheme.typography.labelSmall,color=AtlasGoldMuted)
        }
        Text("Starlit Atlas",style=MaterialTheme.typography.displayMedium,color=AtlasGold)
        Text("Small discoveries. A much bigger universe.",style=MaterialTheme.typography.titleMedium)
        AtlasRule()
        Surface(shape=MaterialTheme.shapes.large,border=BorderStroke(.8.dp,AtlasGoldMuted)) {
            Image(painterResource(R.drawable.atlas_cosmic_hero),
                contentDescription="Imagined cosmic landscape with a tiny observer beneath a star-dust river and an immense planet. Decorative AI-generated artwork.",
                modifier=Modifier.fillMaxWidth().aspectRatio(1.78f),contentScale=ContentScale.Crop)
        }
        ArtworkNote("Imagined sky • decorative artwork")
        AtlasButton(onLearn,Modifier.fillMaxWidth()) {Text("Begin a four-question mission")}
        Text("Choose your next discovery",style=MaterialTheme.typography.headlineSmall,color=AtlasGold)
        AtlasPair(first={m->HomeTile("Read the sky","patterns","Open learning",onLearn,m)},
            second={m->HomeTile("Meet the ISS","iss","ISS Lab",onIss,m)})
        AtlasPanel {
            Row(horizontalArrangement=Arrangement.spacedBy(14.dp)) {
                AtlasGlyph("moon",Modifier.size(64.dp))
                Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                    Text("Tonight's sky",style=MaterialTheme.typography.titleLarge,color=AtlasGold)
                    Text("City forecast • no GPS",style=MaterialTheme.typography.bodySmall)
                    AtlasButton(onSky) {Text("Plan tonight")}
                }
            }
        }
        au.edu.jcu.shiruichen.starlitatlas.expedition.HomeSummaryPanel(onApod)
        Text("Start offline. Connect only when you choose. Your learning records stay on this device.",style=MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun HomeTile(title: String,art: String,action: String,onClick: () -> Unit,modifier: Modifier) {
    AtlasPanel(modifier) {
        SkyArtwork(art,Modifier.fillMaxWidth().height(72.dp))
        Text(title,style=MaterialTheme.typography.titleLarge,color=AtlasGold)
        AtlasButton(onClick,Modifier.fillMaxWidth()) {Text(action)}
    }
}
