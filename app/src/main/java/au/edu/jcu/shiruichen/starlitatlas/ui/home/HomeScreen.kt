package au.edu.jcu.shiruichen.starlitatlas.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import au.edu.jcu.shiruichen.starlitatlas.R
import au.edu.jcu.shiruichen.starlitatlas.ui.components.*

@Composable
fun HomeScreen(modifier: Modifier = Modifier, onLearn: () -> Unit = {}, onIss: () -> Unit = {}, onSky: () -> Unit = {}) {
    StudyPage(modifier) {
        Text("YOUR COSMIC FIELD JOURNAL",style=MaterialTheme.typography.labelMedium,color=MaterialTheme.colorScheme.secondary)
        Text("Starlit Atlas",style=MaterialTheme.typography.displayMedium)
        Text("Small discoveries. A much bigger universe.",style=MaterialTheme.typography.titleMedium)
        Surface(shape=RoundedCornerShape(24.dp),border=BorderStroke(1.dp,Color(0xFF55617D))) {
            Image(painterResource(R.drawable.atlas_cosmic_hero),
                contentDescription="Imagined cosmic landscape with a tiny observer beneath a star-dust river and an immense planet. Decorative AI-generated artwork.",
                modifier=Modifier.fillMaxWidth().aspectRatio(1.78f),contentScale=ContentScale.Crop)
        }
        ArtworkNote("Imagined sky • decorative artwork")
        AtlasButton(onLearn,Modifier.fillMaxWidth()) { Text("Begin a four-question mission") }
        Text("Choose your next discovery",style=MaterialTheme.typography.headlineSmall)
        Row(horizontalArrangement=Arrangement.spacedBy(12.dp)) {
            HomeTile("Read the sky","patterns","Open learning",onLearn,Modifier.weight(1f))
            HomeTile("Meet the ISS","iss","ISS Lab",onIss,Modifier.weight(1f))
        }
        Surface(shape=RoundedCornerShape(18.dp),color=MaterialTheme.colorScheme.surface,
            border=BorderStroke(1.dp,MaterialTheme.colorScheme.outlineVariant)) {
            Row(Modifier.fillMaxWidth().padding(14.dp),horizontalArrangement=Arrangement.spacedBy(14.dp)) {
                SkyArtwork("sky",Modifier.width(80.dp).height(92.dp))
                Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(4.dp)) {
                    Text("Tonight's sky",style=MaterialTheme.typography.titleLarge)
                    Text("City forecast • no GPS",style=MaterialTheme.typography.bodySmall)
                    AtlasButton(onSky) {Text("Plan tonight")}
                }
            }
        }
        Text("Start offline. Connect only when you choose. Your learning records stay on this device.",style=MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun HomeTile(title: String, art: String, action: String, onClick: () -> Unit, modifier: Modifier) {
    Surface(modifier,shape=RoundedCornerShape(18.dp),color=MaterialTheme.colorScheme.surface,
        border=BorderStroke(1.dp,MaterialTheme.colorScheme.outlineVariant)) {
        Column(Modifier.padding(12.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
            SkyArtwork(art,Modifier.fillMaxWidth().height(76.dp))
            Text(title,style=MaterialTheme.typography.titleLarge)
            AtlasButton(onClick,Modifier.fillMaxWidth()) {Text(action)}
        }
    }
}
