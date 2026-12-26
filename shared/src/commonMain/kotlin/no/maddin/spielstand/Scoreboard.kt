package no.maddin.spielstand

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import no.maddin.spielstand.resources.Res
import no.maddin.spielstand.resources.delete_round
import no.maddin.spielstand.resources.no_players
import no.maddin.spielstand.resources.no_rounds
import no.maddin.spielstand.resources.round_label
import no.maddin.spielstand.resources.total
import org.jetbrains.compose.resources.stringResource

// Together these fit four players on a phone 360 dp wide. They grow with large text.
private val LabelWidth = 72.dp
private val MinPlayerWidth = 72.dp
private val CellHeight = 48.dp

/** Names and totals stay on top; the round labels stay on the left. */
@Composable
fun Scoreboard(
    game: Game,
    compact: Boolean,
    onEditScore: (Round, Player) -> Unit,
    onDeleteRound: (Round) -> Unit,
) {
    if (game.players.isEmpty()) {
        Hint(stringResource(Res.string.no_players))
        return
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        // Up to 140% the text fits in the normal widths.
        val scale = (LocalDensity.current.fontScale / 1.4f).coerceAtLeast(1f)
        val labelWidth = LabelWidth * scale
        val playerWidth = ((maxWidth - labelWidth) / game.players.size).coerceAtLeast(MinPlayerWidth * scale)
        val sideways = rememberScrollState()
        val list = rememberLazyListState()

        LaunchedEffect(game.rounds.size) {
            if (game.rounds.isNotEmpty()) list.animateScrollToItem(game.rounds.lastIndex)
        }

        val nameHeight = if (compact) 28.dp else CellHeight
        val totalHeight = if (compact) 36.dp else CellHeight

        Column {
            BoardRow("", labelWidth, sideways, nameHeight) {
                game.players.forEach { player ->
                    CellText(
                        player.name,
                        Modifier.width(playerWidth),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        minHeight = nameHeight,
                    )
                }
            }
            BoardRow(stringResource(Res.string.total), labelWidth, sideways, totalHeight) {
                game.players.forEach { player ->
                    Text(
                        formatScore(game.total(player.id)),
                        modifier = Modifier
                            .width(playerWidth)
                            .padding(horizontal = 4.dp, vertical = if (compact) 0.dp else 8.dp),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        // A shortened number would be wrong, so shrink it instead.
                        autoSize = TextAutoSize.StepBased(
                            minFontSize = 8.sp,
                            maxFontSize = MaterialTheme.typography.headlineSmall.fontSize,
                        ),
                    )
                }
            }
            HorizontalDivider(thickness = 2.dp, color = MaterialTheme.colorScheme.outline)

            if (game.rounds.isEmpty()) {
                Hint(stringResource(Res.string.no_rounds))
            } else {
                LazyColumn(state = list) {
                    itemsIndexed(game.rounds, key = { _, round -> round.id }) { index, round ->
                        RoundRow(
                            number = index + 1,
                            round = round,
                            players = game.players,
                            labelWidth = labelWidth,
                            playerWidth = playerWidth,
                            sideways = sideways,
                            onEditScore = onEditScore,
                            onDeleteRound = onDeleteRound,
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun RoundRow(
    number: Int,
    round: Round,
    players: List<Player>,
    labelWidth: Dp,
    playerWidth: Dp,
    sideways: ScrollState,
    onEditScore: (Round, Player) -> Unit,
    onDeleteRound: (Round) -> Unit,
) {
    val deleteLabel = stringResource(Res.string.delete_round)
    BoardRow(
        label = stringResource(Res.string.round_label, number),
        labelWidth = labelWidth,
        sideways = sideways,
        // A plain tap on the label also offers to delete, for people who don't find the long press.
        labelModifier = Modifier.combinedClickable(
            onClickLabel = deleteLabel,
            onLongClickLabel = deleteLabel,
            onLongClick = { onDeleteRound(round) },
            onClick = { onDeleteRound(round) },
        ),
    ) {
        players.forEach { player ->
            CellText(
                round.scores[player.id]?.let { formatScore(it.toLong()) } ?: "–",
                Modifier
                    .combinedClickable(
                        onLongClickLabel = deleteLabel,
                        onLongClick = { onDeleteRound(round) },
                        onClick = { onEditScore(round, player) },
                    )
                    .width(playerWidth),
                shrink = true,
            )
        }
    }
}

@Composable
private fun BoardRow(
    label: String,
    labelWidth: Dp,
    sideways: ScrollState,
    minHeight: Dp = CellHeight,
    labelModifier: Modifier = Modifier,
    cells: @Composable RowScope.() -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        CellText(
            label,
            labelModifier.width(labelWidth),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            minHeight = minHeight,
        )
        Row(
            Modifier.weight(1f).horizontalScroll(sideways),
            verticalAlignment = Alignment.CenterVertically,
            content = cells,
        )
    }
}

@Composable
private fun CellText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurface,
    shrink: Boolean = false,
    minHeight: Dp = CellHeight,
) {
    Box(modifier.heightIn(min = minHeight), contentAlignment = Alignment.Center) {
        Text(
            text,
            modifier = Modifier.padding(horizontal = 4.dp),
            style = MaterialTheme.typography.titleMedium,
            color = color,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = if (shrink) TextOverflow.Clip else TextOverflow.Ellipsis,
            autoSize = if (shrink) {
                TextAutoSize.StepBased(8.sp, MaterialTheme.typography.titleMedium.fontSize)
            } else {
                null
            },
        )
    }
}

@Composable
private fun Hint(text: String) {
    Text(
        text,
        modifier = Modifier.fillMaxWidth().padding(32.dp),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )
}
