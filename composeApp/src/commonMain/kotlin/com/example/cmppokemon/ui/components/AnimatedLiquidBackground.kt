package com.example.cmppokemon.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path

@Composable
fun AnimatedLiquidBackground(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "liquidAnimation")

    val offset1X by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(15000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "offset1X"
    )

    val offset1Y by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 800f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "offset1Y"
    )

    val offset2X by infiniteTransition.animateFloat(
        initialValue = 500f,
        targetValue = -500f,
        animationSpec = infiniteRepeatable(
            animation = tween(18000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "offset2X"
    )

    val offset2Y by infiniteTransition.animateFloat(
        initialValue = 300f,
        targetValue = 1100f,
        animationSpec = infiniteRepeatable(
            animation = tween(14000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "offset2Y"
    )

    val offset3X by infiniteTransition.animateFloat(
        initialValue = 800f,
        targetValue = 200f,
        animationSpec = infiniteRepeatable(
            animation = tween(20000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "offset3X"
    )

    val offset3Y by infiniteTransition.animateFloat(
        initialValue = 600f,
        targetValue = 100f,
        animationSpec = infiniteRepeatable(
            animation = tween(16000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "offset3Y"
    )

    val wavePhase1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(20000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase1"
    )

    val wavePhase2 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(26000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase2"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        if (width == 0f || height == 0f) {
            return@Canvas
        }

        // Liquid blob 1 - Light blue
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF64B5F6).copy(alpha = 0.30f),
                    Color(0xFF64B5F6).copy(alpha = 0.12f),
                    Color.Transparent
                ),
                center = Offset(offset1X % width, offset1Y % height),
                radius = 400f
            ),
            center = Offset(offset1X % width, offset1Y % height),
            radius = 400f
        )

        // Liquid blob 2 - Light purple
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFBA68C8).copy(alpha = 0.24f),
                    Color(0xFFBA68C8).copy(alpha = 0.09f),
                    Color.Transparent
                ),
                center = Offset(offset2X % width + width / 2, offset2Y % height),
                radius = 350f
            ),
            center = Offset(offset2X % width + width / 2, offset2Y % height),
            radius = 350f
        )

        // Liquid blob 3 - Light green
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF81C784).copy(alpha = 0.26f),
                    Color(0xFF81C784).copy(alpha = 0.1f),
                    Color.Transparent
                ),
                center = Offset(offset3X % width, offset3Y % height),
                radius = 380f
            ),
            center = Offset(offset3X % width, offset3Y % height),
            radius = 380f
        )

        // Additional small blobs for more depth
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFB74D).copy(alpha = 0.20f),
                    Color(0xFFFFB74D).copy(alpha = 0.07f),
                    Color.Transparent
                ),
                center = Offset((offset1X * 0.5f) % width, (offset2Y * 0.7f) % height),
                radius = 250f
            ),
            center = Offset((offset1X * 0.5f) % width, (offset2Y * 0.7f) % height),
            radius = 250f
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFEF5350).copy(alpha = 0.18f),
                    Color(0xFFEF5350).copy(alpha = 0.05f),
                    Color.Transparent
                ),
                center = Offset((offset3X * 0.6f) % width + width / 3, (offset1Y * 0.8f) % height),
                radius = 280f
            ),
            center = Offset((offset3X * 0.6f) % width + width / 3, (offset1Y * 0.8f) % height),
            radius = 280f
        )

        fun drawWave(
            phase: Float,
            baseHeight: Float,
            amplitude: Float,
            colors: List<Color>,
            alpha: Float
        ) {
            val totalWidth = width * 2f
            val startX = -width + (phase * width)
            val endX = startX + totalWidth
            val segment = width / 2f
            var currentX = startX
            var crest = true
            val path = Path().apply {
                moveTo(startX, baseHeight)
                while (currentX <= endX + segment) {
                    val controlX = currentX + segment / 2f
                    val controlY = if (crest) baseHeight - amplitude else baseHeight + amplitude
                    val nextX = currentX + segment
                    val nextY = baseHeight
                    quadraticBezierTo(controlX, controlY, nextX, nextY)
                    currentX += segment
                    crest = !crest
                }
                lineTo(endX, height)
                lineTo(startX, height)
                close()
            }
            drawPath(
                path = path,
                brush = Brush.verticalGradient(colors = colors),
                alpha = alpha
            )
        }

        drawWave(
            phase = wavePhase1,
            baseHeight = height * 0.72f,
            amplitude = 90f,
            colors = listOf(
                Color(0xFF64B5F6).copy(alpha = 0.32f),
                Color.Transparent
            ),
            alpha = 1f
        )

        drawWave(
            phase = wavePhase2,
            baseHeight = height * 0.85f,
            amplitude = 60f,
            colors = listOf(
                Color(0xFFBA68C8).copy(alpha = 0.26f),
                Color.Transparent
            ),
            alpha = 1f
        )
    }
}
