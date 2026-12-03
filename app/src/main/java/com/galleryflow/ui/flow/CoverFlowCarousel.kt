package com.galleryflow.ui.flow

import androidx.compose.animation.core.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.galleryflow.data.model.Exhibition
import kotlin.math.absoluteValue

/**
 * Pseudo-3D Cover Flow carousel.
 *
 * Center card: scale=1.05, rotationY=0, no blur, full alpha
 * Side cards: scale reduces, rotationY increases, blur appears, alpha drops
 *
 * Uses HorizontalPager with graphicsLayer transforms per page offset.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CoverFlowCarousel(
    exhibitions: List<Exhibition>,
    currentIndex: Int,
    onPageChanged: (Int) -> Unit,
    onExhibitionClick: (Exhibition) -> Unit,
    modifier: Modifier = Modifier
) {
    if (exhibitions.isEmpty()) return

    val pagerState = rememberPagerState(
        initialPage = currentIndex,
        pageCount = { exhibitions.size }
    )

    // Notify ViewModel of page changes
    LaunchedEffect(pagerState.currentPage) {
        onPageChanged(pagerState.currentPage)
    }

    // Breathing animation for the center card
    val breatheAnimation = rememberInfiniteTransition(label = "breathe")
    val breatheScale by breatheAnimation.animateFloat(
        initialValue = 1.02f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breatheScale"
    )

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .height(440.dp),
            contentPadding = PaddingValues(horizontal = 48.dp),
            pageSpacing = (-20).dp,
            beyondViewportPageCount = 3
        ) { page ->
            val pageOffset = (
                (pagerState.currentPage - page) +
                    pagerState.currentPageOffsetFraction
                ).coerceIn(-1f, 1f)

            val isFocused = pageOffset.absoluteValue < 0.01f

            // Calculate transforms based on distance from center
            val scale = lerp(
                start = 0.86f,
                stop = if (isFocused) breatheScale else 1.0f,
                fraction = 1f - pageOffset.absoluteValue * 0.65f
            )

            val rotationY = pageOffset * 35f  // ±35° for side cards

            val alpha = lerp(
                start = 0.4f,
                stop = 1f,
                fraction = 1f - pageOffset.absoluteValue * 0.8f
            )

            val blurRadius = (pageOffset.absoluteValue * 10f).coerceIn(0f, 10f)

            val verticalOffset = pageOffset.absoluteValue * 24f  // side cards drop slightly

            ExhibitionCard(
                exhibition = exhibitions[page],
                isFocused = isFocused,
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        this.rotationY = rotationY
                        this.alpha = alpha
                        translationY = verticalOffset * 2f  // Convert dp to px approx
                    }
                    .then(
                        if (blurRadius > 0.5f) Modifier.blur(blurRadius.dp)
                        else Modifier
                    ),
                onClick = { onExhibitionClick(exhibitions[page]) }
            )
        }
    }
}

/**
 * Linear interpolation between two values.
 */
private fun lerp(start: Float, stop: Float, fraction: Float): Float {
    return start + (stop - start) * fraction.coerceIn(0f, 1f)
}
