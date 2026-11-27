package au.edu.jcu.shiruichen.starlitatlas.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import au.edu.jcu.shiruichen.starlitatlas.audio.*
import au.edu.jcu.shiruichen.starlitatlas.ui.theme.*

/** Luminous outline, readable solid interior and an explicit pressed state. */
@Composable
fun AtlasButton(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, cue: AudioCue = AudioCue.TAP,
    content: @Composable RowScope.() -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val calm = LocalReduceMotion.current
    val scale by animateFloatAsState(if (pressed && !calm) .98f else 1f,
        animationSpec = if (calm) snap() else tween(100), label = "buttonPress")
    val audio = LocalAtlasAudio.current
    Surface(onClick = { audio.play(cue); onClick() }, enabled = enabled,
        interactionSource = interaction,
        modifier = modifier.graphicsLayer { scaleX = scale; scaleY = scale }.semantics { role = Role.Button },
        shape = RoundedCornerShape(16.dp),
        color = if (!enabled) Color(0xFF252B43) else if (pressed) Color(0xFF35456D) else Color(0xFF243653),
        contentColor = if (enabled) StarWhite else Color(0xFFADB3CA),
        border = BorderStroke(if (pressed) 2.dp else 1.dp,
            Brush.linearGradient(if (enabled) listOf(AuroraTeal, Lavender, Amber.copy(alpha = .7f))
                else listOf(Color(0xFF4F5672), Color(0xFF4F5672))))) {
        Row(Modifier.heightIn(min = 52.dp).padding(horizontal = 18.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically) {
            Canvas(Modifier.size(14.dp)) {
                val c = center
                drawLine(if (enabled) AuroraTeal else Color.Gray, Offset(c.x, 0f), Offset(c.x, size.height), 2.dp.toPx())
                drawLine(if (enabled) AuroraTeal else Color.Gray, Offset(0f, c.y), Offset(size.width, c.y), 2.dp.toPx())
            }
            ProvideTextStyle(MaterialTheme.typography.labelLarge) { content() }
        }
    }
}
