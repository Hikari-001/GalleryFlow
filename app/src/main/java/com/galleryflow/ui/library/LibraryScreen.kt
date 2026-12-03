package com.galleryflow.ui.library

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.galleryflow.data.model.Photo
import com.galleryflow.ui.components.QuickScrollBar
import com.galleryflow.ui.settings.AppStrings
import com.galleryflow.ui.theme.*

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LibraryScreen(
    onCreateExhibition: (List<Photo>) -> Unit,
    viewModel: LibraryViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val str = AppStrings.remember(context)

    // Permission handling
    var hasPermission by remember { mutableStateOf(true) }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        hasPermission = permissions.values.all { it }
        if (hasPermission) viewModel.loadPhotos()
    }

    LaunchedEffect(Unit) {
        val perms = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(Manifest.permission.READ_MEDIA_IMAGES)
        } else {
            arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        permissionLauncher.launch(perms)
    }

    Scaffold(
        modifier = modifier,
        containerColor = Color.Transparent,
        bottomBar = {
            // Selection action bar
            AnimatedVisibility(
                visible = uiState.isSelectionMode && uiState.selectionCount > 0,
                enter = slideInVertically(initialOffsetY = { it }),
                exit = slideOutVertically(targetOffsetY = { it })
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Color.Black.copy(alpha = 0.9f),
                    tonalElevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = str.fmt("selected_count", uiState.selectionCount),
                            color = TextPrimary,
                            fontSize = 14.sp
                        )
                        Button(
                            onClick = {
                                val selected = viewModel.getSelectedPhotos()
                                viewModel.exitSelectionMode()
                                onCreateExhibition(selected)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = WarmGold
                            )
                        ) {
                            Icon(
                                Icons.Outlined.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(str.get("create_exhibition_title"), color = DeepSeaBlue)
                        }
                    }
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when {
                uiState.isLoading -> {
                    Text(
                        str.get("loading"), color = TextTertiary,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                uiState.error != null -> {
                    Text(uiState.error!!, color = TextSecondary,
                        modifier = Modifier.align(Alignment.Center))
                }
                uiState.photos.isEmpty() -> {
                    Text(str.get("no_photos"), color = TextTertiary,
                        modifier = Modifier.align(Alignment.Center))
                }
                else -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        items(uiState.photos, key = { it.id }) { photo ->
                            SelectablePhotoThumbnail(
                                photo = photo,
                                isSelected = uiState.selectedPhotos.contains(photo.id),
                                isSelectionMode = uiState.isSelectionMode,
                                onLongClick = {
                                    viewModel.enterSelectionMode()
                                    viewModel.togglePhotoSelection(photo.id)
                                },
                                onTap = {
                                    if (uiState.isSelectionMode) {
                                        viewModel.togglePhotoSelection(photo.id)
                                    }
                                }
                            )
                        }
                    }

                    // Selection mode hint
                    if (!uiState.isSelectionMode) {
                        Text(
                            text = str.get("long_press_hint"),
                            color = TextTertiary.copy(alpha = 0.4f),
                            fontSize = 11.sp,
                            letterSpacing = 1.sp,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 16.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SelectablePhotoThumbnail(
    photo: Photo,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    onLongClick: () -> Unit,
    onTap: () -> Unit
) {
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(4.dp))
            .combinedClickable(
                onClick = onTap,
                onLongClick = onLongClick
            )
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(photo.uri)
                .crossfade(300)
                .size(256)
                .build(),
            contentDescription = photo.displayName,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Selection overlay
        if (isSelectionMode) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        if (isSelected) Color.Black.copy(alpha = 0.3f)
                        else Color.Black.copy(alpha = 0.5f)
                    )
            )

            // Check circle
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(22.dp)
                    .background(
                        if (isSelected) WarmGold else Color.Transparent,
                        CircleShape
                    )
                    .then(
                        if (!isSelected) Modifier.background(
                            Color.White.copy(alpha = 0.3f), CircleShape
                        ) else Modifier
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Icon(
                        Icons.Filled.Check,
                        contentDescription = "Selected",
                        tint = DeepSeaBlue,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}
