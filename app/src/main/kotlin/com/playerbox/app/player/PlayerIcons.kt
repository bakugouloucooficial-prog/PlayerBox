package com.playerbox.app.player

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke

// Ícones próprios do player. Coordenadas de 0 a 1 dentro do espaço do ícone.

private fun DrawScope.point(x: Float, y: Float) = Offset(size.width * x, size.height * y)

private fun DrawScope.area(width: Float, height: Float) = Size(size.width * width, size.height * height)

private fun DrawScope.outline() = Stroke(size.minDimension * 0.09f, cap = StrokeCap.Round)

private fun DrawScope.line(x1: Float, y1: Float, x2: Float, y2: Float) =
    drawLine(Color.White, point(x1, y1), point(x2, y2), size.minDimension * 0.09f, StrokeCap.Round)

private fun DrawScope.box(x: Float, y: Float, width: Float, height: Float) =
    drawRoundRect(
        Color.White,
        point(x, y),
        area(width, height),
        CornerRadius(size.minDimension * 0.12f),
        style = outline(),
    )

internal fun DrawScope.speedIcon() {
    drawArc(Color.White, 140f, 260f, false, point(0.08f, 0.10f), area(0.84f, 0.84f), style = outline())
    line(0.50f, 0.54f, 0.70f, 0.34f)
}

internal fun DrawScope.qualityIcon() {
    box(0.06f, 0.18f, 0.88f, 0.64f)
    // letras H e D
    line(0.24f, 0.36f, 0.24f, 0.64f)
    line(0.42f, 0.36f, 0.42f, 0.64f)
    line(0.24f, 0.50f, 0.42f, 0.50f)
    line(0.58f, 0.36f, 0.58f, 0.64f)
    line(0.58f, 0.36f, 0.70f, 0.36f)
    line(0.70f, 0.36f, 0.78f, 0.50f)
    line(0.78f, 0.50f, 0.70f, 0.64f)
    line(0.70f, 0.64f, 0.58f, 0.64f)
}

internal fun DrawScope.lockIcon(open: Boolean) {
    box(0.18f, 0.44f, 0.64f, 0.48f)
    drawArc(Color.White, 180f, 180f, false, point(0.30f, 0.10f), area(0.40f, 0.40f), style = outline())
    line(0.30f, 0.30f, 0.30f, 0.44f)
    if (!open) line(0.70f, 0.30f, 0.70f, 0.44f)
    line(0.50f, 0.62f, 0.50f, 0.74f)
}

internal fun DrawScope.subtitlesIcon() {
    box(0.06f, 0.12f, 0.88f, 0.62f)
    line(0.38f, 0.74f, 0.50f, 0.90f)
    line(0.50f, 0.90f, 0.62f, 0.74f)
    line(0.24f, 0.34f, 0.76f, 0.34f)
    line(0.24f, 0.52f, 0.34f, 0.52f)
    line(0.48f, 0.52f, 0.76f, 0.52f)
}

internal fun DrawScope.fillIcon() {
    box(0.08f, 0.08f, 0.84f, 0.84f)
    line(0.30f, 0.70f, 0.70f, 0.30f)
    line(0.52f, 0.30f, 0.70f, 0.30f)
    line(0.70f, 0.30f, 0.70f, 0.48f)
    line(0.30f, 0.52f, 0.30f, 0.70f)
    line(0.30f, 0.70f, 0.48f, 0.70f)
}

internal fun DrawScope.sunIcon() {
    drawCircle(Color.White, size.minDimension * 0.18f, style = outline())
    line(0.50f, 0.04f, 0.50f, 0.16f)
    line(0.50f, 0.84f, 0.50f, 0.96f)
    line(0.04f, 0.50f, 0.16f, 0.50f)
    line(0.84f, 0.50f, 0.96f, 0.50f)
    line(0.18f, 0.18f, 0.26f, 0.26f)
    line(0.74f, 0.74f, 0.82f, 0.82f)
    line(0.18f, 0.82f, 0.26f, 0.74f)
    line(0.74f, 0.26f, 0.82f, 0.18f)
}

internal fun DrawScope.speakerIcon(muted: Boolean) {
    val body = Path().apply {
        moveTo(size.width * 0.08f, size.height * 0.36f)
        lineTo(size.width * 0.28f, size.height * 0.36f)
        lineTo(size.width * 0.52f, size.height * 0.14f)
        lineTo(size.width * 0.52f, size.height * 0.86f)
        lineTo(size.width * 0.28f, size.height * 0.64f)
        lineTo(size.width * 0.08f, size.height * 0.64f)
        close()
    }
    drawPath(body, Color.White)
    if (muted) {
        line(0.66f, 0.38f, 0.90f, 0.62f)
        line(0.90f, 0.38f, 0.66f, 0.62f)
    } else {
        drawArc(Color.White, -50f, 100f, false, point(0.40f, 0.26f), area(0.44f, 0.48f), style = outline())
    }
}

internal fun DrawScope.episodesIcon() {
    box(0.08f, 0.32f, 0.64f, 0.58f)
    line(0.28f, 0.14f, 0.90f, 0.14f)
    line(0.90f, 0.14f, 0.90f, 0.70f)
}

internal fun DrawScope.nextIcon() {
    val triangle = Path().apply {
        moveTo(size.width * 0.16f, size.height * 0.14f)
        lineTo(size.width * 0.70f, size.height * 0.50f)
        lineTo(size.width * 0.16f, size.height * 0.86f)
        close()
    }
    drawPath(triangle, Color.White, style = outline())
    line(0.86f, 0.14f, 0.86f, 0.86f)
}
