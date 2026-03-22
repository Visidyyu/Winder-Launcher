package com.biasense.app.ui.text

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import kotlinx.coroutines.delay
import kotlin.random.Random

/** Increments when app language changes — drives scramble-to-final animation. */
val LocalScrambleTick = compositionLocalOf { 0 }

private val scrambleCharset: List<Char> =
    ('0'..'9') + ('a'..'z') + ('A'..'Z') + "!@#$%&*+-=?~^[]{}|/\\".toList()

private fun scrambleChar(seed: Int): Char {
    val r = Random(seed.toLong())
    return scrambleCharset[r.nextInt(scrambleCharset.size)]
}

private fun buildDisplayedString(target: String, progress: Float, tick: Int): String {
    if (target.isEmpty()) return ""
    val revealCount = (progress * target.length).toInt().coerceIn(0, target.length)
    return buildString(target.length) {
        target.forEachIndexed { i, c ->
            when {
                c.isWhitespace() -> append(c)
                i < revealCount -> append(c)
                else -> {
                    val s = tick * 10007 + i * 30011 + (progress * 10000).toInt() * 17
                    append(scrambleChar(s))
                }
            }
        }
    }
}

/**
 * Text that briefly shows random characters and resolves to [text] when [LocalScrambleTick] changes.
 */
@Composable
fun ScrambleText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontStyle: FontStyle? = null,
    fontWeight: FontWeight? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    style: TextStyle = LocalTextStyle.current
) {
    val tick = LocalScrambleTick.current
    var p by remember { mutableFloatStateOf(1f) }
    LaunchedEffect(tick) {
        if (tick == 0) {
            p = 1f
            return@LaunchedEffect
        }
        p = 0f
        val steps = 48
        val totalMs = 1600
        repeat(steps) { i ->
            delay((totalMs / steps).toLong())
            val t = (i + 1) / steps.toFloat()
            // Smoothstep easing (no dependency on Easing invoke quirks)
            val s = t * t * (3f - 2f * t)
            p = s.coerceIn(0f, 1f)
        }
        p = 1f
    }
    val display = buildDisplayedString(text, p, tick)

    Text(
        text = display,
        modifier = modifier,
        color = color,
        fontSize = fontSize,
        fontStyle = fontStyle,
        fontWeight = fontWeight,
        letterSpacing = letterSpacing,
        textAlign = textAlign,
        lineHeight = lineHeight,
        overflow = overflow,
        softWrap = softWrap,
        maxLines = maxLines,
        minLines = minLines,
        style = style
    )
}
