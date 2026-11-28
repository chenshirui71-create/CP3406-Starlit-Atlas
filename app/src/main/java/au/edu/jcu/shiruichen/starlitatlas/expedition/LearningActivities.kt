package au.edu.jcu.shiruichen.starlitatlas.expedition

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import au.edu.jcu.shiruichen.starlitatlas.audio.*
import au.edu.jcu.shiruichen.starlitatlas.ui.components.*
import au.edu.jcu.shiruichen.starlitatlas.ui.theme.*
import kotlin.random.Random

@Composable
fun PatternDrawing(
    pattern: StarPattern,
    lines: Boolean,
    rotated: Boolean,
    modifier: Modifier = Modifier,
) {
    Canvas(
        modifier.fillMaxWidth().height(210.dp).semantics {
            contentDescription =
                "Simplified teaching pattern with ${pattern.points.size} stars. Not a sky map."
        }
    ) {
        rotate(if (rotated) 65f else 0f) {
            fun point(i: Int) =
                Offset(
                    size.width * (.1f + pattern.points[i].first * .8f),
                    size.height * (.1f + pattern.points[i].second * .8f),
                )
            if (lines)
                pattern.edges.forEach { (a, b) ->
                    drawLine(AtlasGold.copy(alpha = .6f), point(a), point(b), 1.5.dp.toPx())
                }
            pattern.points.indices.forEach {
                drawCircle(AtlasMint.copy(alpha = .13f), 10.dp.toPx(), point(it))
                drawCircle(AtlasIvory, 3.dp.toPx(), point(it))
            }
        }
    }
}

@Composable
fun RecognitionScreen(
    onBack: () -> Unit,
    onAgain: () -> Unit,
    vm: ExpeditionViewModel = hiltViewModel(),
) {
    val answers by vm.answers.collectAsStateWithLifecycle()
    val done by vm.completed.collectAsStateWithLifecycle()
    val busy by vm.busy.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    var review by rememberSaveable { mutableIntStateOf(0) }
    var index by rememberSaveable { mutableIntStateOf(0) }
    var mode by rememberSaveable { mutableIntStateOf(0) }
    val order = remember(vm.roundId) { patterns.shuffled(Random(vm.roundId.hashCode())) }
    val p = order[index.coerceIn(0, order.lastIndex)]
    val chosen = answers.firstOrNull { it.pattern == p.id }
    val audio = LocalAtlasAudio.current
    StudyPage {
        TextButton(onClick = onBack) { Text("Back to learning") }
        AtlasHeader(
            "Read the stars",
            "II-E",
            "Recognise a pattern, then discover its clues.",
            "chart",
        )
        if (done) {
            val score = answers.count { it.pattern == it.selected }
            AtlasPanel {
                Text(
                    "Pattern round complete",
                    style = MaterialTheme.typography.headlineMedium,
                    color = AtlasGold,
                )
                Text("$score / ${patterns.size} correct")
                Text(
                    "Saved on this device. Recognition practice contributes to your star-pattern progress."
                )
            }
            val answer = answers[review.coerceIn(0, answers.lastIndex)]
            val actual = patterns.first { it.id == answer.pattern }
            AtlasPanel {
                Text(
                    "Review ${review+1} / ${answers.size} · ${actual.name}",
                    style = MaterialTheme.typography.titleLarge,
                    color = AtlasGold,
                )
                PatternDrawing(actual, true, false)
                Text("Your choice: ${patterns.first{it.id==answer.selected}.name}")
                Text(actual.explanation)
                AtlasPair(
                    first = { m ->
                        OutlinedButton(onClick = { review-- }, enabled = review > 0, modifier = m) {
                            Text("Previous review")
                        }
                    },
                    second = { m ->
                        OutlinedButton(
                            onClick = { review++ },
                            enabled = review < answers.lastIndex,
                            modifier = m,
                        ) {
                            Text("Next review")
                        }
                    },
                    minimumPairWidth = 280.dp,
                )
            }
            AtlasButton(onAgain) { Text("Start another pattern round") }
        } else {
            Text(
                "Question ${index+1} of ${patterns.size}",
                style = MaterialTheme.typography.labelMedium,
            )
            if (answers.isEmpty()) {
                Text("Choose a practice mode")
                listOf(
                        "Guided — lines and clue",
                        "Independent — stars only",
                        "Rotated — a different orientation",
                    )
                    .forEachIndexed { i, label ->
                        FilterChip(
                            selected = mode == i,
                            onClick = { mode = i },
                            label = { Text(label) },
                        )
                    }
            }
            AtlasPanel {
                PatternDrawing(p, mode == 0 || chosen != null, mode == 2)
                Text(
                    "Which constellation pattern is shown?",
                    style = MaterialTheme.typography.titleLarge,
                    color = AtlasGold,
                )
                if (mode == 0 || chosen != null) Text(p.clue)
                patterns.shuffled(Random(vm.roundId.hashCode() + index)).forEach { option ->
                    OutlinedButton(
                        onClick = {
                            vm.choose(p.id, option.id)
                            audio.play(
                                if (p.id == option.id) AudioCue.CORRECT else AudioCue.REFLECT
                            )
                        },
                        enabled = chosen == null,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            if (chosen?.selected == option.id) "Your choice: ${option.name}"
                            else option.name
                        )
                    }
                }
                chosen?.let {
                    Text(
                        if (it.selected == p.id) "Correct — ${p.name}" else "Answer: ${p.name}",
                        color = AtlasMint,
                    )
                    Text(p.explanation)
                    if (index < order.lastIndex) AtlasButton({ index++ }) { Text("Next pattern") }
                    else
                        AtlasButton(vm::finish, enabled = !busy) {
                            Text(if (busy) "Saving…" else "Save pattern round")
                        }
                }
            }
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        }
        Text(
            "These original simplified drawings teach common visual clues. Lines are imaginary; shapes are not official IAU boundaries or an accurate map for tonight. Source: NASA StarChild's 88 constellations; IAU Constellations FAQ.",
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

// Ten fictional individuals, four observation times and coarse region identifiers.
val fictionalTrails =
    listOf(
        listOf(1, 2, 4, 6),
        listOf(1, 2, 4, 7),
        listOf(1, 2, 5, 7),
        listOf(1, 3, 5, 6),
        listOf(1, 3, 6, 5),
        listOf(2, 2, 4, 6),
        listOf(2, 3, 4, 7),
        listOf(3, 3, 5, 5),
        listOf(4, 4, 6, 6),
        listOf(5, 5, 6, 7),
    )

@Composable
fun InferenceScreen(onBack: () -> Unit) {
    var count by rememberSaveable { mutableIntStateOf(1) }
    var coarse by rememberSaveable { mutableStateOf(false) }
    val trails = if (coarse) fictionalTrails.map { r -> r.map { it / 2 } } else fictionalTrails
    val selected = (0 until count).map { it to trails[0][it] }
    val candidates = matchingTrails(selected, trails)
    StudyPage {
        TextButton(onClick = onBack) { Text("Back") }
        AtlasHeader(
            "Small clues, big stories",
            "II-G",
            "A synthetic trajectory and privacy experiment.",
            "orbit",
        )
        Text(
            "Ten fictional routes have no names. The gold observations belong to one route. How many routes could still match?"
        )
        AtlasPanel {
            Text(
                "${candidates.size} / 10 candidate routes",
                style = MaterialTheme.typography.headlineMedium,
                color = AtlasGold,
            )
            Text("$count known time-and-region observations")
            Canvas(
                Modifier.fillMaxWidth().height(220.dp).semantics {
                    contentDescription =
                        "Synthetic trajectory plot. ${candidates.size} matching candidates after $count observations."
                }
            ) {
                fun pt(t: Int, v: Int) =
                    Offset(size.width * (.08f + t * .28f), size.height * (.9f - v * .1f))
                trails.forEachIndexed { i, row ->
                    row.zipWithNext().forEachIndexed { t, (a, b) ->
                        drawLine(
                            if (i in candidates) AtlasMint.copy(alpha = .5f)
                            else AtlasGoldMuted.copy(alpha = .15f),
                            pt(t, a),
                            pt(t + 1, b),
                            2.dp.toPx(),
                        )
                    }
                }
                selected.forEach { (t, v) -> drawCircle(AtlasGold, 6.dp.toPx(), pt(t, v)) }
            }
            Text(
                "Matching fictional IDs: ${candidates.joinToString{('A'.code+it).toChar().toString()}}"
            )
            AtlasButton({ count = (count + 1).coerceAtMost(4) }, enabled = count < 4) {
                Text("Reveal one more observation")
            }
            OutlinedButton(onClick = { count = 1 }) { Text("Reset observations") }
            Row {
                Checkbox(checked = coarse, onCheckedChange = { coarse = it })
                Text("Merge neighbouring regions (coarser data)")
            }
        }
        AtlasPanel {
            Text("What does this show?", style = MaterialTheme.typography.titleLarge)
            Text(
                "More observations can narrow a candidate set. Coarser regions may leave more candidates. A unique match in this toy set does not reveal a real person's identity and does not prove uniqueness outside the set."
            )
        }
        Text(
            "Connection to A2: de Montjoye et al. (2013) reported that four points uniquely characterised about 95% of traces in their particular 1.5-million-person mobile dataset. This activity does not reproduce that result or establish a universal identification rate. https://doi.org/10.1038/srep01376"
        )
        Text(
            "An ISS orbit is a different scientific problem. A few ground points alone do not uniquely determine its physical orbit. No user location or movement history is collected here."
        )
    }
}
