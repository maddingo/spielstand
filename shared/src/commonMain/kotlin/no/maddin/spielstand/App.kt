package no.maddin.spielstand

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.TextAutoSize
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
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import no.maddin.spielstand.resources.Res
import no.maddin.spielstand.resources.add_players
import no.maddin.spielstand.resources.add_round
import no.maddin.spielstand.resources.delete_round
import no.maddin.spielstand.resources.delete_round_detail
import no.maddin.spielstand.resources.delete_round_question
import no.maddin.spielstand.resources.new_game
import no.maddin.spielstand.resources.new_game_confirm
import no.maddin.spielstand.resources.new_game_detail
import no.maddin.spielstand.resources.new_game_question
import no.maddin.spielstand.resources.players
import no.maddin.spielstand.resources.save_failed
import no.maddin.spielstand.resources.show_graph
import no.maddin.spielstand.resources.show_table
import org.jetbrains.compose.resources.stringResource

/** Below this height, such as a phone on its side, the screens switch to a flatter layout. */
private val CompactHeight = 480.dp

private val ScreenStateSaver = Saver<ScreenState, String>(
    save = { it.encode() },
    restore = { ScreenState.decode(it) },
)

/** [title] is the app's name as the phone shows it. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App(store: GameStore, title: String) {
    val game by store.game.collectAsState()
    val saveFailed by store.saveFailed.collectAsState()
    var screen by rememberSaveable(stateSaver = ScreenStateSaver) { mutableStateOf(ScreenState()) }
    val close = { screen = screen.copy(overlay = null) }
    val showGraph = screen.graph && game.rounds.isNotEmpty()
    val openPlayers = { screen = screen.copy(overlay = Overlay.Players) }
    val addRound = {
        store.update { it.startRound() }
        screen = screen.copy(overlay = Overlay.NewRound)
    }

    SpielstandTheme {
        BoxWithConstraints {
            val compact = maxHeight < CompactHeight

            Scaffold(
                topBar = {
                    TopAppBar(
                        title = {
                            val style = MaterialTheme.typography.titleLarge
                            Text(
                                title,
                                style = style,
                                maxLines = 1,
                                autoSize = TextAutoSize.StepBased(minFontSize = 6.sp, maxFontSize = style.fontSize),
                            )
                        },
                        expandedHeight = if (compact) 48.dp else TopAppBarDefaults.TopAppBarExpandedHeight,
                        actions = {
                            if (game.rounds.isNotEmpty()) {
                                TextButton(onClick = { screen = screen.copy(overlay = Overlay.NewGame) }) {
                                    Text(stringResource(Res.string.new_game))
                                }
                                IconButton(onClick = { screen = screen.copy(graph = !showGraph) }) {
                                    if (showGraph) {
                                        Icon(TableIcon, stringResource(Res.string.show_table))
                                    } else {
                                        Icon(GraphIcon, stringResource(Res.string.show_graph))
                                    }
                                }
                            }
                            IconButton(onClick = openPlayers) {
                                Icon(Icons.Default.Person, stringResource(Res.string.players))
                            }
                            if (compact) {
                                MainAction(
                                    hasPlayers = game.players.isNotEmpty(),
                                    onAddPlayers = openPlayers,
                                    onAddRound = addRound,
                                    modifier = Modifier.padding(horizontal = 8.dp),
                                )
                            }
                        },
                    )
                },
                bottomBar = {
                    if (!compact) {
                        MainAction(
                            hasPlayers = game.players.isNotEmpty(),
                            onAddPlayers = openPlayers,
                            onAddRound = addRound,
                            modifier = Modifier.navigationBarsPadding().padding(16.dp).fillMaxWidth(),
                            textPadding = 6.dp,
                        )
                    }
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
                    if (showGraph && game.players.isNotEmpty()) {
                        Graph(game, compact)
                    } else {
                        Scoreboard(
                            game = game,
                            compact = compact,
                            onEditScore = { round, player ->
                                val input = ScoreInput.of(round.scores[player.id])
                                screen = screen.copy(overlay = Overlay.EditScore(round.id, player.id, input))
                            },
                            onDeleteRound = { screen = screen.copy(overlay = Overlay.DeleteRound(it.id)) },
                        )
                    }
                }
            }

            when (val overlay = screen.overlay) {
                null -> Unit

                Overlay.Players -> PlayersSheet(game = game, onChange = store::update, onClose = close)

                Overlay.NewRound -> game.draft?.let { draft ->
                    NewRoundSheet(
                        game = game,
                        compact = compact,
                        draft = draft,
                        onDraftChange = { change -> store.update { it.editDraft(change) } },
                        onSave = {
                            store.update { it.saveDraft() }
                            close()
                        },
                        onClose = close,
                    )
                }

                is Overlay.EditScore -> EditScoreSheet(
                    game = game,
                    compact = compact,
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
}

@Composable
private fun MainAction(
    hasPlayers: Boolean,
    onAddPlayers: () -> Unit,
    onAddRound: () -> Unit,
    modifier: Modifier,
    textPadding: Dp = 0.dp,
) {
    Button(
        onClick = if (hasPlayers) onAddRound else onAddPlayers,
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = if (textPadding > 0.dp) 8.dp else 0.dp),
    ) {
        Text(
            stringResource(if (hasPlayers) Res.string.add_round else Res.string.add_players),
            modifier = Modifier.padding(vertical = textPadding),
        )
    }
}
