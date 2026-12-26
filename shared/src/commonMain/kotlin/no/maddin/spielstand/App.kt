package no.maddin.spielstand

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import no.maddin.spielstand.resources.Res
import no.maddin.spielstand.resources.add_players
import no.maddin.spielstand.resources.add_round
import no.maddin.spielstand.resources.app_name
import no.maddin.spielstand.resources.delete_round
import no.maddin.spielstand.resources.delete_round_detail
import no.maddin.spielstand.resources.delete_round_question
import no.maddin.spielstand.resources.new_game
import no.maddin.spielstand.resources.new_game_confirm
import no.maddin.spielstand.resources.new_game_detail
import no.maddin.spielstand.resources.new_game_question
import no.maddin.spielstand.resources.players
import no.maddin.spielstand.resources.save_failed
import org.jetbrains.compose.resources.stringResource

private val ScreenStateSaver = Saver<ScreenState, String>(
    save = { it.encode() },
    restore = { ScreenState.decode(it) },
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App(store: GameStore) {
    val game by store.game.collectAsState()
    val saveFailed by store.saveFailed.collectAsState()
    var screen by rememberSaveable(stateSaver = ScreenStateSaver) { mutableStateOf(ScreenState()) }
    val close = { screen = screen.copy(overlay = null) }

    SpielstandTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(stringResource(Res.string.app_name)) },
                    actions = {
                        if (game.rounds.isNotEmpty()) {
                            TextButton(onClick = { screen = screen.copy(overlay = Overlay.NewGame) }) {
                                Text(stringResource(Res.string.new_game))
                            }
                        }
                        IconButton(onClick = { screen = screen.copy(overlay = Overlay.Players) }) {
                            Icon(Icons.Default.Person, stringResource(Res.string.players))
                        }
                    },
                )
            },
            bottomBar = {
                BottomAction(
                    hasPlayers = game.players.isNotEmpty(),
                    onAddPlayers = { screen = screen.copy(overlay = Overlay.Players) },
                    onAddRound = {
                        val ids = game.players.map { it.id }
                        val draft = screen.draft?.withPlayers(ids) ?: RoundDraft.start(ids)
                        screen = ScreenState(Overlay.NewRound, draft)
                    },
                )
            },
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                if (saveFailed) {
                    Text(
                        stringResource(Res.string.save_failed),
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                }
                Scoreboard(
                    game = game,
                    onEditScore = { round, player ->
                        val input = ScoreInput.of(round.scores[player.id])
                        screen = screen.copy(overlay = Overlay.EditScore(round.id, player.id, input))
                    },
                    onDeleteRound = { screen = screen.copy(overlay = Overlay.DeleteRound(it.id)) },
                )
            }
        }

        when (val overlay = screen.overlay) {
            null -> Unit

            Overlay.Players -> PlayersSheet(game = game, onChange = store::update, onClose = close)

            Overlay.NewRound -> screen.draft?.let { draft ->
                NewRoundSheet(
                    game = game,
                    draft = draft,
                    onDraftChange = { screen = screen.copy(draft = it) },
                    onSave = {
                        store.update { it.addRound(draft.scores) }
                        screen = ScreenState()
                    },
                    onClose = close,
                )
            }

            is Overlay.EditScore -> EditScoreSheet(
                game = game,
                overlay = overlay,
                onInputChange = { screen = screen.copy(overlay = overlay.copy(input = it)) },
                onSave = {
                    store.update { it.setScore(overlay.roundId, overlay.playerId, overlay.input.value) }
                    close()
                },
                onClose = close,
            )

            is Overlay.DeleteRound -> ConfirmDialog(
                title = stringResource(
                    Res.string.delete_round_question,
                    game.rounds.indexOfFirst { it.id == overlay.roundId } + 1,
                ),
                detail = stringResource(Res.string.delete_round_detail),
                confirm = stringResource(Res.string.delete_round),
                onConfirm = {
                    store.update { it.deleteRound(overlay.roundId) }
                    close()
                },
                onCancel = close,
            )

            Overlay.NewGame -> ConfirmDialog(
                title = stringResource(Res.string.new_game_question),
                detail = stringResource(Res.string.new_game_detail),
                confirm = stringResource(Res.string.new_game_confirm),
                onConfirm = {
                    store.newGame()
                    screen = ScreenState()
                },
                onCancel = close,
            )
        }
    }
}

@Composable
private fun BottomAction(hasPlayers: Boolean, onAddPlayers: () -> Unit, onAddRound: () -> Unit) {
    Button(
        onClick = if (hasPlayers) onAddRound else onAddPlayers,
        modifier = Modifier.navigationBarsPadding().padding(16.dp).fillMaxWidth(),
    ) {
        Text(
            stringResource(if (hasPlayers) Res.string.add_round else Res.string.add_players),
            modifier = Modifier.padding(vertical = 6.dp),
        )
    }
}
