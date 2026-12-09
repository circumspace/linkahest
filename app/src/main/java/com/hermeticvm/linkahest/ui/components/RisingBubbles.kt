package com.hermeticvm.linkahest.ui.components

import android.provider.Settings
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private class Bubble(
    val periodSeconds: Float,
    val phase: Float,
    val radius: Float,
    val wobble: Float,
    val wobbleCycles: Float,
    val drift: Float,
    val seed: Float
)

private fun bubbles(count: Int): List<Bubble> {
    val random = Random(7)
    return List(count) { index ->
        Bubble(
            periodSeconds = 5.5f + random.nextFloat() * 3f,
            phase = index.toFloat() / count + random.nextFloat() * 0.08f,
            radius = 1.8f + random.nextFloat() * 2.4f,
            wobble = 2f + random.nextFloat() * 4f,
            wobbleCycles = 0.8f + random.nextFloat() * 1.2f,
            drift = (random.nextFloat() - 0.5f) * 24f,
            seed = random.nextFloat() * 2f * PI.toFloat()
        )
    }
}

@Composable
private fun animationsEnabled(): Boolean {
    val resolver = LocalContext.current.contentResolver
    return remember(resolver) {
        Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) != 0f
    }
}

@Composable
fun RisingBubbles(
    origin: Offset,
    rise: Dp,
    modifier: Modifier = Modifier,
    count: Int = 4,
    fill: Color = Color(0xFFC084FC),
    rim: Color = Color(0xFFE9D5FF)
) {
    if (!animationsEnabled()) return

    val field = remember(count) { bubbles(count) }
    val seconds by produceState(0f) {
        val start = withFrameNanos { it }
        while (true) {
            withFrameNanos { value = (it - start) / 1_000_000_000f }
        }
    }

    Canvas(modifier = modifier) {
        val risePx = rise.toPx()
        val unit = 1.dp.toPx()
        field.forEach { bubble ->
            val progress = ((seconds / bubble.periodSeconds) + bubble.phase) % 1f
            val alpha = when {
                progress < 0.12f -> progress / 0.12f
                progress > 0.45f -> (1f - progress) / 0.55f
                else -> 1f
            }
            val sway = sin(progress * bubble.wobbleCycles * 2f * PI.toFloat() + bubble.seed) *
                bubble.wobble * progress
            val center = Offset(
                x = origin.x + (sway + bubble.drift * progress) * unit,
                y = origin.y - progress * risePx
            )
            val radius = bubble.radius * unit * (0.55f + 0.45f * progress)
            drawCircle(color = fill.copy(alpha = 0.3f * alpha), radius = radius, center = center)
            drawCircle(
                color = rim.copy(alpha = 0.5f * alpha),
                radius = radius,
                center = center,
                style = Stroke(width = 0.8f * unit)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.4f * alpha),
                radius = radius * 0.28f,
                center = center + Offset(-radius * 0.35f, -radius * 0.35f)
            )
        }
    }
}
