package au.edu.jcu.shiruichen.starlitatlas.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Temporary screen body used until each feature screen is built. */
@Composable
fun PlaceholderScreen(
    title: String,
    cardTitle: String,
    message: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(text = title, style = MaterialTheme.typography.headlineLarge)
        ParchmentCard(title = cardTitle) {
            Text(text = message, style = MaterialTheme.typography.bodyLarge)
        }
    }
}
