package no.maddin.spielstand

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import no.maddin.spielstand.resources.Res
import no.maddin.spielstand.resources.after_round
import no.maddin.spielstand.resources.graph_description
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

private class PlayerLine(val player: Player, val totals: List<Long>, val color: Color, val dashed: Boolean)

/** Running totals, one line per player. Touch the graph to see the totals after another round. */
@Composable
fun Graph(game: Game, compact: Boolean) {
    val colors = seriesColors()
    val lines = remember(game, colors) {
        // By id, so reordering the players doesn't change anyone's colour. Dashes tell a ninth player
        // from the first.
        val order = game.players.map { it.id }.sorted()
        game.players.map { player ->
            val slot = order.indexOf(player.id)
            PlayerLine(
                player = player,
                totals = game.runningTotals(player.id),
                color = colors[slot % colors.size],
                dashed = slot / colors.size % 2 == 1,
            )
        }
    }
    // Back to the latest round whenever a round is added or deleted.
    var selected by rememberSaveable(game.id, game.rounds.size) { mutableStateOf(game.rounds.size) }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        if (compact) {
            Row(Modifier.fillMaxSize()) {
                LineGraph(lines, game.rounds.size, selected, { selected = it }, Modifier.weight(1f).fillMaxHeight())
                Totals(lines, selected, columns = 1, Modifier.width(this@BoxWithConstraints.maxWidth * 0.3f))
            }
        } else {
            Column(Modifier.fillMaxSize()) {
                LineGraph(lines, game.rounds.size, selected, { selected = it }, Modifier.weight(1f).fillMaxWidth())
                Totals(
                    lines,
                    selected,
                    columns = 2,
                    Modifier.fillMaxWidth().heightIn(max = this@BoxWithConstraints.maxHeight * 0.4f),
                )
            }
        }
    }
}

@Composable
private fun LineGraph(
    lines: List<PlayerLine>,
    rounds: Int,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier,
) {
    val measurer = rememberTextMeasurer()
    val scheme = MaterialTheme.colorScheme
    val axisStyle = MaterialTheme.typography.labelMedium.copy(color = scheme.onSurfaceVariant)
    val nameStyle = MaterialTheme.typography.labelLarge.copy(color = scheme.onSurface)
    val description = stringResource(Res.string.graph_description)

    BoxWithConstraints(modifier.padding(start = 12.dp, end = 12.dp, top = 12.dp)) {
        val density = LocalDensity.current
        val width = constraints.maxWidth.toFloat()
        val height = constraints.maxHeight.toFloat()
        val gap = with(density) { 8.dp.toPx() }

        val names = lines.map {
            measurer.measure(
                it.player.name,
                nameStyle,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
                constraints = Constraints(maxWidth = (width / 4).toInt()),
            )
        }
        val textHeight = measurer.measure("0", axisStyle).size.height.toFloat()
        val top = textHeight / 2
        val bottom = height - textHeight - gap
        val steps = ((bottom - top) / (textHeight * 2.5f)).toInt().coerceIn(2, 6)
        val scale = GraphScale.of(lines.flatMap { it.totals }, steps)
        val ticks = scale.ticks.map { it to measurer.measure(formatScore(it), axisStyle, maxLines = 1) }
        val left = ticks.maxOf { it.second.size.width } + gap
        val right = width - names.maxOf { it.size.width } - gap * 1.5f
        fun x(round: Int) = left + (right - left) * round / rounds
        fun y(total: Long) = bottom - (bottom - top) * scale.fraction(total)

        val named = labelsThatFit(lines.map { y(it.totals.last()) }, names.maxOf { it.size.height }.toFloat())
        val widestRound = measurer.measure("$rounds", axisStyle).size.width + gap * 1.5f
        val every = roundLabelStep(rounds, ((right - left) / widestRound).toInt())
        val roundLabels = (every..rounds step every).map { it to measurer.measure("$it", axisStyle) }

        // Read through state, so a drag isn't cut off when the drawing changes underneath it.
        val select by rememberUpdatedState { position: Float ->
            onSelect(((position - left) / (right - left) * rounds).roundToInt().coerceIn(1, rounds))
        }

        Canvas(
            Modifier
                .fillMaxSize()
                .semantics { contentDescription = description }
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        select(down.position.x)
                        horizontalDrag(down.id) {
                            select(it.position.x)
                            it.consume()
                        }
                    }
                },
        ) {
            ticks.forEach { (value, text) ->
                val zero = value == 0L
                drawLine(
                    if (zero) scheme.outline else scheme.outlineVariant,
                    Offset(left, y(value)),
                    Offset(right, y(value)),
                    strokeWidth = (if (zero) 1.5.dp else 1.dp).toPx(),
                )
                drawText(text, topLeft = Offset(left - gap - text.size.width, y(value) - text.size.height / 2))
            }
            roundLabels.forEach { (round, text) ->
                drawText(text, topLeft = Offset(x(round) - text.size.width / 2, height - text.size.height))
            }
            drawLine(scheme.onSurfaceVariant, Offset(x(selected), top), Offset(x(selected), bottom), 1.dp.toPx())

            lines.forEach { line -> drawTotals(line, ::x, ::y) }
            lines.forEach { line ->
                val center = Offset(x(selected), y(line.totals[selected]))
                drawCircle(scheme.surface, 6.dp.toPx(), center)
                drawCircle(line.color, 4.dp.toPx(), center)
            }
            named.forEach { index -> drawName(names[index], right + gap, y(lines[index].totals.last())) }
        }
    }
}

private fun DrawScope.drawTotals(line: PlayerLine, x: (Int) -> Float, y: (Long) -> Float) {
    val path = Path()
    line.totals.forEachIndexed { round, total ->
        if (round == 0) path.moveTo(x(0), y(total)) else path.lineTo(x(round), y(total))
    }
    drawPath(path, line.color, style = lineStroke(line.dashed))
}

private fun DrawScope.lineStroke(dashed: Boolean) = Stroke(
    width = 2.dp.toPx(),
    cap = if (dashed) StrokeCap.Butt else StrokeCap.Round,
    join = StrokeJoin.Round,
    pathEffect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx())) else null,
)

private fun DrawScope.drawName(name: TextLayoutResult, x: Float, y: Float) =
    drawText(name, topLeft = Offset(x, y - name.size.height / 2))

/** Names every line and gives the totals after the selected round. */
@Composable
private fun Totals(lines: List<PlayerLine>, selected: Int, columns: Int, modifier: Modifier) {
    Column(
        modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            stringResource(Res.string.after_round, selected),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        lines.chunked(columns).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                row.forEach { TotalEntry(it, selected, Modifier.weight(1f)) }
                repeat(columns - row.size) { Row(Modifier.weight(1f)) {} }
            }
        }
    }
}

@Composable
private fun TotalEntry(line: PlayerLine, selected: Int, modifier: Modifier) {
    Row(
        modifier.semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Canvas(Modifier.size(width = 16.dp, height = 12.dp)) {
            val middle = size.height / 2
            val path = Path().apply {
                moveTo(0f, middle)
                lineTo(size.width, middle)
            }
            drawPath(path, line.color, style = lineStroke(line.dashed))
        }
        Text(
            line.player.name,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            formatScore(line.totals[selected]),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
    }
}
