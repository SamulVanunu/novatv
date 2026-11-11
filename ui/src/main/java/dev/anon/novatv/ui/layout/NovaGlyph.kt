package dev.anon.novatv.ui.layout

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Sekme glifleri: beş tür ikon geometrisi. */
enum class NovaGlyph {
    Live,
    Guide,
    Library,
    Recordings,
    More
}

/**
 * Glif ikonu: seçime göre dolu veya kontur çizim.
 *
 * @param glyph Çizilecek glif türü
 * @param selected Seçili ise doldurulur, değilse kontur
 * @param contentColor Çizim rengi
 * @param modifier Ek düzenleyici
 */
@Composable
fun NovaGlyphIcon(
    glyph: NovaGlyph,
    selected: Boolean,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(20.dp)) {
        when (glyph) {
            NovaGlyph.Live -> drawLive(contentColor, selected)
            NovaGlyph.Guide -> drawGuide(contentColor, selected)
            NovaGlyph.Library -> drawLibrary(contentColor, selected)
            NovaGlyph.Recordings -> drawRecordings(contentColor, selected)
            NovaGlyph.More -> drawMore(contentColor, selected)
        }
    }
}

/** Live: yayın dalgası — ortada 4 dp dolu daire, iki yanında yay. */
private fun DrawScope.drawLive(color: Color, selected: Boolean) {
    val centerX = size.width / 2f
    val centerY = size.height / 2f
    val centerRadius = 4.dp.toPx() / 2f

    // Ortadaki dolu daire (her zaman dolu)
    drawCircle(
        color = color,
        radius = centerRadius,
        center = Offset(centerX, centerY),
    )

    // Yanlar: yay çizimi (kontur veya dolu)
    val arcRadius = size.width * 0.3f
    val strokeWidth = 1.6.dp.toPx()

    // Sol yay
    drawArc(
        color = color,
        startAngle = 90f,
        sweepAngle = 180f,
        useCenter = selected,
        topLeft = Offset(centerX - arcRadius * 2f, centerY - arcRadius),
        size = Size(arcRadius * 2f, arcRadius * 2f),
        style = if (selected) Fill else Stroke(width = strokeWidth),
    )

    // Sağ yay
    drawArc(
        color = color,
        startAngle = -90f,
        sweepAngle = 180f,
        useCenter = selected,
        topLeft = Offset(centerX, centerY - arcRadius),
        size = Size(arcRadius * 2f, arcRadius * 2f),
        style = if (selected) Fill else Stroke(width = strokeWidth),
    )
}

/** Guide: 3×2 ızgara, 1.6 dp kontur, üst sıra dolu. */
private fun DrawScope.drawGuide(color: Color, selected: Boolean) {
    val strokeWidth = 1.6.dp.toPx()
    val cols = 3
    val rows = 2
    val cellWidth = size.width / cols
    val cellHeight = size.height / rows
    val gap = strokeWidth

    for (row in 0 until rows) {
        for (col in 0 until cols) {
            val left = col * cellWidth + gap / 2
            val top = row * cellHeight + gap / 2
            val width = cellWidth - gap
            val height = cellHeight - gap

            // Üst sıra veya seçiliyse dolu, yoksa kontur
            val shouldFill = selected || row == 0
            drawRect(
                color = color,
                topLeft = Offset(left, top),
                size = Size(width, height),
                style = if (shouldFill) Fill else Stroke(width = strokeWidth),
            )
        }
    }
}

/** Library: film şeridi — yuvarlatılmış dikdörtgen + iki yan delik. */
private fun DrawScope.drawLibrary(color: Color, selected: Boolean) {
    val strokeWidth = 1.6.dp.toPx()
    val cornerRadius = 2.dp.toPx()

    // Ana dikdörtgen
    val mainRect = Rect(
        left = size.width * 0.1f,
        top = size.height * 0.15f,
        right = size.width * 0.9f,
        bottom = size.height * 0.85f,
    )

    val path = Path().apply {
        addRoundRect(
            androidx.compose.ui.geometry.RoundRect(
                rect = mainRect,
                radiusX = cornerRadius,
                radiusY = cornerRadius,
            )
        )
    }

    drawPath(
        path = path,
        color = color,
        style = if (selected) Fill else Stroke(width = strokeWidth),
    )

    // Yan delikler (her zaman açık)
    val holeRadius = 1.5.dp.toPx()
    val holeY = size.height / 2f

    // Sol delik
    drawCircle(
        color = color,
        radius = holeRadius,
        center = Offset(mainRect.left, holeY),
        style = if (selected) Fill else Stroke(width = strokeWidth * 0.8f),
    )

    // Sağ delik
    drawCircle(
        color = color,
        radius = holeRadius,
        center = Offset(mainRect.right, holeY),
        style = if (selected) Fill else Stroke(width = strokeWidth * 0.8f),
    )
}

/** Recordings: içi boş daire + ortada 5 dp dolu daire. */
private fun DrawScope.drawRecordings(color: Color, selected: Boolean) {
    val centerX = size.width / 2f
    val centerY = size.height / 2f
    val strokeWidth = 1.6.dp.toPx()

    // Dış daire (kontur veya dolu)
    val outerRadius = size.width * 0.4f
    drawCircle(
        color = color,
        radius = outerRadius,
        center = Offset(centerX, centerY),
        style = if (selected) Fill else Stroke(width = strokeWidth),
    )

    // İç dolu daire (kayıt noktası, her zaman dolu)
    val innerRadius = 5.dp.toPx() / 2f
    drawCircle(
        color = color,
        radius = innerRadius,
        center = Offset(centerX, centerY),
    )
}

/** More: üç 3 dp dolu daire, yatay. */
private fun DrawScope.drawMore(color: Color, selected: Boolean) {
    val centerY = size.height / 2f
    val dotRadius = (3.dp.toPx() / 2f) * (if (selected) 1.3f else 1f)
    val spacing = size.width / 4f

    // 3 yatay nokta
    for (i in 0..2) {
        val x = spacing * (i + 0.5f)
        drawCircle(
            color = color,
            radius = dotRadius,
            center = Offset(x, centerY),
        )
    }
}
