package au.edu.jcu.shiruichen.starlitatlas.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import au.edu.jcu.shiruichen.starlitatlas.ui.components.ParchmentCard

/** Landing page. Will show tonight's sky score, the live ISS card and the daily astronomy picture. */
@Composable
fun HomeScreen(modifier: Modifier = Modifier, onLearn: () -> Unit = {}, onIss: () -> Unit = {}) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = "Starlit Atlas", style = MaterialTheme.typography.displayMedium)
            Text(
                text = "A field guide to the sky above you",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        ParchmentCard(title = "Begin your sky journal") {
            Text("Explore the offline field guide, answer four questions and review your progress.")
            Button(onClick = onLearn) { Text("Open learning") }
        }

        ParchmentCard(title = "ISS Lab") {
            Text("Request a space-station snapshot and practise reading its coordinates. Your location is not needed.")
            Button(onClick = onIss) { Text("Explore ISS Lab") }
        }

        ParchmentCard(title = "Tonight • coming later") {
            Text(
                text = "Your sky forecast and the daily " +
                    "astronomy picture will appear here.",
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}
