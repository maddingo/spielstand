package no.maddin.spielstand

import kotlinx.serialization.SerializationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** What is open on top of the scoreboard. */
@Serializable
sealed interface Overlay {
    @Serializable
    data object NewRound : Overlay

    @Serializable
    data class EditScore(val roundId: Int, val playerId: Int, val input: ScoreInput) : Overlay

    @Serializable
    data class DeleteRound(val roundId: Int) : Overlay

    @Serializable
    data object Players : Overlay

    @Serializable
    data object NewGame : Overlay
}

/** Screen state that must survive rotation and Android closing the app in the background. */
@Serializable
data class ScreenState(
    val overlay: Overlay? = null,
    /** Kept when the number pad is closed, so nothing typed is lost. */
    val draft: RoundDraft? = null,
) {
    fun encode(): String = Json.encodeToString(this)

    companion object {
        fun decode(text: String): ScreenState = try {
            Json.decodeFromString(text)
        } catch (_: SerializationException) {
            ScreenState()
        }
    }
}
