package com.playerbox.core.design

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import kotlin.random.Random

/** Arte original desenhada pelo app; a cor varia conforme o identificador do título. */
@Composable
fun PosterArt(seed: String, modifier: Modifier = Modifier) {
    Canvas(modifier.clipToBounds()) {
        val hash = seed.hashCode()
        val hue = (hash * 67 + 266).mod(360).toFloat()
        val random = Random(hash)
        val w = size.width
        val h = size.height

        drawRect(
            Brush.verticalGradient(
                0f to Color.hsl(hue, 0.55f, 0.12f),
                0.65f to Color.hsl((hue + 25f) % 360f, 0.70f, 0.42f),
                1f to PbColors.Background,
            ),
        )
        drawCircle(
            color = Color.hsl((hue + 40f) % 360f, 0.95f, 0.78f).copy(alpha = 0.85f),
            radius = size.minDimension * 0.24f,
            center = Offset(w * 0.68f, h * 0.40f),
        )
        listOf(Color(0xFF2A1B4D) to 0.72f, Color(0xFF150F28) to 0.84f).forEach { (color, base) ->
            var x = 0f
            while (x < w) {
                val width = w * (0.05f + random.nextFloat() * 0.06f)
                val top = h * (base - random.nextFloat() * 0.22f)
                drawRect(color, topLeft = Offset(x, top), size = Size(width, h - top))
                x += width * 1.05f
            }
        }
        val figure = Path().apply {
            moveTo(w * 0.665f, h * 0.62f)
            lineTo(w * 0.690f, h * 0.62f)
            lineTo(w * 0.702f, h)
            lineTo(w * 0.652f, h)
            close()
        }
        drawPath(figure, Color(0xFF05030A))
        drawCircle(Color(0xFF05030A), radius = w * 0.015f, center = Offset(w * 0.677f, h * 0.59f))
    }
}
