package no.maddin.spielstand

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GameTest {
    private val game = Game(id = "g1").addPlayer("Anna").addPlayer("Ben")
    private val anna = game.players[0].id
    private val ben = game.players[1].id

    @Test
    fun totalsAddUpAndCountBlanksAsZero() {
        val played = game.addRound(mapOf(anna to 10, ben to -5)).addRound(mapOf(anna to 32))
        assertEquals(42L, played.total(anna))
        assertEquals(-5L, played.total(ben))
        assertNull(played.rounds[1].scores[ben])
    }

    @Test
    fun totalsDoNotOverflow() {
        val scores = mapOf(anna to Int.MAX_VALUE)
        assertEquals(2L * Int.MAX_VALUE, game.addRound(scores).addRound(scores).total(anna))
    }

    @Test
    fun lateJoinerHasBlankEarlierRounds() {
        val played = game.addRound(mapOf(anna to 1, ben to 2)).addPlayer("Kari")
        val kari = played.players.last().id
        assertNull(played.rounds[0].scores[kari])
        assertEquals(0L, played.total(kari))
        assertFalse(played.hasScores(kari))
    }

    @Test
    fun namesAreTrimmedAndBlankNamesIgnored() {
        assertEquals("Kari", game.addPlayer("  Kari ").players.last().name)
        assertEquals(game, game.addPlayer("  "))
        assertEquals("Annika", game.renamePlayer(anna, " Annika ").players[0].name)
        assertEquals(game, game.renamePlayer(anna, " "))
    }

    @Test
    fun movingStopsAtTheEnds() {
        assertEquals(listOf(ben, anna), game.movePlayer(anna, 1).players.map { it.id })
        assertEquals(game, game.movePlayer(anna, -1))
        assertEquals(game, game.movePlayer(ben, 1))
        assertEquals(game, game.movePlayer(99, 1))
    }

    @Test
    fun removingAPlayerRemovesTheirScoresAndNeverReusesTheirId() {
        val played = game.addRound(mapOf(anna to 1, ben to 2))
        assertTrue(played.hasScores(ben))
        val after = played.removePlayer(ben)
        assertEquals(mapOf(anna to 1), after.rounds[0].scores)
        assertFalse(after.addPlayer("New").players.any { it.id == ben })
    }

    @Test
    fun roundWithOnlyTheRemovedPlayersScoresIsDropped() {
        val played = game.addRound(mapOf(ben to 2)).addRound(mapOf(anna to 1))
        assertEquals(1, played.removePlayer(ben).rounds.size)
    }

    @Test
    fun emptyRoundsAndUnknownPlayersAreNotAdded() {
        assertEquals(game, game.addRound(emptyMap()))
        assertEquals(game, game.addRound(mapOf(99 to 5)))
    }

    @Test
    fun scoresCanBeChangedAndCleared() {
        val played = game.addRound(mapOf(anna to 1, ben to 2))
        val round = played.rounds[0].id
        assertEquals(7L, played.setScore(round, anna, 7).total(anna))
        assertNull(played.setScore(round, anna, null).rounds[0].scores[anna])
        assertEquals(played, played.setScore(round, 99, 7))
    }

    @Test
    fun deletingARoundUpdatesTotals() {
        val played = game.addRound(mapOf(anna to 1)).addRound(mapOf(anna to 2))
        val after = played.deleteRound(played.rounds[0].id)
        assertEquals(1, after.rounds.size)
        assertEquals(2L, after.total(anna))
    }

    @Test
    fun newGameKeepsPlayersAndClearsScores() {
        val after = game.addRound(mapOf(anna to 1)).restarted("g2")
        assertEquals("g2", after.id)
        assertEquals(game.players, after.players)
        assertTrue(after.rounds.isEmpty())
    }
}
