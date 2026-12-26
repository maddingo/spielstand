package no.maddin.spielstand

import kotlinx.serialization.Serializable

@Serializable
data class Player(val id: Int, val name: String)

/** Scores by player id. A player without an entry was left blank. */
@Serializable
data class Round(val id: Int, val scores: Map<Int, Int> = emptyMap())

/** One game. Every change returns a new copy; invalid changes return the same game. */
@Serializable
data class Game(
    val id: String,
    val players: List<Player> = emptyList(),
    val rounds: List<Round> = emptyList(),
    /** Next free id for players and rounds, never reused. */
    val nextId: Int = 1,
    /** The round being entered. Saved with the game, so nothing typed is lost when the app is closed. */
    val draft: RoundDraft? = null,
) {
    fun total(playerId: Int): Long = rounds.sumOf { (it.scores[playerId] ?: 0).toLong() }

    fun hasScores(playerId: Int): Boolean = rounds.any { playerId in it.scores }

    fun addPlayer(name: String): Game {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return this
        return copy(players = players + Player(nextId, trimmed), nextId = nextId + 1)
    }

    fun renamePlayer(playerId: Int, name: String): Game {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return this
        return copy(players = players.map { if (it.id == playerId) it.copy(name = trimmed) else it })
    }

    /** Moves a player [by] places; negative is towards the front. */
    fun movePlayer(playerId: Int, by: Int): Game {
        val from = players.indexOfFirst { it.id == playerId }
        val to = from + by
        if (from == -1 || to !in players.indices) return this
        val reordered = players.toMutableList()
        reordered.add(to, reordered.removeAt(from))
        return copy(players = reordered)
    }

    /** Removes a player with their scores, and any round that is empty as a result. */
    fun removePlayer(playerId: Int): Game = copy(
        players = players.filterNot { it.id == playerId },
        rounds = rounds.mapNotNull { round ->
            val remaining = round.copy(scores = round.scores - playerId)
            remaining.takeUnless { it.scores.isEmpty() && playerId in round.scores }
        },
    )

    /** Opens a round for entry, or continues the one already begun. */
    fun startRound(): Game {
        val ids = players.map { it.id }
        return copy(draft = draft?.withPlayers(ids) ?: RoundDraft.start(ids))
    }

    fun editDraft(change: (RoundDraft) -> RoundDraft): Game = copy(draft = draft?.let(change))

    /** Turns the round being entered into a real one. Without any scores it stays open. */
    fun saveDraft(): Game {
        val added = addRound(draft?.scores.orEmpty())
        return if (added == this) this else added.copy(draft = null)
    }

    fun addRound(scores: Map<Int, Int>): Game {
        val known = scores.filterKeys(::hasPlayer)
        if (known.isEmpty()) return this
        return copy(rounds = rounds + Round(nextId, known), nextId = nextId + 1)
    }

    /** Changes one score; null makes it blank. */
    fun setScore(roundId: Int, playerId: Int, score: Int?): Game {
        if (!hasPlayer(playerId)) return this
        return copy(
            rounds = rounds.map { round ->
                when {
                    round.id != roundId -> round
                    score == null -> round.copy(scores = round.scores - playerId)
                    else -> round.copy(scores = round.scores + (playerId to score))
                }
            },
        )
    }

    fun deleteRound(roundId: Int): Game = copy(rounds = rounds.filterNot { it.id == roundId })

    /** A new game with the same players and no scores. */
    fun restarted(newId: String): Game = copy(id = newId, rounds = emptyList(), draft = null)

    private fun hasPlayer(playerId: Int) = players.any { it.id == playerId }
}
