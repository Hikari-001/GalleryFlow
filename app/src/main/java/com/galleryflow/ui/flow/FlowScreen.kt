package com.galleryflow.ui.flow

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.galleryflow.data.model.Exhibition
import com.galleryflow.ui.components.FilmGrainOverlay
import com.galleryflow.ui.exhibition.CreateExhibitionViewModel
import com.galleryflow.ui.theme.*
import kotlin.math.absoluteValue

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FlowScreen(
    onExhibitionClick: (Exhibition) -> Unit,
    onSettingsClick: () -> Unit,
    viewModel: FlowViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val ctx = LocalContext.current
    val settings = remember { com.galleryflow.ui.settings.SettingsManager.get(ctx) }
    val str = com.galleryflow.ui.settings.AppStrings.remember(ctx)
    val autoScroll = settings.overviewAutoScroll
    val scrollIntervalMs = settings.overviewScrollIntervalMs

    val breathe = rememberInfiniteTransition(label = "bg")
    val orb1x by breathe.animateFloat(0.3f, 0.7f, infiniteRepeatable(tween(18000, easing = LinearEasing), RepeatMode.Reverse), "o1x")
    val orb1y by breathe.animateFloat(0.2f, 0.5f, infiniteRepeatable(tween(22000, easing = LinearEasing), RepeatMode.Reverse), "o1y")
    val orb2x by breathe.animateFloat(0.6f, 0.2f, infiniteRepeatable(tween(15000, easing = LinearEasing), RepeatMode.Reverse), "o2x")
    val orb2y by breathe.animateFloat(0.6f, 0.3f, infiniteRepeatable(tween(20000, easing = LinearEasing), RepeatMode.Reverse), "o2y")
    val orb3x by breathe.animateFloat(0.1f, 0.8f, infiniteRepeatable(tween(24000, easing = LinearEasing), RepeatMode.Reverse), "o3x")
    val orb3y by breathe.animateFloat(0.7f, 0.5f, infiniteRepeatable(tween(16000, easing = LinearEasing), RepeatMode.Reverse), "o3y")

    Box(modifier = modifier.fillMaxSize().background(DeepSeaBlue)) {
        // ── Liquid glass bubbles background ──
        Canvas(Modifier.fillMaxSize()) {
            // Orb 1
            val cx1 = orb1x * size.width; val cy1 = orb1y * size.height; val r1 = 180f * density
            drawCircle(Brush.radialGradient(listOf(Color(0xFFE8D5B0).copy(alpha = 0.04f), Color.Transparent), center = Offset(cx1, cy1), radius = r1), r1, Offset(cx1, cy1))
            // Orb 2
            val cx2 = orb2x * size.width; val cy2 = orb2y * size.height; val r2 = 140f * density
            drawCircle(Brush.radialGradient(listOf(Color(0xFFB8C8D8).copy(alpha = 0.03f), Color.Transparent), center = Offset(cx2, cy2), radius = r2), r2, Offset(cx2, cy2))
            // Orb 3
            val cx3 = orb3x * size.width; val cy3 = orb3y * size.height; val r3 = 200f * density
            drawCircle(Brush.radialGradient(listOf(Color(0xFFD0C0B0).copy(alpha = 0.03f), Color.Transparent), center = Offset(cx3, cy3), radius = r3), r3, Offset(cx3, cy3))
            // Top-left highlight
            drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.03f), Color.Transparent), center = Offset(80f, 120f), radius = 300f * density), 300f * density, Offset(80f, 120f))
        }

        when {
            uiState.isLoading -> {
                Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = WarmGold, strokeWidth = 2.dp, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.height(16.dp))
                    Text(str.get("loading"), color = TextTertiary, fontSize = 13.sp, letterSpacing = 3.sp)
                }
            }
            uiState.exhibitions.isEmpty() -> {
                Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(str.get("gallery_flow"), color = WarmGold, fontSize = 28.sp, letterSpacing = 6.sp, fontWeight = FontWeight.Light)
                    Spacer(Modifier.height(12.dp))
                    Text(str.get("go_to_library"), color = TextTertiary, fontSize = 13.sp, letterSpacing = 2.sp)
                }
            }
            else -> ExhibitionFlow(exhibitions = uiState.exhibitions, onExhibitionClick = onExhibitionClick,
                onDelete = { viewModel.deleteExhibition(it) },
                onUpdate = { viewModel.updateExhibition(it) },
                autoScroll = autoScroll,
                scrollIntervalMs = scrollIntervalMs,
                str = str,
                modifier = Modifier.fillMaxSize())
        }
        // Top bar backdrop
        Box(
            Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(100.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(DeepSeaBlue.copy(alpha = 0.85f), DeepSeaBlue.copy(alpha = 0.3f), Color.Transparent)
                    )
                )
        )

        // Title
        Text(str.get("gallery_flow"),
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 54.dp),
            color = WarmGold.copy(alpha = 0.7f), fontSize = 13.sp, letterSpacing = 8.sp, fontWeight = FontWeight.Light)

        // Settings icon
        IconButton(
            onClick = onSettingsClick,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 42.dp, end = 12.dp)
                .size(40.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White.copy(alpha = 0.04f))
        ) {
            Text("⚙", color = WarmGold.copy(alpha = 0.55f), fontSize = 20.sp)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
private fun ExhibitionFlow(
    exhibitions: List<Exhibition>,
    onExhibitionClick: (Exhibition) -> Unit,
    onDelete: (Exhibition) -> Unit,
    onUpdate: (Exhibition) -> Unit,
    autoScroll: Boolean,
    scrollIntervalMs: Int = 6000,
    str: com.galleryflow.ui.settings.AppStrings.Holder? = null,
    modifier: Modifier = Modifier
) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val vib = ctx.getSystemService(android.content.Context.VIBRATOR_SERVICE) as android.os.Vibrator
    val pagerState = rememberPagerState(pageCount = { exhibitions.size })
    val breathe = rememberInfiniteTransition(label = "b")
    // Auto scroll — continuous smooth drift
    if (autoScroll && exhibitions.size > 1) {
        val scrollSpeed = remember { Animatable(0f) }
        LaunchedEffect(Unit) {
            while (true) {
                scrollSpeed.snapTo(0f)
                scrollSpeed.animateTo(1f, animationSpec = tween(scrollIntervalMs, easing = LinearEasing))
                if (pagerState.currentPage < exhibitions.size - 1) {
                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                } else {
                    pagerState.animateScrollToPage(0)
                }
            }
        }
    }
    val breatheOff by breathe.animateFloat(1f, 1.04f, infiniteRepeatable(tween(4000, easing = FastOutSlowInEasing), RepeatMode.Reverse), "b")

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        HorizontalPager(state = pagerState, modifier = Modifier.fillMaxWidth().height(480.dp),
            contentPadding = PaddingValues(horizontal = 56.dp), pageSpacing = 16.dp, beyondViewportPageCount = 2,
            key = { exhibitions[it].id }
        ) { page ->
            val exhibition = exhibitions[page]
            val offset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
            val absOff = offset.absoluteValue.coerceIn(0f, 1f)
            val focused = absOff < 0.05f
            val scale = lerp(0.88f, if (focused) breatheOff else 1f, 1f - absOff * 0.7f)
            val alpha = lerp(0.55f, 1f, 1f - absOff * 0.6f)
            val rotY = offset * 12f
            var showActions by remember { mutableStateOf(false) }
            var showDeleteConfirm by remember { mutableStateOf(false) }
            var showEditDialog by remember { mutableStateOf(false) }
            var editTitle by remember(exhibition.id) { mutableStateOf(exhibition.title) }
            var editNarrative by remember(exhibition.id) { mutableStateOf(exhibition.narrative) }

            Card(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.85f)
                .graphicsLayer { scaleX = scale; scaleY = scale; rotationY = rotY; this.alpha = alpha; cameraDistance = 16f * density; shadowElevation = if (focused) 24f else 4f }
                .clip(RoundedCornerShape(20.dp))
                .combinedClickable(
                    onClick = {
                        vib.vibrate(android.os.VibrationEffect.createOneShot(25, 255))
                        onExhibitionClick(exhibition)
                    },
                    onLongClick = {
                        vib.vibrate(android.os.VibrationEffect.createOneShot(25, 255))
                        editTitle = exhibition.title
                        editNarrative = exhibition.narrative
                        showActions = true
                    }
                ),
                shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current).data(exhibition.coverPhoto.uri).crossfade(600).size(1024).build(),
                        contentDescription = exhibition.title, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop
                    )
                    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent, Color.Black.copy(alpha = 0.55f)))))
                    Column(Modifier.align(Alignment.BottomStart).padding(24.dp)
                        .graphicsLayer { rotationY = -rotY; cameraDistance = 16f * density }
                    ) {
                        // Theme label — smooth alpha from offset
                        val themeAlpha = lerp(0.35f, 0.85f, 1f - absOff * 2f).coerceIn(0.35f, 1f)
                        Text(exhibition.theme.uppercase(),
                            color = WarmGold.copy(alpha = themeAlpha),
                            fontSize = 10.sp, letterSpacing = 4.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(exhibition.title,
                            color = TextPrimary, fontSize = 24.sp, letterSpacing = 2.sp,
                            fontWeight = FontWeight.Normal, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.height(4.dp))

                        // Narrative — Apple-style reveal: fade + slide up
                        AnimatedVisibility(
                            visible = focused,
                            enter = fadeIn(tween(350, easing = FastOutSlowInEasing)) +
                                slideInVertically(tween(400, easing = FastOutSlowInEasing)) { it / 3 },
                            exit = fadeOut(tween(250, easing = FastOutSlowInEasing)) +
                                slideOutVertically(tween(250, easing = FastOutSlowInEasing)) { it / 3 }
                        ) {
                            Column {
                                Text(exhibition.narrative.take(90),
                                    color = TextSecondary, fontSize = 13.sp, lineHeight = 18.sp, maxLines = 2)
                                Spacer(Modifier.height(6.dp))
                            }
                        }

                        Text("${exhibition.photoCount} " + (str?.get("photos_unit") ?: "photos"),
                            color = TextTertiary, fontSize = 11.sp, letterSpacing = 2.sp)
                    }
                    FilmGrainOverlay(density = 0.02f, dotAlpha = 0.03f)
                }
            }

            // ── Long press action dialog ──
            if (showActions) {
                AlertDialog(
                    onDismissRequest = { showActions = false },
                    title = { Text(exhibition.title, color = TextPrimary, fontSize = 16.sp) },
                    text = {
                        Column {
                            TextButton(onClick = { showActions = false; showEditDialog = true },
                                modifier = Modifier.fillMaxWidth()) {
                                Text(str?.get("edit_info_btn") ?: "Edit Info", color = WarmGold, fontSize = 14.sp, letterSpacing = 1.sp)
                            }
                            TextButton(onClick = { showActions = false; showDeleteConfirm = true },
                                modifier = Modifier.fillMaxWidth()) {
                                Text(str?.get("delete_btn") ?: "Delete", color = Color(0xFFE06060), fontSize = 14.sp, letterSpacing = 1.sp)
                            }
                        }
                    },
                    confirmButton = {},
                    dismissButton = { TextButton(onClick = { showActions = false }) { Text(str?.get("cancel") ?: "Cancel", color = TextTertiary) } },
                    containerColor = Color(0xFF1A1C24)
                )
            }

            // ── Edit exhibition dialog ──
            if (showEditDialog) {
                var editTheme by remember { mutableStateOf(exhibition.theme) }
                var customThemeText by remember { mutableStateOf("") }
                val ctx = LocalContext.current
                val editStr = com.galleryflow.ui.settings.AppStrings.remember(ctx)

                // Load custom themes for edit dialog
                val editPrefs = remember { ctx.getSharedPreferences("gallery_custom_themes", android.content.Context.MODE_PRIVATE) }
                val customSet = remember { editPrefs.getStringSet("custom_themes", emptySet()) ?: emptySet() }
                val allEditThemes = CreateExhibitionViewModel.THEMES + customSet.map { label ->
                    "custom_${label.lowercase().replace(Regex("[\\s/]+"), "_").replace(Regex("[^a-z0-9_]"), "")}" to label
                }

                AlertDialog(
                    onDismissRequest = { showEditDialog = false },
                    title = { Text(editStr.get("edit_exhibition"), color = TextPrimary, fontSize = 15.sp) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.heightIn(max = 400.dp).verticalScroll(rememberScrollState())) {
                            OutlinedTextField(value = editTitle, onValueChange = { editTitle = it },
                                label = { Text(editStr.get("edit_title"), color = TextTertiary) }, singleLine = true,
                                colors = editFieldColors(), modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = editNarrative, onValueChange = { editNarrative = it },
                                label = { Text(editStr.get("edit_narrative"), color = TextTertiary) }, maxLines = 3,
                                colors = editFieldColors(), modifier = Modifier.fillMaxWidth())

                            Text(editStr.get("edit_theme"), color = TextTertiary, fontSize = 11.sp, letterSpacing = 2.sp)
                            // Theme chips
                            Spacer(Modifier.height(4.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                allEditThemes.take(10).forEach { (key, label) ->
                                    val sel = editTheme == key
                                    Box(Modifier.clip(RoundedCornerShape(16.dp)).background(if (sel) WarmGold.copy(alpha = 0.2f) else Color.Transparent)
                                        .border(0.5.dp, if (sel) WarmGold else TextTertiary.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                                        .clickable { editTheme = key }.padding(horizontal = 10.dp, vertical = 5.dp)) {
                                        Text(label, color = if (sel) WarmGold else TextSecondary, fontSize = 11.sp)
                                    }
                                }
                            }
                            // Custom theme input
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(value = customThemeText, onValueChange = { if (it.length <= 12) customThemeText = it },
                                    modifier = Modifier.weight(1f).height(44.dp), singleLine = true,
                                    placeholder = { Text("…", color = TextTertiary.copy(alpha = 0.3f), fontSize = 11.sp) },
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
                                    colors = editFieldColors(), shape = RoundedCornerShape(16.dp))
                                Spacer(Modifier.width(6.dp))
                                TextButton(onClick = {
                                    val t = customThemeText.trim()
                                    if (t.isNotBlank()) { editTheme = "custom_${t.lowercase().replace(Regex("[\\s/]+"), "_")}"; editPrefs.edit().putStringSet("custom_themes", (customSet + t).toSet()).apply(); customThemeText = "" }
                                }) { Text("+", color = WarmGold, fontSize = 16.sp) }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            val updated = exhibition.copy(title = editTitle.ifBlank { exhibition.title }, narrative = editNarrative.ifBlank { exhibition.narrative }, theme = editTheme)
                            showEditDialog = false; onUpdate(updated)
                        }) { Text(editStr.get("save_btn"), color = WarmGold) }
                    },
                    dismissButton = { TextButton(onClick = { showEditDialog = false }) { Text(editStr.get("cancel"), color = TextTertiary) } },
                    containerColor = Color(0xFF1A1C24)
                )
            }

            // ── Delete confirmation ──
            if (showDeleteConfirm) {
                AlertDialog(
                    onDismissRequest = { showDeleteConfirm = false },
                    title = { Text(str?.get("delete_exhibition") ?: "Delete Exhibition", color = TextPrimary) },
                    text = { Text(str?.fmt("delete_warning", exhibition.title) ?: "\"${exhibition.title}\" will be permanently removed.", color = TextSecondary) },
                    confirmButton = { TextButton(onClick = { showDeleteConfirm = false; onDelete(exhibition) }) { Text(str?.get("delete_btn") ?: "Delete", color = Color(0xFFE06060)) } },
                    dismissButton = { TextButton(onClick = { showDeleteConfirm = false }) { Text(str?.get("cancel") ?: "Cancel", color = TextTertiary) } },
                    containerColor = Color(0xFF1A1C24)
                )
            }
        }
    }
}
private fun lerp(a: Float, b: Float, t: Float) = a + (b - a) * t.coerceIn(0f, 1f)

@Composable
private fun editFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextSecondary,
    focusedBorderColor = WarmGold,
    unfocusedBorderColor = TextTertiary.copy(alpha = 0.3f),
    cursorColor = WarmGold,
    focusedContainerColor = Color.Transparent,
    unfocusedContainerColor = Color.Transparent
)
