package no.maddin.spielstand

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import no.maddin.spielstand.resources.Res
import no.maddin.spielstand.resources.backspace
import no.maddin.spielstand.resources.change_sign
import no.maddin.spielstand.resources.next
import no.maddin.spielstand.resources.previous
import no.maddin.spielstand.resources.round_title
import no.maddin.spielstand.resources.save
import no.maddin.spielstand.resources.save_round
import org.jetbrains.compose.resources.stringResource

@Composable
fun NewRoundSheet(
    game: Game,
    compact: Boolean,
    draft: RoundDraft,
    onDraftChange: ((RoundDraft) -> RoundDraft) -> Unit,
    onSave: () -> Unit,
    onClose: () -> Unit,
) {
    EntrySheet(
        title = stringResource(Res.string.round_title, game.rounds.size + 1),
        compact = compact,
        onInput = { change -> onDraftChange { it.edit(change) } },
        onClose = onClose,
        score = {
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                draft.playerIds.forEachIndexed { index, id ->
                    val score = draft.inputOf(id).value?.let { "  " + formatScore(it.toLong()) }.orEmpty()
                    FilterChip(
                        selected = index == draft.index,
                        onClick = { onDraftChange { it.goTo(index) } },
                        label = { Text(game.nameOf(id) + score, maxLines = 1) },
                    )
                }
            }
            ScoreDisplay(game.nameOf(draft.currentPlayer), draft.currentInput, compact)
        },
        actions = {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { onDraftChange { it.previous() } },
                    enabled = draft.index > 0,
                    modifier = Modifier.weight(1f).heightIn(min = keyHeight(compact)),
                ) { Text(stringResource(Res.string.previous)) }
                Button(
                    onClick = { if (draft.isLast) onSave() else onDraftChange { it.next() } },
                    enabled = !draft.isLast || draft.hasScores,
                    modifier = Modifier.weight(1f).heightIn(min = keyHeight(compact)),
                ) { Text(stringResource(if (draft.isLast) Res.string.save_round else Res.string.next)) }
            }
        },
    )
}

@Composable
fun EditScoreSheet(
    game: Game,
    compact: Boolean,
    overlay: Overlay.EditScore,
    onInputChange: (ScoreInput) -> Unit,
    onSave: () -> Unit,
    onClose: () -> Unit,
) {
    val number = game.rounds.indexOfFirst { it.id == overlay.roundId } + 1
    EntrySheet(
        title = stringResource(Res.string.round_title, number),
        compact = compact,
        onInput = { change -> onInputChange(change(overlay.input)) },
        onClose = onClose,
        score = { ScoreDisplay(game.nameOf(overlay.playerId), overlay.input, compact) },
        actions = {
            Button(onClick = onSave, modifier = Modifier.fillMaxWidth().heightIn(min = keyHeight(compact))) {
                Text(stringResource(Res.string.save))
            }
        },
    )
}

private fun keyHeight(compact: Boolean): Dp = if (compact) 48.dp else 56.dp

private fun Game.nameOf(playerId: Int?): String = players.firstOrNull { it.id == playerId }?.name.orEmpty()

/** Score above the keys, or next to them when there is little height. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EntrySheet(
    title: String,
    compact: Boolean,
    onInput: ((ScoreInput) -> ScoreInput) -> Unit,
    onClose: () -> Unit,
    score: @Composable ColumnScope.() -> Unit,
    actions: @Composable ColumnScope.() -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onClose,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        val body = Modifier.verticalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
        if (compact) {
            Row(body, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    SheetTitle(title)
                    score()
                    actions()
                }
                Keypad(compact, onInput, Modifier.weight(1f))
            }
        } else {
            Column(body, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SheetTitle(title)
                score()
                Keypad(compact, onInput)
                actions()
            }
        }
    }
}

@Composable
private fun SheetTitle(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun ScoreDisplay(name: String, input: ScoreInput, compact: Boolean) {
    Column(Modifier.fillMaxWidth()) {
        Text(
            name,
            modifier = Modifier.fillMaxWidth(),
            style = if (compact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            input.text.ifEmpty { "–" },
            modifier = Modifier.fillMaxWidth(),
            style = if (compact) MaterialTheme.typography.displaySmall else MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.Bold,
            color = if (input.text.isEmpty()) {
                MaterialTheme.colorScheme.outline
            } else {
                MaterialTheme.colorScheme.primary
            },
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun Keypad(compact: Boolean, onInput: ((ScoreInput) -> ScoreInput) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 8.dp)) {
        listOf(listOf(1, 2, 3), listOf(4, 5, 6), listOf(7, 8, 9)).forEach { digits ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                digits.forEach { digit ->
                    Key(digit.toString(), compact, Modifier.weight(1f)) { onInput { it.digit(digit) } }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Key("+/−", compact, Modifier.weight(1f), stringResource(Res.string.change_sign)) {
                onInput { it.toggleSign() }
            }
            Key("0", compact, Modifier.weight(1f)) { onInput { it.digit(0) } }
            Key("⌫", compact, Modifier.weight(1f), stringResource(Res.string.backspace)) {
                onInput { it.backspace() }
            }
        }
    }
}

@Composable
private fun Key(
    text: String,
    compact: Boolean,
    modifier: Modifier,
    description: String = text,
    onClick: () -> Unit,
) {
    FilledTonalButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = keyHeight(compact)),
        contentPadding = if (compact) PaddingValues(horizontal = 8.dp) else ButtonDefaults.ContentPadding,
    ) {
        Text(
            text,
            modifier = Modifier.semantics { contentDescription = description },
            style = MaterialTheme.typography.titleLarge,
        )
    }
}
