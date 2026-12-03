package com.galleryflow.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.galleryflow.ui.theme.CardSurface

/**
 * Glass-morphism card surface.
 * A semi-transparent surface with background blur,
 * emulating frosted glass over dark backgrounds.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    blurRadius: Dp = 20.dp,
    surfaceAlpha: Float = 0.04f,
    cornerRadius: Dp = 16.dp,
    borderAlpha: Float = 0.06f,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = surfaceAlpha),
                        Color.White.copy(alpha = surfaceAlpha * 0.5f)
                    )
                )
            )
            .then(
                if (blurRadius > 0.dp) Modifier.blur(blurRadius) else Modifier
            )
    ) {
        content()
    }
}

/**
 * A glass surface that sits behind content, providing the frosted backdrop.
 */
@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    blurRadius: Dp = 24.dp,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(CardSurface)
    ) {
        content()
    }
}
