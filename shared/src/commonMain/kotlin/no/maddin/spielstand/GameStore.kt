package no.maddin.spielstand

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.json.Json
import kotlin.random.Random

/** Where the saved game lives. Each platform supplies its own. */
interface GameStorage {
    /** The saved text, or null if nothing has been saved. */
    fun read(): String?

    /** Replaces the saved text completely, or throws and leaves the old text in place. */
    fun write(text: String)

    /** Moves an unreadable file out of the way without deleting it. */
    fun setAsideDamaged()
}

/** Holds the current game and saves it after every change. Use from the main thread. */
class GameStore(private val storage: GameStorage) {
    private val _game = MutableStateFlow(load())
    val game: StateFlow<Game> = _game.asStateFlow()

    private val _saveFailed = MutableStateFlow(false)
    val saveFailed: StateFlow<Boolean> = _saveFailed.asStateFlow()

    fun update(change: (Game) -> Game) {
        val changed = change(_game.value)
        if (changed == _game.value && !_saveFailed.value) return
        _game.value = changed
        _saveFailed.value = runCatching { storage.write(json.encodeToString(changed)) }.isFailure
    }

    fun newGame() = update { it.restarted(newGameId()) }

    private fun load(): Game = try {
        storage.read()?.let { json.decodeFromString<Game>(it) }
    } catch (_: Exception) {
        runCatching { storage.setAsideDamaged() }
        null
    } ?: Game(newGameId())

    private companion object {
        val json = Json { ignoreUnknownKeys = true }

        fun newGameId(): String = Random.nextBytes(16).toHexString()
    }
}
