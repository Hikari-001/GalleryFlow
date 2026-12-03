@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.galleryflow.ui.gallery3d

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.galleryflow.data.model.*
import com.galleryflow.ui.components.FilmGrainOverlay
import com.galleryflow.ui.components.QuickScrollBar
import com.galleryflow.ui.components.VignetteOverlay
import com.galleryflow.ui.flow.FlowViewModel
import com.galleryflow.ui.music.MusicPickerSheet
import com.galleryflow.ui.music.MusicViewModel
import com.galleryflow.ui.settings.AppStrings
import com.galleryflow.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.*

@Composable
fun Gallery3DScreen(
    exhibitionId: String, onBack: () -> Unit,
    preloaded: Exhibition? = null,
    viewModel: GalleryViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val ctx = LocalContext.current
    var showControls by remember { mutableStateOf(false) }
    var colors by remember { mutableStateOf<Map<Int, Color>>(emptyMap()) }
    var loading by remember { mutableStateOf(true) }
    var photoToDelete by remember { mutableStateOf<Photo?>(null) }
    var flippedIndex by remember { mutableIntStateOf(-1) }
    val flowVM: FlowViewModel = viewModel()
    val musicVM: MusicViewModel = viewModel()
    val vibrator = ctx.getSystemService(android.content.Context.VIBRATOR_SERVICE) as android.os.Vibrator
    val settings = remember { com.galleryflow.ui.settings.SettingsManager.get(ctx) }
    val str = AppStrings.remember(ctx)
    LaunchedEffect(Unit) { musicVM.bindService(ctx); musicVM.loadTracks() }
    DisposableEffect(Unit) { onDispose { musicVM.unbindService(ctx) } }

    LaunchedEffect(exhibitionId, preloaded) {
        if (preloaded != null) viewModel.loadExhibitionDirect(preloaded) else viewModel.loadExhibition(exhibitionId)
    }

    LaunchedEffect(uiState.exhibition) {
        val exh = uiState.exhibition ?: return@LaunchedEffect; loading = true
        colors = withContext(Dispatchers.IO) {
            exh.photos.mapIndexedNotNull { idx, p ->
                try {
                    val bmp = ctx.contentResolver.openInputStream(android.net.Uri.parse(p.uri))?.use { s ->
                        BitmapFactory.decodeStream(s, null, BitmapFactory.Options().apply { inSampleSize = 8 })
                    }
                    if (bmp != null) idx to extractColor(bmp) else null
                } catch (_: Exception) { null }
            }.toMap()
        }; loading = false
    }

    Box(modifier = modifier.fillMaxSize().background(DeepSeaBlue)) {
        when {
            loading -> CircularProgressIndicator(Modifier.align(Alignment.Center), color = WarmGold, strokeWidth = 2.dp)
            uiState.exhibition != null -> {
                val exh = uiState.exhibition!!; val c = uiState.colorProfile
                val photos = exh.photos
                if (photos.isEmpty()) { Text(str.get("no_photos"), Modifier.align(Alignment.Center), color = TextTertiary); return@Box }

                val pagerState = rememberPagerState(pageCount = { photos.size + 1 }) // +1 for add card
                val currentPage = pagerState.currentPage
                // Haptic on page change
                LaunchedEffect(currentPage) { vibrator.vibrate(android.os.VibrationEffect.createOneShot(15, 255)) }

                // Inside exhibition auto scroll — smooth cinematic drift
                if (settings.insideAutoScroll && photos.size > 1) {
                    LaunchedEffect(Unit) {
                        while (true) {
                            kotlinx.coroutines.delay(settings.insideScrollIntervalMs.toLong())
                            val next = (pagerState.currentPage + 1) % photos.size // skip add page
                            pagerState.animateScrollToPage(next)
                        }
                    }
                }
                val currentOffset = pagerState.currentPageOffsetFraction

                val targetBg = colors[currentPage] ?: DeepSeaBlue
                val bgColor by animateColorAsState(targetBg, tween(600), label = "bg")

                // Add-photo picker state (outside pager to survive page recycling)
                var showAddPicker by remember { mutableStateOf(false) }
                var addCandidates by remember { mutableStateOf<List<Photo>>(emptyList()) }
                var addSelected by remember { mutableStateOf<Set<Long>>(emptySet()) }

                // Per-photo zoom + crop state
                val zoomLevels = remember { mutableStateMapOf<Int, Float>() }
                val cropOffX = remember { mutableStateMapOf<Int, Float>() }
                val cropOffY = remember { mutableStateMapOf<Int, Float>() }
                val cropAspect = remember { mutableStateMapOf<Int, Float?>() } // custom aspect ratio per photo

                // ── Spatial Light Field Nebula (4-layer spec) ──
                val nebulaPalette = remember(bgColor) { buildNebulaPalette(bgColor) }
                Canvas(Modifier.fillMaxSize()) {
                    renderNebulaField(size.width, size.height, nebulaPalette, flippedIndex == currentPage)
                }

                HorizontalPager(
                    state = pagerState, modifier = Modifier.fillMaxSize().padding(top = 30.dp, bottom = 70.dp),
                    beyondViewportPageCount = 2, key = { if (it < photos.size) photos[it].id else "add_${exh.id}" },
                    flingBehavior = PagerDefaults.flingBehavior(state = pagerState, snapPositionalThreshold = 0.35f)
                ) { page ->
                    // ── Add photo page (last page) ──
                    if (page == photos.size) {
                        val addPulse by rememberInfiniteTransition(label = "addPulse").animateFloat(0.85f, 1f,
                            infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse), "ap")
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Card(
                                Modifier.fillMaxWidth(0.7f).aspectRatio(0.75f).clip(RoundedCornerShape(20.dp))
                                    .border(1.dp, WarmGold.copy(alpha = 0.25f * addPulse), RoundedCornerShape(20.dp))
                                    .graphicsLayer { alpha = addPulse }
                                    .clickable {
                                        vibrator.vibrate(android.os.VibrationEffect.createOneShot(20, 255))
                                        addSelected = emptySet()
                                        showAddPicker = true
                                    },
                                colors = CardDefaults.cardColors(containerColor = WarmGold.copy(alpha = 0.03f))
                            ) {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("+", color = WarmGold.copy(alpha = 0.5f * addPulse), fontSize = 52.sp, fontWeight = FontWeight.Light)
                                        Spacer(Modifier.height(10.dp))
                                        Text("Add Photos", color = TextSecondary.copy(alpha = addPulse), fontSize = 13.sp, letterSpacing = 3.sp)
                                    }
                                }
                            }
                        }
                        return@HorizontalPager
                    }

                    val photo = photos[page]
                    val pageOffset = (currentPage - page) + currentOffset
                    val absOff = abs(pageOffset).coerceIn(0f, 1f)

                    val waveY = -abs(sin(pageOffset * PI.toFloat() * 0.45f)) * 45f
                    val scale = lerp(0.84f, 1.02f, 1f - absOff * 0.55f)
                    val cardAlpha = lerp(0.45f, 1f, 1f - absOff * 0.65f)

                    val isFlipped = flippedIndex == page
                    val flipAnim = remember { Animatable(0f) }
                    LaunchedEffect(isFlipped) { flipAnim.animateTo(if (isFlipped) 180f else 0f, tween(650, easing = FastOutSlowInEasing)) }

                    // Native aspect ratio from photo dimensions
                    val nativeAspect = if (photo.width > 0 && photo.height > 0) photo.width.toFloat() / photo.height.toFloat() else 1.5f
                    // Card dimensions adapt to aspect ratio
                    val baseW = 300f; val cardW: Float; val cardH: Float
                    if (nativeAspect >= 1f) { cardW = baseW; cardH = baseW / nativeAspect } // landscape or square
                    else { cardH = 400f; cardW = cardH * nativeAspect } // portrait

                    val zoom = zoomLevels[page] ?: 1f
                    val ox = cropOffX[page] ?: 0f
                    val oy = cropOffY[page] ?: 0f
                    val cropAr: Float? = cropAspect[page]
                    val displayH: Float = cropAr?.let { cardW / it } ?: cardH

                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Box(
                            Modifier
                                .width(cardW.dp).height(displayH.dp)
                                .offset(y = waveY.dp, x = ox.dp)
                                .graphicsLayer {
                                    scaleX = scale * zoom; scaleY = scale * zoom
                                    alpha = cardAlpha
                                    rotationY = flipAnim.value
                                    cameraDistance = 14f * density
                                    shadowElevation = (12f * (1f - absOff * 0.7f))
                                    translationX = ox * 2f
                                    translationY = oy * 2f
                                }
                                .combinedClickable(
                                    onClick = {
                                        vibrator.vibrate(android.os.VibrationEffect.createOneShot(25, 255))
                                        flippedIndex = if (flippedIndex == page) -1 else page
                                    },
                                    onLongClick = {
                                        vibrator.vibrate(android.os.VibrationEffect.createOneShot(25, 255))
                                        photoToDelete = photo
                                    }
                                )
                        ) {
                            if (flipAnim.value <= 90f) {
                                AsyncImage(
                                    model = ImageRequest.Builder(ctx).data(photo.uri).crossfade(400).size(1000).build(),
                                    contentDescription = photo.displayName,
                                    modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(14.dp)),
                                    contentScale = ContentScale.Fit, // NATIVE ratio, no crop
                                    colorFilter = buildColorFilter(c)
                                )
                            } else {
                                Box(Modifier.fillMaxSize().clip(RoundedCornerShape(14.dp))
                                    .background(Brush.verticalGradient(listOf(Color(0xFF2A2620), Color(0xFF1A1712), Color(0xFF100F0C))))
                                    .graphicsLayer { rotationY = 180f }.padding(24.dp)
                                ) {
                                    var note by remember { mutableStateOf(viewModel.getNote(photo.id)) }
                                    var label by remember(photo.id) { mutableStateOf(viewModel.getLabel(photo.id, photo.displayName)) }
                                    Column(Modifier.fillMaxSize()) {
                                        BasicTextField(value = label, onValueChange = { label = it; viewModel.setLabel(photo.id, it) }, singleLine = true,
                                            textStyle = MaterialTheme.typography.titleMedium.copy(color = TextPrimary.copy(alpha = 0.5f)), cursorBrush = SolidColor(WarmGold))
                                        Spacer(Modifier.height(20.dp))
                                        BasicTextField(value = note, onValueChange = { note = it; viewModel.setNote(photo.id, it) }, modifier = Modifier.fillMaxSize(),
                                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.White.copy(alpha = 0.7f)), cursorBrush = SolidColor(WarmGold),
                                            decorationBox = { inner -> if (note.isEmpty()) Text(str.get("write_hint"), color = TextTertiary.copy(alpha = 0.25f), fontSize = 14.sp); inner() })
                                    }
                                }
                            }
                        }
                    }
                }

                FilmGrainOverlay(density = c.grainStrength * 0.35f, dotAlpha = c.grainStrength)
                VignetteOverlay(edgeAlpha = c.vignetteStrength * 0.45f)

                Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 48.dp).align(Alignment.TopCenter),
                    horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White.copy(alpha = 0.6f)) }
                    Text(exh.title, color = TextPrimary, fontSize = 16.sp, letterSpacing = 4.sp, fontWeight = FontWeight.Light)
                    IconButton(onClick = {
                        vibrator.vibrate(android.os.VibrationEffect.createOneShot(25, 255))
                        showControls = !showControls
                    }) { Text("⋮", color = Color.White.copy(alpha = 0.6f), fontSize = 20.sp) }
                }

                Row(Modifier.align(Alignment.BottomCenter).padding(bottom = 36.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(photos.size + 1) { i ->
                        val isAdd = i == photos.size
                        Box(
                            Modifier
                                .size(if (i == currentPage) 5.dp else 3.dp)
                                .background(
                                    when {
                                        isAdd -> WarmGold.copy(alpha = 0.25f)
                                        i == currentPage -> WarmGold
                                        else -> TextTertiary.copy(alpha = 0.3f)
                                    },
                                    RoundedCornerShape(50)
                                )
                        )
                    }
                }
                if (flippedIndex == -1 && zoomLevels.values.any { it != 1f }) {
                    Text("pinch zoom: ${((zoomLevels.values.firstOrNull { it != 1f } ?: 1f) * 100).toInt()}%",
                        Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp), color = TextTertiary.copy(alpha = 0.3f), fontSize = 10.sp, letterSpacing = 2.sp)
                }
                if (flippedIndex == -1) Text(str.get("gesture_hint"),
                    Modifier.align(Alignment.BottomCenter).padding(bottom = 4.dp), color = TextTertiary.copy(alpha = 0.15f), fontSize = 9.sp, letterSpacing = 2.sp)

                if (showControls) Box(Modifier.align(Alignment.BottomCenter)) {
                    CtrlPanel(c, viewModel::updateColor, musicVM,
                        str = str,
                        currentZoom = zoomLevels[currentPage] ?: 1f,
                        onZoomChange = { zoomLevels[currentPage] = it },
                        onCropAspect = { cropAspect[currentPage] = it },
                        onCropReset = { zoomLevels[currentPage] = 1f; cropOffX[currentPage] = 0f; cropOffY[currentPage] = 0f; cropAspect.remove(currentPage) },
                        onDismiss = { showControls = false })
                }

                // ── Add-photo picker overlay ──
                AnimatedVisibility(
                    visible = showAddPicker,
                    enter = fadeIn(tween(300)) + scaleIn(tween(350, easing = FastOutSlowInEasing), initialScale = 0.94f),
                    exit = fadeOut(tween(250)) + scaleOut(tween(250), targetScale = 0.94f),
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Box(Modifier.fillMaxSize().background(DeepSeaBlue.copy(alpha = 0.98f))) {
                        Column(Modifier.fillMaxSize().padding(top = 48.dp)) {
                            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Add Photos", color = TextPrimary, fontSize = 16.sp, letterSpacing = 2.sp)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (addSelected.isNotEmpty()) {
                                        TextButton(onClick = {
                                            vibrator.vibrate(android.os.VibrationEffect.createOneShot(25, 255))
                                            val selectedPhotos = addCandidates.filter { it.id in addSelected }
                                            viewModel.addPhotos(selectedPhotos)
                                            val e = uiState.exhibition ?: return@TextButton
                                            flowVM.updateExhibition(e.copy(photos = e.photos + selectedPhotos))
                                            showAddPicker = false; addSelected = emptySet()
                                        }) { Text("Add (${addSelected.size})", color = WarmGold, fontSize = 13.sp) }
                                    }
                                    TextButton(onClick = { showAddPicker = false; addSelected = emptySet() }) { Text(str.get("cancel"), color = TextTertiary) }
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            if (addCandidates.isEmpty()) {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = WarmGold, strokeWidth = 2.dp, modifier = Modifier.size(24.dp)) }
                            } else {
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(3), modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    items(addCandidates, key = { it.id }) { p ->
                                        val sel = p.id in addSelected
                                        Box(Modifier.aspectRatio(1f).clip(RoundedCornerShape(6.dp)).clickable {
                                            addSelected = if (sel) addSelected - p.id else addSelected + p.id
                                        }) {
                                            coil.compose.AsyncImage(
                                                model = coil.request.ImageRequest.Builder(ctx).data(p.uri).crossfade(200).size(200).build(),
                                                contentDescription = p.displayName, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop
                                            )
                                            Box(Modifier.fillMaxSize().background(if (sel) WarmGold.copy(alpha = 0.25f) else Color.Transparent))
                                            if (sel) Box(Modifier.align(Alignment.TopEnd).padding(6.dp).size(20.dp).clip(RoundedCornerShape(10.dp)).background(WarmGold), contentAlignment = Alignment.Center) {
                                                Text("✓", color = DeepSeaBlue, fontSize = 12.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                LaunchedEffect(showAddPicker) {
                    if (showAddPicker) {
                        val repo = com.galleryflow.data.repository.PhotoRepository(ctx.contentResolver)
                        val all = try { repo.loadAllPhotos() } catch (_: Exception) { emptyList() }
                        val existingUris = photos.map { it.uri }.toSet()
                        addCandidates = all.filter { it.uri !in existingUris }
                    }
                }
            }
        }
    }

    // ── Long press photo: action dialog OR replace picker (mutually exclusive) ──
    var showReplacePicker by remember { mutableStateOf(false) }
    var replacePhotos by remember { mutableStateOf<List<Photo>>(emptyList()) }
    var replaceTarget by remember { mutableStateOf<Photo?>(null) }

    if (showReplacePicker && replaceTarget != null) {
        // Fullscreen photo picker for replacement (dialog closed)
        Box(Modifier.fillMaxSize().background(DeepSeaBlue.copy(alpha = 0.98f))) {
            Column(Modifier.fillMaxSize().padding(top = 48.dp)) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(str.get("replace_photo"), color = TextPrimary, fontSize = 16.sp, letterSpacing = 2.sp)
                    TextButton(onClick = { showReplacePicker = false; photoToDelete = null; replaceTarget = null }) { Text(str.get("cancel"), color = TextTertiary) }
                }
                Spacer(Modifier.height(12.dp))
                if (replacePhotos.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(str.get("loading"), color = TextTertiary) }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3), modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        items(replacePhotos, key = { it.id }) { p ->
                            Box(Modifier.aspectRatio(1f).clip(RoundedCornerShape(6.dp)).clickable {
                                vibrator.vibrate(android.os.VibrationEffect.createOneShot(25, 255))
                                val old = replaceTarget ?: return@clickable
                                val e = uiState.exhibition ?: return@clickable
                                viewModel.replacePhoto(old.id, p)
                                flowVM.updateExhibition(e.copy(photos = e.photos.map { if (it.id == old.id) p else it }))
                                photoToDelete = null; showReplacePicker = false; replaceTarget = null
                            }) {
                                coil.compose.AsyncImage(
                                    model = coil.request.ImageRequest.Builder(ctx).data(p.uri).crossfade(200).size(200).build(),
                                    contentDescription = p.displayName, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop
                                )
                            }
                        }
                    }
                }
            }
        }
        LaunchedEffect(showReplacePicker) {
            val repo = com.galleryflow.data.repository.PhotoRepository(ctx.contentResolver)
            try { replacePhotos = repo.loadAllPhotos() } catch (_: Exception) {}
        }
    }

    photoToDelete?.let { photo ->
        if (!showReplacePicker) {
            AlertDialog(
                onDismissRequest = { photoToDelete = null },
                title = { Text(photo.displayName, color = TextPrimary, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                text = {
                    Column {
                        TextButton(onClick = {
                            replaceTarget = photo
                            showReplacePicker = true
                            photoToDelete = null  // dismiss dialog
                        }, modifier = Modifier.fillMaxWidth()) {
                            Text(str.get("replace_photo"), color = WarmGold, fontSize = 14.sp, letterSpacing = 1.sp)
                        }
                        TextButton(onClick = {
                            vibrator.vibrate(android.os.VibrationEffect.createOneShot(25, 255))
                            val e = uiState.exhibition ?: return@TextButton
                            flowVM.removePhotoFromExhibition(e, photo.id); viewModel.removePhoto(photo.id); photoToDelete = null
                        }, modifier = Modifier.fillMaxWidth()) {
                            Text(str.get("delete_btn"), color = Color(0xFFE06060), fontSize = 14.sp, letterSpacing = 1.sp)
                        }
                    }
                },
                confirmButton = {},
                dismissButton = { TextButton(onClick = { photoToDelete = null }) { Text(str.get("cancel"), color = TextTertiary) } },
                containerColor = Color(0xFF1A1C24)
            )
        }
    }
}

// ═══════════════════════════════════════════
// SPATIAL LIGHT FIELD NEBULA SYSTEM
// 4-layer spec: Core Emission → Nebula Flow → Cosmic Edge → Atmosphere
// ═══════════════════════════════════════════

private data class NebulaPalette(
    val dominant: Color,  // Primary light source
    val secondary: Color, // Support hue
    val shadow: Color,    // Low-light chromatic bias
    val accent: Color     // Spark / highlight
)

private var nebulaT = 0f

private fun buildNebulaPalette(c: Color): NebulaPalette {
    val r = c.red; val g = c.green; val b = c.blue
    // Secondary: rotate hue ~120° (triadic shift)
    val sr = (g + b) / 2f; val sg = (b + r) / 2f; val sb = (r + g) / 2f
    // Shadow: deep cool tint
    val hr = (r * 0.3f + 0.02f).coerceIn(0f, 1f)
    val hg = (g * 0.3f + 0.01f).coerceIn(0f, 1f)
    val hb = (b * 0.3f + 0.08f).coerceIn(0f, 1f)
    // Accent: bright warm spark
    val ar = (r * 0.7f + 0.2f).coerceIn(0f, 1f)
    val ag = (g * 0.7f + 0.15f).coerceIn(0f, 1f)
    val ab = (b * 0.7f + 0.05f).coerceIn(0f, 1f)
    return NebulaPalette(c, Color(sr, sg, sb), Color(hr, hg, hb), Color(ar, ag, ab))
}

private fun DrawScope.renderNebulaField(w: Float, h: Float, p: NebulaPalette, focused: Boolean) {
    nebulaT += if (focused) 0.002f else 0.006f
    val t = nebulaT
    val rng = kotlin.random.Random(42)

    // ── Full-screen ambient wash — dominant color everywhere ──
    drawRect(p.dominant.copy(alpha = 0.10f), Offset.Zero, Size(w, h))

    // ── ① Core Emission — massive, soft, centered ──
    val ca = if (focused) 0.38f else 0.55f
    drawCircle(
        Brush.radialGradient(listOf(p.dominant.copy(alpha = ca), p.dominant.copy(alpha = ca * 0.35f), Color.Transparent, Color.Transparent)),
        w * 1.5f, Offset(w / 2, h * 0.42f)
    )

    // ── ② Nebula Flow — large blobs covering most of screen ──
    val fa = if (focused) 0.12f else 0.22f
    listOf(
        Triple(p.secondary, Offset(w * 0.3f, h * 0.25f), w * 0.9f),
        Triple(p.accent, Offset(w * 0.7f, h * 0.55f), w * 0.85f),
        Triple(p.secondary, Offset(w * 0.25f, h * 0.7f), w * 0.8f),
        Triple(p.accent, Offset(w * 0.6f, h * 0.2f), w * 0.75f)
    ).forEachIndexed { i, (col, base, rad) ->
        val dx = sin(t * 0.15f + i) * 50f
        val dy = cos(t * 0.13f + i * 1.3f) * 45f
        drawCircle(
            Brush.radialGradient(listOf(col.copy(alpha = fa), col.copy(alpha = fa * 0.3f), Color.Transparent)),
            rad, Offset(base.x + dx, base.y + dy)
        )
    }

    // ── ③ Cosmic Edge — single ultra-soft vignette ──
    drawCircle(
        Brush.radialGradient(listOf(Color.Transparent, Color.Transparent, Color.Transparent, p.shadow.copy(alpha = 0.25f))),
        w * 1.3f, Offset(w / 2, h / 2)
    )

    // ── ④ Atmosphere — micro shimmer ──
    repeat(30) { i ->
        val sx = rng.nextFloat() * w; val sy = rng.nextFloat() * h
        drawCircle(Color.White.copy(alpha = 0.04f + abs(sin(t * 1.2f + i)) * 0.14f),
            1f + rng.nextFloat() * 2.5f,
            Offset(sx + sin(t * 0.4f + i) * 6f, sy + cos(t * 0.35f + i) * 6f))
    }
}

private fun extractColor(bmp: Bitmap): Color {
    var r = 0L; var g = 0L; var b = 0L; var n = 0
    val s = maxOf(1, minOf(bmp.width, bmp.height) / 10)
    for (x in 0 until bmp.width step s) for (y in 0 until bmp.height step s) { val p = bmp.getPixel(x, y); r += (p shr 16) and 0xFF; g += (p shr 8) and 0xFF; b += p and 0xFF; n++ }
    if (n == 0) return Color(0xFF6A5A4A)
    return Color(((r / n).toFloat() / 255f).coerceIn(0f, 1f), ((g / n).toFloat() / 255f).coerceIn(0f, 1f), ((b / n).toFloat() / 255f).coerceIn(0f, 1f))
}

private fun lerp(a: Float, b: Float, t: Float) = a + (b - a) * t.coerceIn(0f, 1f)

private fun buildColorFilter(c: ColorProfile): ColorFilter? {
    val s = c.saturation.coerceIn(0.3f, 2f); val b = (c.brightness + 1f).coerceIn(0.3f, 2f); val w = c.warmth.coerceIn(0f, 1f)
    return ColorFilter.colorMatrix(ColorMatrix(floatArrayOf(s * b * (1f + w * 0.15f), 0f, 0f, 0f, 0f, 0f, s * b, 0f, 0f, 0f, 0f, 0f, s * b * (1f + (1f - w) * 0.08f), 0f, 0f, 0f, 0f, 0f, 1f, 0f)))
}

@Composable private fun CtrlPanel(c: ColorProfile, oc: (ColorProfile) -> Unit, musicVM: MusicViewModel,
    str: AppStrings.Holder,
    currentZoom: Float, onZoomChange: (Float) -> Unit, onCropAspect: (Float?) -> Unit, onCropReset: () -> Unit, onDismiss: () -> Unit
) {
    Column(Modifier.fillMaxWidth().background(Color(0xEE0B0D12), RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)).padding(24.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) { IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) { Text("⌄", color = TextTertiary, fontSize = 20.sp) } }
        var tab by remember { mutableIntStateOf(0) }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            listOf(str.get("tab_crop"), str.get("tab_color"), str.get("tab_music")).forEachIndexed { i, lb -> TextButton(onClick = { tab = i }) { Text(lb, color = if (tab == i) WarmGold else TextTertiary, fontSize = 13.sp, letterSpacing = 2.sp) } }
        }
        Spacer(Modifier.height(12.dp))
        when (tab) {
            0 -> CropTab(str, currentZoom, onZoomChange, onCropAspect, onCropReset)
            1 -> CS(str, c, oc)
            2 -> MusicPickerSheet(musicVM)
        }
        Spacer(Modifier.height(32.dp))
    }
}

@Composable private fun CropTab(str: AppStrings.Holder, zoom: Float, onZoom: (Float) -> Unit, onAspect: (Float?) -> Unit, onReset: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Sld(str.get("zoom_label"), zoom, 0.5f..3f, onZoom)
        Text(str.get("zoom_hint"), color = TextTertiary, fontSize = 11.sp, letterSpacing = 1.sp)
        TextButton(onClick = onReset) { Text(str.get("reset_btn"), color = WarmGold, fontSize = 12.sp, letterSpacing = 1.sp) }
    }
}
@Composable private fun CS(str: AppStrings.Holder, p: ColorProfile, on: (ColorProfile) -> Unit) { Column { Sld(str.get("warmth"), p.warmth, 0f..1f) { on(p.copy(warmth = it)) }; Sld(str.get("saturation"), p.saturation, 0f..1.5f) { on(p.copy(saturation = it)) }; Sld(str.get("brightness"), p.brightness, -0.5f..0.5f) { on(p.copy(brightness = it)) }; Sld(str.get("vignette"), p.vignetteStrength, 0f..1f) { on(p.copy(vignetteStrength = it)) }; Sld(str.get("grain"), p.grainStrength, 0f..0.1f) { on(p.copy(grainStrength = it)) } } }
@Composable private fun Sld(lb: String, v: Float, r: ClosedFloatingPointRange<Float>, oc: (Float) -> Unit) { Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) { Text(lb, Modifier.width(60.dp), color = TextSecondary, fontSize = 12.sp, letterSpacing = 1.sp); Slider(value = v, onValueChange = oc, valueRange = r, modifier = Modifier.weight(1f), colors = SliderDefaults.colors(thumbColor = WarmGold, activeTrackColor = WarmGold, inactiveTrackColor = TextTertiary.copy(alpha = 0.15f))); Text("${(v * 100).toInt()}%", Modifier.width(32.dp), color = TextTertiary, fontSize = 10.sp) } }
