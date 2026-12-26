package no.maddin.spielstand

import kotlinx.serialization.Serializable

/** A round being entered, one player at a time. */
@Serializable
data class RoundDraft(
    val playerIds: List<Int>,
    val index: Int = 0,
    val inputs: Map<Int, ScoreInput> = emptyMap(),
) {
    val currentPlayer: Int? get() = playerIds.getOrNull(index)
    val currentInput: ScoreInput get() = inputOf(currentPlayer)
    val isLast: Boolean get() = index >= playerIds.lastIndex

    val scores: Map<Int, Int>
        get() = buildMap { inputs.forEach { (player, input) -> input.value?.let { put(player, it) } } }
    val hasScores: Boolean get() = scores.isNotEmpty()

    fun inputOf(playerId: Int?): ScoreInput = inputs[playerId] ?: ScoreInput()

    fun edit(change: (ScoreInput) -> ScoreInput): RoundDraft {
        val player = currentPlayer ?: return this
        return copy(inputs = inputs + (player to change(currentInput)))
    }

    fun next(): RoundDraft = goTo(index + 1)

    fun previous(): RoundDraft = goTo(index - 1)

    /** Moves to another player. A score already typed there is replaced by the next digit. */
    fun goTo(newIndex: Int): RoundDraft {
        if (newIndex !in playerIds.indices || newIndex == index) return this
        val player = playerIds[newIndex]
        val input = inputs[player] ?: return copy(index = newIndex)
        return copy(index = newIndex, inputs = inputs + (player to ScoreInput.of(input.value)))
    }

    /** Keeps the draft in step with players added, removed or reordered since it was started. */
    fun withPlayers(ids: List<Int>): RoundDraft = RoundDraft(
        playerIds = ids,
        index = ids.indexOf(currentPlayer).coerceAtLeast(0),
        inputs = inputs.filterKeys { it in ids },
    )

    companion object {
        fun start(playerIds: List<Int>) = RoundDraft(playerIds)
    }
}
