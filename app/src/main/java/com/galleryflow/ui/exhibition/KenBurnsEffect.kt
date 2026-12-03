package com.galleryflow.ui.exhibition

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlin.random.Random

/**
 * Ken Burns effect — slow, continuous zoom + drift motion on a photo.
 *
 * Scale: 1.0 → 1.08 over 6-8 seconds
 * Translation: subtle drift in a random direction
 *
 * Creates the cinematic "living photograph" effect.
 */
@Composable
fun KenBurnsPhoto(
    photoUri: String,
    modifier: Modifier = Modifier,
    durationMs: Int = 7000,
    seed: Int = Random.nextInt()
) {
    val rng = remember { Random(seed) }

    // Random drift direction per photo
    val driftX = remember { rng.nextFloat() * 60f - 30f }  // -30 to +30 px
    val driftY = remember { rng.nextFloat() * 40f - 20f }  // -20 to +20 px
    val targetScale = remember { 1.06f + rng.nextFloat() * 0.04f }  // 1.06 to 1.10

    val infiniteTransition = rememberInfiniteTransition(label = "kenburns")

    val scale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = targetScale,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "kenburnsScale"
    )

    val translateX by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = driftX,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "kenburnsX"
    )

    val translateY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = driftY,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "kenburnsY"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(photoUri)
                .crossfade(800)
                .build(),
            contentDescription = "Exhibition photo",
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationX = translateX
                    translationY = translateY
                },
            contentScale = ContentScale.Crop
        )
    }
}
