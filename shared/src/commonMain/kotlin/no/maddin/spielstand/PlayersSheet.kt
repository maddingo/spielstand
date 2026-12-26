package no.maddin.spielstand

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import no.maddin.spielstand.resources.Res
import no.maddin.spielstand.resources.add_player
import no.maddin.spielstand.resources.default_player_name
import no.maddin.spielstand.resources.move_down
import no.maddin.spielstand.resources.move_up
import no.maddin.spielstand.resources.players
import no.maddin.spielstand.resources.remove
import no.maddin.spielstand.resources.remove_player
import no.maddin.spielstand.resources.remove_player_detail
import no.maddin.spielstand.resources.remove_player_question
import org.jetbrains.compose.resources.stringResource

/** Add, rename, reorder and remove players. Tap a name to rename. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayersSheet(game: Game, onChange: ((Game) -> Game) -> Unit, onClose: () -> Unit) {
    var adding by rememberSaveable { mutableStateOf(game.players.isEmpty()) }
    var renamingId by rememberSaveable { mutableStateOf<Int?>(null) }
    var removingId by rememberSaveable { mutableStateOf<Int?>(null) }

    ModalBottomSheet(
        onDismissRequest = onClose,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Text(
            stringResource(Res.string.players),
            modifier = Modifier.padding(horizontal = 16.dp),
            style = MaterialTheme.typography.titleLarge,
        )
        LazyColumn(Modifier.weight(1f, fill = false).padding(vertical = 8.dp)) {
            itemsIndexed(game.players, key = { _, player -> player.id }) { index, player ->
                PlayerRow(
                    player = player,
                    isFirst = index == 0,
                    isLast = index == game.players.lastIndex,
                    onRename = { renamingId = player.id },
                    onMove = { by -> onChange { it.movePlayer(player.id, by) } },
                    onRemove = {
                        if (game.hasScores(player.id)) {
                            removingId = player.id
                        } else {
                            onChange { it.removePlayer(player.id) }
                        }
                    },
                )
            }
        }
        Button(
            onClick = { adding = true },
            modifier = Modifier.fillMaxWidth().padding(16.dp).heightIn(min = 56.dp),
        ) { Text(stringResource(Res.string.add_player)) }
    }

    if (adding) {
        val fallback = stringResource(Res.string.default_player_name, game.players.size + 1)
        AddPlayerDialog(
            placeholder = fallback,
            onAdd = { name -> onChange { it.addPlayer(name.ifBlank { fallback }) } },
            onDone = { adding = false },
        )
    }
    game.players.firstOrNull { it.id == renamingId }?.let { player ->
        RenamePlayerDialog(
            currentName = player.name,
            onRename = { name ->
                onChange { it.renamePlayer(player.id, name) }
                renamingId = null
            },
            onCancel = { renamingId = null },
        )
    }
    game.players.firstOrNull { it.id == removingId }?.let { player ->
        ConfirmDialog(
            title = stringResource(Res.string.remove_player_question, player.name),
            detail = stringResource(Res.string.remove_player_detail),
            confirm = stringResource(Res.string.remove),
            onConfirm = {
                onChange { it.removePlayer(player.id) }
                removingId = null
            },
            onCancel = { removingId = null },
        )
    }
}

@Composable
private fun PlayerRow(
    player: Player,
    isFirst: Boolean,
    isLast: Boolean,
    onRename: () -> Unit,
    onMove: (Int) -> Unit,
    onRemove: () -> Unit,
) {
    Row(Modifier.fillMaxWidth().padding(end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.weight(1f).clickable(onClick = onRename).heightIn(min = 56.dp).padding(horizontal = 16.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(
                player.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        IconButton(onClick = { onMove(-1) }, enabled = !isFirst) {
            Icon(Icons.Default.KeyboardArrowUp, stringResource(Res.string.move_up, player.name))
        }
        IconButton(onClick = { onMove(1) }, enabled = !isLast) {
            Icon(Icons.Default.KeyboardArrowDown, stringResource(Res.string.move_down, player.name))
        }
        IconButton(onClick = onRemove) {
            Icon(Icons.Default.Delete, stringResource(Res.string.remove_player, player.name))
        }
    }
}
