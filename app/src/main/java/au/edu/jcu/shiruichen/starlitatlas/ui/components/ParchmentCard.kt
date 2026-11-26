package au.edu.jcu.shiruichen.starlitatlas.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import au.edu.jcu.shiruichen.starlitatlas.ui.theme.Parchment
import au.edu.jcu.shiruichen.starlitatlas.ui.theme.ParchmentEdge
import au.edu.jcu.shiruichen.starlitatlas.ui.theme.ParchmentInk

/**
 * Chart-paper card for knowledge content (constellation facts, explanations).
 * Dark ink on parchment keeps text contrast well above accessibility minimums.
 */
@Composable
fun ParchmentCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Parchment,
        contentColor = ParchmentInk,
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, ParchmentEdge)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.titleLarge)
            content()
        }
    }
}
