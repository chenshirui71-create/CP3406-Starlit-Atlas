package au.edu.jcu.shiruichen.starlitatlas.ui.components

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import au.edu.jcu.shiruichen.starlitatlas.ui.theme.AtlasGold

/** Existing knowledge-card API, restyled as an engraved Scheme B observation panel. */
@Composable
fun ParchmentCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    AtlasPanel(modifier) {
        Text(title, style = MaterialTheme.typography.titleLarge, color = AtlasGold)
        content()
    }
}
