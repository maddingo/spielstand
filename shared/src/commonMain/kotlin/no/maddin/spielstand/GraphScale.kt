package no.maddin.spielstand

import kotlin.math.abs

/** A player's total before the first round and after each one. A blank score keeps it level. */
fun Game.runningTotals(playerId: Int): List<Long> =
    rounds.runningFold(0L) { total, round -> total + (round.scores[playerId] ?: 0) }

/** Round values from [first] to [last] that cover all totals and always include zero. */
data class GraphScale(val first: Long, val last: Long, val step: Long) {
    val ticks: List<Long> get() = (first..last step step).toList()

    /** Where a value sits: 0 at the bottom, 1 at the top. */
    fun fraction(value: Long): Float = ((value - first).toDouble() / (last - first)).toFloat()

    companion object {
        fun of(totals: List<Long>, maxSteps: Int): GraphScale {
            val low = minOf(0L, totals.minOrNull() ?: 0L)
            val high = maxOf(0L, totals.maxOrNull() ?: 0L).let { if (it == low) low + 1 else it }
            val step = niceSteps().first { ceilDiv(high, it) + ceilDiv(-low, it) <= maxSteps.coerceAtLeast(2) }
            return GraphScale(-ceilDiv(-low, step) * step, ceilDiv(high, step) * step, step)
        }
    }
}

/** Every how many rounds to print a number below the graph. */
fun roundLabelStep(rounds: Int, maxLabels: Int): Int =
    niceSteps().first { rounds / it <= maxLabels.coerceAtLeast(1) }.toInt()

/**
 * Which line ends can carry a name without names touching. The leaders come first; the others are
 * still listed below the graph.
 */
fun labelsThatFit(positions: List<Float>, height: Float): Set<Int> {
    val placed = mutableSetOf<Int>()
    positions.indices.sortedBy { positions[it] }.forEach { index ->
        if (placed.all { abs(positions[it] - positions[index]) >= height }) placed += index
    }
    return placed
}

/** 1, 2, 5, 10, 20, 50 and so on. */
private fun niceSteps(): Sequence<Long> =
    generateSequence(1L) { it * 10 }.flatMap { sequenceOf(it, it * 2, it * 5) }

private fun ceilDiv(value: Long, by: Long): Long = (value + by - 1) / by
