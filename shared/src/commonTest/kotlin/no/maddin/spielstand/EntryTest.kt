package no.maddin.spielstand

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class EntryTest {
    private fun type(vararg digits: Int) = digits.fold(ScoreInput()) { input, d -> input.digit(d) }

    @Test
    fun digitsSignAndBackspace() {
        assertNull(ScoreInput().value)
        assertEquals(120, type(1, 2, 0).value)
        assertEquals(-12, type(1, 2).toggleSign().value)
        assertEquals(12, type(1, 2).toggleSign().toggleSign().value)
        assertEquals(1, type(1, 2).backspace().value)
        assertNull(type(1).backspace().value)
        assertNull(ScoreInput().backspace().value)
    }

    @Test
    fun signCanComeFirst() {
        val minus = ScoreInput().toggleSign()
        assertNull(minus.value)
        assertEquals("−", minus.text)
        assertEquals(-5, minus.digit(5).value)
        assertEquals("", minus.backspace().text)
    }

    @Test
    fun leadingZerosAndLength() {
        assertEquals("5", type(0, 0, 5).text)
        assertEquals(0, type(0).toggleSign().value)
        assertEquals(123456, type(1, 2, 3, 4, 5, 6, 7).value)
    }

    @Test
    fun firstDigitReplacesAnExistingScore() {
        val existing = ScoreInput.of(-42)
        assertEquals(-42, existing.value)
        assertEquals(7, existing.digit(7).value)
        assertEquals(42, existing.toggleSign().value)
        assertEquals(-4, existing.backspace().value)
        assertEquals("", ScoreInput.of(null).text)
    }

    @Test
    fun draftStepsThroughPlayers() {
        var draft = RoundDraft.start(listOf(1, 2, 3))
        assertFalse(draft.hasScores)
        draft = draft.edit { it.digit(4) }.next()
        assertEquals(2, draft.currentPlayer)
        draft = draft.next().edit { it.digit(6) }
        assertTrue(draft.isLast)
        assertEquals(draft, draft.next())
        assertEquals(mapOf(1 to 4, 3 to 6), draft.scores)
        assertEquals(1, draft.previous().previous().previous().currentPlayer)
    }

    @Test
    fun returningToAPlayerReplacesTheirScore() {
        val draft = RoundDraft.start(listOf(1, 2)).edit { it.digit(4) }.next().previous()
        assertEquals(mapOf(1 to 9), draft.edit { it.digit(9) }.scores)
    }

    @Test
    fun draftFollowsPlayerChanges() {
        val draft = RoundDraft.start(listOf(1, 2)).edit { it.digit(4) }.next().edit { it.digit(5) }
        val changed = draft.withPlayers(listOf(3, 1))
        assertEquals(mapOf(1 to 4), changed.scores)
        assertEquals(3, changed.currentPlayer)
        assertEquals(2, draft.withPlayers(listOf(3, 2, 1)).currentPlayer)
        assertNull(draft.withPlayers(emptyList()).currentPlayer)
    }

    @Test
    fun screenStateSurvivesBeingSaved() {
        val state = ScreenState(
            overlay = Overlay.EditScore(roundId = 3, playerId = 1, input = ScoreInput.of(-8)),
            draft = RoundDraft.start(listOf(1, 2)).edit { it.digit(4) }.next(),
        )
        assertEquals(state, ScreenState.decode(state.encode()))
        assertEquals(ScreenState(), ScreenState.decode("nonsense"))
    }
}
