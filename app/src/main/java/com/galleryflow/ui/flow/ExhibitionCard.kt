package com.galleryflow.ui.flow

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.galleryflow.data.model.Exhibition
import com.galleryflow.ui.components.FilmGrainOverlay
import com.galleryflow.ui.components.VignetteOverlay
import com.galleryflow.ui.theme.TextPrimary
import com.galleryflow.ui.theme.TextSecondary
import com.galleryflow.ui.theme.TextTertiary
import com.galleryflow.ui.theme.WarmGold

/**
 * A single exhibition card shown in the Cover Flow.
 * Displays cover image with title and narrative overlay.
 */
@Composable
fun ExhibitionCard(
    exhibition: Exhibition,
    isFocused: Boolean,
    modifier: Modifier = Modifier,
    width: Dp = 280.dp,
    height: Dp = 400.dp,
    onClick: () -> Unit = {}
) {
    Box(
        modifier = modifier
            .width(width)
            .height(height)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
    ) {
        // Cover image
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(exhibition.coverPhoto.uri)
                .crossfade(600)
                .build(),
            contentDescription = exhibition.title,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Dark gradient overlay for text readability
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.15f),
                            Color.Black.copy(alpha = 0.7f),
                            Color.Black.copy(alpha = 0.85f)
                        )
                    )
                )
        )

        // Film grain on cards
        if (isFocused) {
            FilmGrainOverlay(density = 0.03f, dotAlpha = 0.03f)
            VignetteOverlay(edgeAlpha = 0.4f)
        }

        // Text content
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Theme label
            Text(
                text = exhibition.theme.uppercase(),
                fontSize = 10.sp,
                letterSpacing = 3.sp,
                color = WarmGold.copy(alpha = if (isFocused) 0.9f else 0.5f),
                fontWeight = FontWeight.Light
            )

            // Title
            Text(
                text = exhibition.title,
                fontSize = if (isFocused) 22.sp else 18.sp,
                fontWeight = FontWeight.Normal,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                letterSpacing = 1.sp
            )

            // Narrative (only when focused)
            AnimatedVisibility(
                visible = isFocused,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Text(
                    text = exhibition.narrative.take(80) + if (exhibition.narrative.length > 80) "…" else "",
                    fontSize = 12.sp,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 18.sp
                )
            }

            // Photo count
            Text(
                text = "${exhibition.photoCount} frames",
                fontSize = 10.sp,
                letterSpacing = 1.5.sp,
                color = TextTertiary
            )
        }
    }
}
