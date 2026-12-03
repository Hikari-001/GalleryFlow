package com.galleryflow.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RadialGradientShader
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import com.galleryflow.ui.theme.VignetteEdge

/**
 * Vignette overlay — darkens the corners/edges of the screen
 * using a radial gradient from transparent center to deep edge color.
 *
 * Creates the cinematic "tunnel vision" effect.
 */
@Composable
fun VignetteOverlay(
    modifier: Modifier = Modifier,
    edgeAlpha: Float = 0.75f,
    centerAlpha: Float = 0f
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .drawWithContent {
                // Draw original content first
                drawContent()

                // Draw vignette on top
                val vignetteBrush = Brush.radialGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.Transparent,
                        VignetteEdge.copy(alpha = edgeAlpha * 0.6f),
                        VignetteEdge.copy(alpha = edgeAlpha)
                    ),
                    center = center.copy(x = size.width / 2, y = size.height / 2),
                    radius = size.minDimension * 0.65f
                )
                drawRect(brush = vignetteBrush)
            }
    )
}
