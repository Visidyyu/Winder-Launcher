package com.biasense.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import kotlin.math.abs

private fun hashSeed(name: String): Int {
    var hash = 0
    for (c in name) {
        hash = c.code + ((hash shl 5) - hash)
    }
    return hash
}

private fun hslToColor(h: Float, s: Float, l: Float): Color {
    val hh = ((h % 360f) + 360f) % 360f / 360f
    val q = if (l < 0.5f) l * (1 + s) else l + s - l * s
    val p = 2 * l - q
    fun hue2rgb(t: Float): Float {
        var tt = t
        if (tt < 0) tt += 1f
        if (tt > 1) tt -= 1f
        return when {
            tt < 1 / 6f -> p + (q - p) * 6 * tt
            tt < 0.5f -> q
            tt < 2 / 3f -> p + (q - p) * (2 / 3f - tt) * 6
            else -> p
        }
    }
    val r = hue2rgb(hh + 1 / 3f)
    val g = hue2rgb(hh)
    val b = hue2rgb(hh - 1 / 3f)
    return Color(r.coerceIn(0f, 1f), g.coerceIn(0f, 1f), b.coerceIn(0f, 1f))
}

@Composable
fun GitHubIdenticon(
    seed: String,
    size: Dp,
    modifier: Modifier = Modifier
) {
    val hash = remember(seed) { hashSeed(if (seed.isBlank()) "default" else seed) }
    val color = remember(seed) {
        val h = abs(hash % 360).toFloat()
        hslToColor(h, 0.5f, 0.5f)
    }
    Canvas(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.24f))
    ) {
        val cell = this.size.minDimension / 5f
        for (i in 0 until 15) {
            if (((hash shr i) and 1) == 0) continue
            val x = i / 3
            val y = i % 3
            val cols = listOf(x, 4 - x)
            for (cx in cols) {
                drawRect(
                    color = color,
                    topLeft = Offset(cx * cell, y * cell),
                    size = Size(cell, cell)
                )
            }
        }
    }
}
