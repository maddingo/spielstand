package no.maddin.spielstand

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GraphScaleTest {
    @Test
    fun runningTotalsStartAtZeroAndStayLevelForBlanks() {
        val game = Game("g").addPlayer("Anna").addPlayer("Ben")
            .addRound(mapOf(1 to 10, 2 to -5)).addRound(mapOf(2 to 7)).addRound(mapOf(1 to 3))
        assertEquals(listOf(0L, 10L, 10L, 13L), game.runningTotals(1))
        assertEquals(listOf(0L, -5L, 2L, 2L), game.runningTotals(2))
        assertEquals(game.total(1), game.runningTotals(1).last())
    }

    @Test
    fun scaleUsesRoundNumbersAndIncludesZero() {
        assertEquals(listOf(0L, 20L, 40L, 60L, 80L, 100L), GraphScale.of(listOf(45, 83), 5).ticks)
        assertEquals(listOf(-50L, 0L, 50L, 100L), GraphScale.of(listOf(-12, 83), 4).ticks)
        assertEquals(listOf(-10L, -5L, 0L), GraphScale.of(listOf(-3, -8), 2).ticks)
    }

    @Test
    fun scaleCoversEveryTotal() {
        val cases = listOf(
            listOf(0L), listOf(1L), listOf(-1L), listOf(2_999_997L, -2_999_997L), listOf(7L, -900_000_000_000L),
        )
        for (totals in cases) for (steps in 1..8) {
            val scale = GraphScale.of(totals, steps)
            assertTrue(0L in scale.ticks, "$totals $steps")
            assertTrue(scale.ticks.size - 1 <= maxOf(steps, 2), "$totals $steps")
            totals.forEach { assertTrue(scale.fraction(it) in 0f..1f, "$totals $steps") }
        }
    }

    @Test
    fun roundLabelsAreThinnedOut() {
        assertEquals(1, roundLabelStep(rounds = 5, maxLabels = 8))
        assertEquals(5, roundLabelStep(rounds = 20, maxLabels = 8))
        assertEquals(50, roundLabelStep(rounds = 200, maxLabels = 4))
    }

    @Test
    fun namesThatWouldTouchAreLeftOut() {
        assertEquals(setOf(0, 2), labelsThatFit(listOf(10f, 15f, 40f), height = 12f))
        assertEquals(setOf(1), labelsThatFit(listOf(5f, 0f), height = 12f))
    }
}
