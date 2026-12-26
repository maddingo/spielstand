package no.maddin.spielstand

import kotlinx.serialization.Serializable
import kotlin.math.absoluteValue

const val MINUS = "−"
private const val MAX_DIGITS = 6

/** Formats a score with a proper minus sign. */
fun formatScore(score: Long): String = if (score < 0) MINUS + score.toString().drop(1) else score.toString()

/** What has been typed on the number pad for one score. */
@Serializable
data class ScoreInput(
    val digits: String = "",
    val negative: Boolean = false,
    /** True for a score that was already there: the first digit typed replaces it. */
    val replaceOnDigit: Boolean = false,
) {
    val value: Int? get() = digits.toIntOrNull()?.let { if (negative) -it else it }

    val text: String get() = (if (negative) MINUS else "") + digits

    fun digit(digit: Int): ScoreInput {
        if (replaceOnDigit) return ScoreInput(digits = digit.toString())
        if (digits == "0") return copy(digits = digit.toString())
        if (digits.length >= MAX_DIGITS) return this
        return copy(digits = digits + digit)
    }

    fun backspace(): ScoreInput {
        val shorter = digits.dropLast(1)
        return ScoreInput(digits = shorter, negative = negative && shorter.isNotEmpty())
    }

    fun toggleSign(): ScoreInput = copy(negative = !negative, replaceOnDigit = false)

    companion object {
        fun of(score: Int?): ScoreInput =
            if (score == null) {
                ScoreInput()
            } else {
                ScoreInput(score.absoluteValue.toString(), negative = score < 0, replaceOnDigit = true)
            }
    }
}
