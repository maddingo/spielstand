package no.maddin.spielstand

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

// Not in the small Material icon set.

val GraphIcon: ImageVector by lazy {
    icon("Graph") {
        path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(3f, 17f)
            lineTo(9f, 11f)
            lineTo(13f, 15f)
            lineTo(21f, 6f)
        }
    }
}

val TableIcon: ImageVector by lazy {
    icon("Table") {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
            box(3f, 4f, 21f, 20f)
            box(5f, 6f, 9f, 10f)
            box(11f, 6f, 19f, 10f)
            box(5f, 12f, 9f, 18f)
            box(11f, 12f, 19f, 18f)
        }
    }
}

private fun icon(name: String, content: ImageVector.Builder.() -> Unit): ImageVector =
    ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply(content).build()

private fun PathBuilder.box(left: Float, top: Float, right: Float, bottom: Float) {
    moveTo(left, top)
    horizontalLineTo(right)
    verticalLineTo(bottom)
    horizontalLineTo(left)
    close()
}
