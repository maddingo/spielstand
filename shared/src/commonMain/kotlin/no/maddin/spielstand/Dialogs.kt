package no.maddin.spielstand

import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import no.maddin.spielstand.resources.Res
import no.maddin.spielstand.resources.add
import no.maddin.spielstand.resources.add_player
import no.maddin.spielstand.resources.cancel
import no.maddin.spielstand.resources.done
import no.maddin.spielstand.resources.player_name
import no.maddin.spielstand.resources.rename_player
import no.maddin.spielstand.resources.save
import org.jetbrains.compose.resources.stringResource

@Composable
fun ConfirmDialog(
    title: String,
    detail: String,
    confirm: String,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(title) },
        text = { Text(detail) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(confirm) } },
        dismissButton = { TextButton(onClick = onCancel) { Text(stringResource(Res.string.cancel)) } },
    )
}

/** Stays open after each player, so a whole table can be added in one go. */
@Composable
fun AddPlayerDialog(placeholder: String, onAdd: (String) -> Unit, onDone: () -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    val add = {
        onAdd(name)
        name = ""
    }
    AlertDialog(
        onDismissRequest = onDone,
        title = { Text(stringResource(Res.string.add_player)) },
        text = { NameField(name, { name = it }, placeholder, ImeAction.Next, add) },
        confirmButton = { TextButton(onClick = add) { Text(stringResource(Res.string.add)) } },
        dismissButton = {
            TextButton(
                onClick = {
                    if (name.isNotBlank()) add()
                    onDone()
                },
            ) { Text(stringResource(Res.string.done)) }
        },
    )
}

@Composable
fun RenamePlayerDialog(currentName: String, onRename: (String) -> Unit, onCancel: () -> Unit) {
    var name by rememberSaveable { mutableStateOf(currentName) }
    val save = { if (name.isNotBlank()) onRename(name) }
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(stringResource(Res.string.rename_player)) },
        text = { NameField(name, { name = it }, currentName, ImeAction.Done, save) },
        confirmButton = {
            TextButton(onClick = save, enabled = name.isNotBlank()) { Text(stringResource(Res.string.save)) }
        },
        dismissButton = { TextButton(onClick = onCancel) { Text(stringResource(Res.string.cancel)) } },
    )
}

@Composable
private fun NameField(
    name: String,
    onNameChange: (String) -> Unit,
    placeholder: String,
    imeAction: ImeAction,
    onSubmit: () -> Unit,
) {
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    OutlinedTextField(
        value = name,
        onValueChange = onNameChange,
        modifier = Modifier.focusRequester(focus),
        label = { Text(stringResource(Res.string.player_name)) },
        placeholder = { Text(placeholder) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Words,
            imeAction = imeAction,
        ),
        keyboardActions = KeyboardActions(onAny = { onSubmit() }),
    )
}
