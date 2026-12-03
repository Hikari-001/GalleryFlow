package com.galleryflow.ui.exhibition

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.galleryflow.ui.components.FilmGrainOverlay
import com.galleryflow.ui.components.VignetteOverlay
import com.galleryflow.ui.theme.TextTertiary
import kotlinx.coroutines.delay

/**
 * Fullscreen cinematic exhibition viewer.
 *
 * Layers (bottom to top):
 * 1. Ken Burns photo
 * 2. Vignette
 * 3. Film grain
 * 4. Narration (title + narrative)
 * 5. Navigation controls (auto-hide)
 *
 * Gestures:
 * - Tap → toggle UI visibility
 * - Horizontal swipe → next/previous photo
 */
@Composable
fun ExhibitionScreen(
    onBack: () -> Unit,
    viewModel: ExhibitionViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val exhibition = uiState.exhibition ?: return
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val settings = remember { com.galleryflow.ui.settings.SettingsManager.get(ctx) }
    val str = com.galleryflow.ui.settings.AppStrings.remember(ctx)
    val autoplayIntervalMs = settings.insideScrollIntervalMs.toLong()

    // Apply global auto-scroll setting to initial autoplay state
    LaunchedEffect(exhibition.id) {
        viewModel.loadExhibition(exhibition, autoplayEnabled = settings.insideAutoScroll)
    }

    // Immersive mode — auto-hide after 3s of inactivity
    var lastInteraction by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var forceShowControls by remember { mutableStateOf(false) }

    // Auto-hide timer
    LaunchedEffect(lastInteraction, forceShowControls) {
        while (true) {
            delay(500)
            val elapsed = System.currentTimeMillis() - lastInteraction
            if (elapsed > 3000 && forceShowControls) {
                forceShowControls = false
            }
        }
    }

    val showUI = forceShowControls || (System.currentTimeMillis() - lastInteraction < 3000)
    val currentPhoto = exhibition.photos.getOrNull(uiState.currentPhotoIndex)

    // Swipe state
    var dragOffset by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            // Single unified gesture handler
            .pointerInput(uiState.currentPhotoIndex) {
                detectTapGestures(
                    onTap = {
                        forceShowControls = !forceShowControls
                        lastInteraction = System.currentTimeMillis()
                    }
                )
            }
            .pointerInput(uiState.currentPhotoIndex) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        if (dragOffset < -100f && uiState.currentPhotoIndex < exhibition.photos.size - 1) {
                            viewModel.nextPhoto()
                        } else if (dragOffset > 100f && uiState.currentPhotoIndex > 0) {
                            viewModel.previousPhoto()
                        }
                        dragOffset = 0f
                        lastInteraction = System.currentTimeMillis()
                    },
                    onHorizontalDrag = { _, dragAmount ->
                        dragOffset += dragAmount
                    },
                    onDragCancel = {
                        dragOffset = 0f
                    }
                )
            }
    ) {
        if (currentPhoto != null) {
            // Layer 1: Ken Burns photo
            KenBurnsPhoto(
                photoUri = currentPhoto.uri,
                modifier = Modifier.fillMaxSize(),
                seed = uiState.currentPhotoIndex * 31 + exhibition.id.hashCode()
            )

            // Layer 2: Vignette (always on)
            VignetteOverlay(edgeAlpha = 0.7f)

            // Layer 3: Film grain (always on)
            FilmGrainOverlay(density = 0.05f, dotAlpha = 0.04f)
        }

        // Layer 4: Narration (bottom, auto-hides)
        NarrationLayer(
            title = exhibition.title,
            narrative = exhibition.narrative,
            isVisible = showUI && uiState.showNarration,
            modifier = Modifier.align(Alignment.BottomCenter)
        )

        // Layer 5: Top bar with back button (auto-hides)
        AnimatedVisibility(
            visible = showUI,
            enter = fadeIn(tween(400)),
            exit = fadeOut(tween(300)),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 48.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Back button
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.size(24.dp)
                    )
                }

                // Photo counter
                Text(
                    text = str.fmt("photo_counter", uiState.currentPhotoIndex + 1, exhibition.photoCount),
                    fontSize = 12.sp,
                    color = TextTertiary,
                    letterSpacing = 2.sp
                )

                // Autoplay toggle
                IconButton(onClick = {
                    viewModel.toggleAutoplay()
                    lastInteraction = System.currentTimeMillis()
                }) {
                    Text(
                        text = if (uiState.autoplayEnabled) str.get("autoplay_auto") else str.get("autoplay_manual"),
                        fontSize = 10.sp,
                        color = TextTertiary,
                        letterSpacing = 2.sp
                    )
                }
            }
        }

        // Left/Right navigation arrows
        AnimatedVisibility(
            visible = showUI && exhibition.photos.size > 1 && uiState.currentPhotoIndex > 0,
            enter = fadeIn(tween(400)),
            exit = fadeOut(tween(300)),
            modifier = Modifier.align(Alignment.CenterStart)
        ) {
            IconButton(
                onClick = {
                    viewModel.previousPhoto()
                    lastInteraction = System.currentTimeMillis()
                }
            ) {
                Icon(
                    imageVector = Icons.Outlined.ChevronLeft,
                    contentDescription = "Previous",
                    tint = Color.White.copy(alpha = 0.5f),
                    modifier = Modifier.size(36.dp)
                )
            }
        }

        AnimatedVisibility(
            visible = showUI && exhibition.photos.size > 1 &&
                uiState.currentPhotoIndex < exhibition.photos.size - 1,
            enter = fadeIn(tween(400)),
            exit = fadeOut(tween(300)),
            modifier = Modifier.align(Alignment.CenterEnd)
        ) {
            IconButton(
                onClick = {
                    viewModel.nextPhoto()
                    lastInteraction = System.currentTimeMillis()
                }
            ) {
                Icon(
                    imageVector = Icons.Outlined.ChevronRight,
                    contentDescription = "Next",
                    tint = Color.White.copy(alpha = 0.5f),
                    modifier = Modifier.size(36.dp)
                )
            }
        }

        // Immersive mode hint (shown when UI is hidden)
        AnimatedVisibility(
            visible = !showUI,
            enter = fadeIn(tween(1500)),
            exit = fadeOut(tween(300)),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Text(
                text = str.get("tap_to_reveal"),
                fontSize = 11.sp,
                color = TextTertiary.copy(alpha = 0.25f),
                letterSpacing = 3.sp,
                textAlign = TextAlign.Center
            )
        }
    }

    // Autoplay timer — uses user-configurable interval
    if (uiState.autoplayEnabled && exhibition.photos.size > 1) {
        LaunchedEffect(uiState.currentPhotoIndex, uiState.autoplayEnabled) {
            delay(autoplayIntervalMs)
            if (uiState.currentPhotoIndex < exhibition.photos.size - 1) {
                viewModel.nextPhoto()
            } else {
                viewModel.setPhotoIndex(0) // Loop
            }
        }
    }
}
