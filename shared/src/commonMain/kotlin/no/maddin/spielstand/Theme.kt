package no.maddin.spielstand

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// A classroom board: chalk on green in the dark, green ink on paper in the light.
private val Board = Color(0xFF16241E)
private val BoardRaised = Color(0xFF20332B)
private val BoardHigh = Color(0xFF2A4137)
private val Chalk = Color(0xFFEFF3EC)
private val ChalkDust = Color(0xFFB4C4BA)
private val YellowChalk = Color(0xFFF3D36B)

private val Paper = Color(0xFFF8FAF7)
private val PaperShade = Color(0xFFEBF1EC)
private val PaperDeep = Color(0xFFDDE7DF)
private val Ink = Color(0xFF17231D)
private val InkSoft = Color(0xFF4A5B52)
private val BoardGreen = Color(0xFF1F6048)

private val DarkColors = darkColorScheme(
    primary = YellowChalk,
    onPrimary = Color(0xFF2B2300),
    primaryContainer = Color(0xFF4D4212),
    onPrimaryContainer = Color(0xFFFFE9A3),
    secondaryContainer = BoardHigh,
    onSecondaryContainer = Chalk,
    background = Board,
    onBackground = Chalk,
    surface = Board,
    onSurface = Chalk,
    surfaceVariant = BoardRaised,
    onSurfaceVariant = ChalkDust,
    surfaceContainerLow = BoardRaised,
    surfaceContainer = BoardRaised,
    surfaceContainerHigh = BoardHigh,
    surfaceContainerHighest = BoardHigh,
    outline = Color(0xFF7F9288),
    outlineVariant = Color(0xFF3A5147),
)

private val LightColors = lightColorScheme(
    primary = BoardGreen,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC5E6D6),
    onPrimaryContainer = Color(0xFF062A1C),
    secondaryContainer = PaperDeep,
    onSecondaryContainer = Ink,
    background = Paper,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceVariant = PaperShade,
    onSurfaceVariant = InkSoft,
    surfaceContainerLow = Paper,
    surfaceContainer = PaperShade,
    surfaceContainerHigh = PaperShade,
    surfaceContainerHighest = PaperDeep,
    outline = Color(0xFF6E7F76),
    outlineVariant = Color(0xFFC6D2CA),
)

// One colour per player, in this order. Neighbours stay apart for colour-blind eyes, and both sets were
// checked against Paper and Board; check again before changing a colour or the order.
private val LightSeries = listOf(
    Color(0xFF257DE0), Color(0xFFF47230), Color(0xFF00B894), Color(0xFFF2A600),
    Color(0xFFEE7FAC), Color(0xFF008A17), Color(0xFF6A4CE2), Color(0xFFEC4647),
)
private val DarkSeries = listOf(
    Color(0xFF338CED), Color(0xFFE76624), Color(0xFF00A888), Color(0xFFD28E05),
    Color(0xFFE24D8B), Color(0xFF0AAC23), Color(0xFF9887EF), Color(0xFFEB6263),
)

@Composable
fun seriesColors(): List<Color> = if (isSystemInDarkTheme()) DarkSeries else LightSeries

@Composable
fun SpielstandTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        content = content,
    )
}
