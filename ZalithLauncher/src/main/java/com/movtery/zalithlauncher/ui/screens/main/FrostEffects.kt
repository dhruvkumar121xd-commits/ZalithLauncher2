/*
 * Frost Nova (Unofficial Modified Version of Zalith Launcher 2), 2026.
 * Licensed under GPL-3.0, see LICENSE.
 */

package com.movtery.zalithlauncher.ui.screens.main

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private class Flake(
    val x: Float,
    val y: Float,
    val radius: Float,
    val speed: Float,
    val phase: Float
)

/** Northern-lights glow and falling snow. Draws only, so touches pass through. */
@Composable
fun FrostEffects(modifier: Modifier = Modifier) {
    val flakes = remember {
        List(60) {
            Flake(
                x = Random.nextFloat(),
                y = Random.nextFloat(),
                radius = 1f + Random.nextFloat() * 2f,
                speed = 0.03f + Random.nextFloat() * 0.07f,
                phase = Random.nextFloat() * 2f * PI.toFloat()
            )
        }
    }
    var seconds by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        val start = withFrameNanos { it }
        while (true) {
            withFrameNanos { seconds = (it - start) / 1_000_000_000f }
        }
    }

    Canvas(modifier = modifier) {
        val glows = listOf(Color(0xFF4DE8FF), Color(0xFF8B6CFF), Color(0xFF4DFFB5))
        glows.forEachIndexed { index, color ->
            val center = Offset(
                x = size.width * (0.2f + 0.3f * index + 0.08f * sin(seconds * 0.4f + index * 2f)),
                y = 0f
            )
            val radius = size.height * 0.7f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(color.copy(alpha = 0.14f), Color.Transparent),
                    center = center,
                    radius = radius
                ),
                radius = radius,
                center = center
            )
        }

        flakes.forEach { flake ->
            val y = (flake.y + seconds * flake.speed) % 1f
            val drift = sin(seconds + flake.phase) * 8.dp.toPx()
            drawCircle(
                color = Color.White.copy(alpha = 0.55f),
                radius = flake.radius.dp.toPx(),
                center = Offset(flake.x * size.width + drift, y * size.height)
            )
        }
    }
}
