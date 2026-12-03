package com.galleryflow.ui.exhibition

import androidx.compose.animation.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.galleryflow.data.model.Photo
import com.galleryflow.ui.settings.AppStrings
import com.galleryflow.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CreateExhibitionScreen(
    selectedPhotos: List<Photo>,
    onBack: () -> Unit,
    onCreated: () -> Unit,
    viewModel: CreateExhibitionViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val ctx = LocalContext.current
    val str = AppStrings.remember(ctx)
    val vib = ctx.getSystemService(android.content.Context.VIBRATOR_SERVICE) as android.os.Vibrator

    LaunchedEffect(selectedPhotos) {
        viewModel.initPhotos(selectedPhotos)
    }

    // Navigate on save
    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) onCreated()
    }

    Scaffold(
        modifier = modifier,
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text(str.get("new_exhibition"), color = TextPrimary, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = TextSecondary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp)
                .background(DeepSeaBlue),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Photo preview strip
            Text(str.get("selected_photos") + " (${uiState.selectedPhotos.size})",
                color = TextTertiary, fontSize = 11.sp, letterSpacing = 2.sp)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(uiState.selectedPhotos) { photo ->
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(photo.uri).crossfade(300).size(128).build(),
                        contentDescription = photo.displayName,
                        modifier = Modifier
                            .size(80.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            // Title input
            OutlinedTextField(
                value = uiState.title,
                onValueChange = viewModel::updateTitle,
                label = { Text(str.get("title_field"), color = TextTertiary) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextSecondary,
                    focusedBorderColor = WarmGold,
                    unfocusedBorderColor = TextTertiary.copy(alpha = 0.3f),
                    cursorColor = WarmGold
                )
            )

            // Narrative input
            OutlinedTextField(
                value = uiState.narrative,
                onValueChange = viewModel::updateNarrative,
                label = { Text(str.get("narrative_field"), color = TextTertiary) },
                maxLines = 3,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextSecondary,
                    focusedBorderColor = WarmGold,
                    unfocusedBorderColor = TextTertiary.copy(alpha = 0.3f),
                    cursorColor = WarmGold
                )
            )

            // Theme picker
            Text(str.get("theme_field"), color = TextTertiary, fontSize = 11.sp, letterSpacing = 2.sp)
            val allThemes = viewModel.allThemes()
            val customList by viewModel.customThemes.collectAsState()
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                allThemes.forEach { (key, label) ->
                    val isBuiltIn = CreateExhibitionViewModel.THEMES.any { it.first == key }
                    ThemeChip(
                        label = label,
                        isSelected = uiState.theme == key,
                        isCustom = !isBuiltIn,
                        onClick = { viewModel.updateTheme(key) },
                        onLongClick = if (!isBuiltIn) {
                            { viewModel.removeCustomTheme(label) }
                        } else null
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            // Custom theme input — outside FlowRow to get full width
            CustomThemeInput(onAdd = { viewModel.addCustomTheme(it) })

            Spacer(Modifier.weight(1f))

            // Create button
            Button(
                onClick = {
                    vib.vibrate(android.os.VibrationEffect.createOneShot(25, 255))
                    viewModel.saveExhibition()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                enabled = !uiState.isSaving && uiState.selectedPhotos.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = WarmGold),
                shape = RoundedCornerShape(14.dp)
            ) {
                if (uiState.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = DeepSeaBlue,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.Filled.Check, null, tint = DeepSeaBlue)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        str.get("create_exhibition_title"),
                        color = DeepSeaBlue,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 1.sp
                    )
                }
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ThemeChip(label: String, isSelected: Boolean, isCustom: Boolean = false, onClick: () -> Unit, onLongClick: (() -> Unit)? = null) {
    val bg = if (isSelected) WarmGold.copy(alpha = 0.2f) else Color.Transparent
    val borderColor = if (isSelected) WarmGold else {
        if (isCustom) WarmGold.copy(alpha = 0.3f) else TextTertiary.copy(alpha = 0.2f)
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .border(0.5.dp, borderColor, RoundedCornerShape(20.dp))
            .then(
                if (onLongClick != null) Modifier.combinedClickable(onClick = onClick, onLongClick = onLongClick)
                else Modifier.clickable(onClick = onClick)
            )
            .padding(horizontal = 14.dp, vertical = 7.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (isCustom) {
                Text("✦ ", color = WarmGold.copy(alpha = 0.5f), fontSize = 9.sp)
            }
            Text(
                text = label,
                color = if (isSelected) WarmGold else TextSecondary,
                fontSize = 12.sp,
                letterSpacing = 1.sp
            )
        }
    }
}

@Composable
private fun CustomThemeInput(onAdd: (String) -> Unit) {
    var text by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    if (!expanded) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .border(0.5.dp, TextTertiary.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
                .clickable { expanded = true }
                .padding(horizontal = 12.dp, vertical = 7.dp)
        ) {
            Text("+", color = TextTertiary.copy(alpha = 0.5f), fontSize = 14.sp)
        }
    } else {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = text,
                onValueChange = { if (it.length <= 16) text = it },
                modifier = Modifier.weight(1f),
                singleLine = true,
                placeholder = { Text("new theme", color = TextTertiary.copy(alpha = 0.3f), fontSize = 11.sp) },
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = WarmGold,
                    unfocusedBorderColor = TextTertiary.copy(alpha = 0.3f),
                    cursorColor = WarmGold,
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent
                ),
                shape = RoundedCornerShape(20.dp),
                keyboardOptions = KeyboardOptions(imeAction = androidx.compose.ui.text.input.ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = {
                    if (text.isNotBlank()) { onAdd(text.trim()); text = ""; expanded = false }
                })
            )
            Spacer(Modifier.width(4.dp))
            IconButton(onClick = {
                if (text.isNotBlank()) { onAdd(text.trim()); text = "" }
                expanded = false
            }, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Filled.Check, "Add", tint = WarmGold, modifier = Modifier.size(18.dp))
            }
            IconButton(onClick = { text = ""; expanded = false }, modifier = Modifier.size(32.dp)) {
                Text("✕", color = TextTertiary, fontSize = 13.sp)
            }
        }
    }
}
