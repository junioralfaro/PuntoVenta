package com.puntoventa.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.puntoventa.ui.theme.CyberNeonCyan
import com.puntoventa.ui.theme.CyberNeonPurple
import kotlin.random.Random

@Composable
fun AnimatedBackground(
    modifier: Modifier = Modifier,
    particleCount: Int = 15
) {
    val particles = remember {
        List(particleCount) {
            Particle(
                x = Random.nextFloat(),
                y = Random.nextFloat(),
                speed = 0.001f + Random.nextFloat() * 0.003f,
                size = 1f + Random.nextFloat() * 2f,
                alpha = 0.1f + Random.nextFloat() * 0.3f,
                color = if (Random.nextBoolean()) CyberNeonCyan else CyberNeonPurple
            )
        }
    }

    var time by remember { mutableStateOf(0f) }

    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(16)
            time += 0.016f
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        particles.forEach { particle ->
            val x = (particle.x + time * particle.speed) % 1f
            val y = (particle.y + time * particle.speed * 0.5f) % 1f
            drawCircle(
                color = particle.color.copy(alpha = particle.alpha),
                radius = particle.size * 1.5f,
                center = Offset(x * size.width, y * size.height)
            )
        }
    }
}

private data class Particle(
    val x: Float,
    val y: Float,
    val speed: Float,
    val size: Float,
    val alpha: Float,
    val color: Color
)
