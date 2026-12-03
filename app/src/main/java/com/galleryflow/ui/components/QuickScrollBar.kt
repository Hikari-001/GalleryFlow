package com.galleryflow.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import com.galleryflow.ui.theme.WarmGold
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun QuickScrollBar(state: LazyGridState, modifier: Modifier = Modifier) {
    val total = state.layoutInfo.totalItemsCount
    if (total <= 1) return

    var barH by remember { mutableFloatStateOf(0f) }
    var dragging by remember { mutableStateOf(false) }
    var visible by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(state.firstVisibleItemIndex) {
        visible = true; delay(1500); visible = false
    }
    val alpha by animateFloatAsState(if (visible || dragging) 1f else 0f, tween(300), label = "sba")

    // Estimate total content height: each row ~130dp tall (thumbnail + spacing)
    val rowH = 140f
    val rows = (total + 2) / 3 // 3 columns
    val totalH = (rows * rowH).toFloat()
    val viewH = state.layoutInfo.viewportSize.height.toFloat()
    if (viewH <= 0f || barH <= 0f) return

    val thumbH = (viewH / totalH * barH).coerceIn(40f, barH * 0.8f)
    val maxOff = (totalH - viewH).coerceAtLeast(1f)
    val curRow = state.firstVisibleItemIndex / 3
    val curOff = (curRow * rowH + state.firstVisibleItemScrollOffset.toFloat() * (rowH / 400f)).coerceIn(0f, maxOff)
    val thumbY = (curOff / maxOff) * (barH - thumbH)

    Box(
        modifier
            .fillMaxHeight()
            .width(8.dp)
            .onSizeChanged { barH = it.height.toFloat() }
            .pointerInput(total) {
                detectVerticalDragGestures(
                    onDragStart = { dragging = true; visible = true },
                    onDragEnd = { dragging = false },
                    onDragCancel = { dragging = false }
                ) { _, dragAmount ->
                    val ratio = dragAmount / barH
                    val targetOff = (curOff + ratio * maxOff).coerceIn(0f, maxOff)
                    val targetItem = ((targetOff / rowH).toInt() * 3).coerceIn(0, total - 1)
                    scope.launch { state.animateScrollToItem(targetItem) }
                }
            }
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .offset(y = thumbY.dp)
                .height(thumbH.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(if (alpha > 0.05f) WarmGold.copy(alpha = alpha * 0.5f) else Color.Transparent)
        )
    }
}
