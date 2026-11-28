package au.edu.jcu.shiruichen.starlitatlas.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import au.edu.jcu.shiruichen.starlitatlas.audio.*
import au.edu.jcu.shiruichen.starlitatlas.ui.theme.*

/** Luminous outline, readable solid interior and an explicit pressed state. */
@Composable
fun AtlasButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    cue: AudioCue = AudioCue.TAP,
    danger: Boolean = false,
    content: @Composable RowScope.() -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val calm = LocalReduceMotion.current
    val scale by
        animateFloatAsState(
            if (pressed && !calm) .98f else 1f,
            animationSpec = if (calm) snap() else tween(100),
            label = "buttonPress",
        )
    val audio = LocalAtlasAudio.current
    val edge = if (danger) MaterialTheme.colorScheme.error else AtlasGold
    Surface(
        onClick = {
            audio.play(cue)
            onClick()
        },
        enabled = enabled,
        interactionSource = interaction,
        modifier =
            modifier
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .semantics { role = Role.Button },
        shape = CutCornerShape(7.dp),
        color =
            if (!enabled) Color(0xFF202430)
            else if (danger) Color(0xFF352227)
            else if (pressed) Color(0xFF4B3B25) else Color(0xFF30291F),
        contentColor = if (enabled) AtlasIvory else Color(0xFFAEA797),
        border =
            BorderStroke(
                if (pressed) 2.dp else 1.dp,
                Brush.linearGradient(
                    if (enabled)
                        listOf(edge, if (danger) edge.copy(alpha = .65f) else AtlasGoldMuted, edge)
                    else listOf(Color(0xFF4F5672), Color(0xFF4F5672))
                ),
            ),
    ) {
        Row(
            Modifier.heightIn(min = 52.dp).padding(horizontal = 18.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AtlasGlyph(
                "compass",
                Modifier.size(20.dp),
                if (enabled) edge else AtlasGoldMuted.copy(alpha = .5f),
            )
            ProvideTextStyle(MaterialTheme.typography.labelLarge) { content() }
        }
    }
}
