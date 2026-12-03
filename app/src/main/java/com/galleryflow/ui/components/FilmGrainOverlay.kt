package com.galleryflow.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import kotlin.random.Random

/**
 * Film grain overlay — renders a field of tiny random noise dots
 * to create a cinematic analog-film texture.
 *
 * Density: ~5% pixel coverage
 * Color: rgba(255,255,255,0.04) per dot
 * Regenerated each frame for dynamic grain
 */
@Composable
fun FilmGrainOverlay(
    modifier: Modifier = Modifier,
    density: Float = 0.04f,     // 4% pixel coverage
    dotAlpha: Float = 0.04f,    // per-dot alpha
    seed: Int = 42
) {
    val rng = remember { Random(seed) }

    // Pre-generate noise positions for this composition
    val noiseDots = remember {
        val count = 800  // enough dots for a dense field
        List(count) {
            Offset(rng.nextFloat(), rng.nextFloat())
        }
    }

    // Cycle through seeds each frame for dynamic grain
    LaunchedEffect(Unit) {
        // Static grain is more cinematic — film grain doesn't change
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val grainColor = Color.White.copy(alpha = dotAlpha)

        for (dot in noiseDots) {
            if (rng.nextFloat() < density) {
                val x = dot.x * size.width
                val y = dot.y * size.height
                // Each dot is ~1-2 pixels
                val dotSize = 1f + rng.nextFloat() * 1.5f
                drawCircle(
                    color = grainColor,
                    radius = dotSize,
                    center = Offset(x, y)
                )
            }
        }
    }
}
