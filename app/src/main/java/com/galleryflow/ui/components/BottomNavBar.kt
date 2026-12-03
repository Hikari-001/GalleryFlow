package com.galleryflow.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.TheaterComedy
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.TheaterComedy
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.galleryflow.ui.settings.AppStrings
import com.galleryflow.ui.theme.WarmGold

@Composable
fun GalleryBottomNavBar(
    currentRoute: String,
    onFlowClick: () -> Unit,
    onLibraryClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ctx = LocalContext.current
    val str = AppStrings.remember(ctx)

    val isFlow = currentRoute == "flow"

    // ── Elastic scale for selected icon ──
    val flowScale by animateFloatAsState(
        targetValue = if (isFlow) 1.18f else 1f,
        animationSpec = spring(dampingRatio = 0.35f, stiffness = 400f),
        label = "fs"
    )
    val libScale by animateFloatAsState(
        targetValue = if (!isFlow) 1.18f else 1f,
        animationSpec = spring(dampingRatio = 0.35f, stiffness = 400f),
        label = "ls"
    )

    // ── Colors ──
    val flowColor by animateColorAsState(
        targetValue = if (isFlow) WarmGold else Color.White.copy(alpha = 0.3f),
        animationSpec = tween(400), label = "fc"
    )
    val libColor by animateColorAsState(
        targetValue = if (!isFlow) WarmGold else Color.White.copy(alpha = 0.3f),
        animationSpec = tween(400), label = "lc"
    )

    // Floating pill: centered, narrower than full width, with bottom margin
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 64.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        // ═══ Floating pill capsule ═══
        Box(
            Modifier
                .width(336.dp)
                .height(68.dp)
                .clip(RoundedCornerShape(34.dp))
                .background(Color.Black.copy(alpha = 0.45f))
                .border(0.5.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(34.dp))
                .drawBehind { drawPillGlow(size) }
        ) {
            Row(
                Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Flow
                PillItem(
                    icon = if (isFlow) Icons.Filled.TheaterComedy else Icons.Outlined.TheaterComedy,
                    label = str.get("nav_flow"),
                    tint = flowColor,
                    scale = flowScale,
                    isSelected = isFlow,
                    onClick = onFlowClick
                )
                // Library
                PillItem(
                    icon = if (!isFlow) Icons.Filled.PhotoLibrary else Icons.Outlined.PhotoLibrary,
                    label = str.get("nav_library"),
                    tint = libColor,
                    scale = libScale,
                    isSelected = !isFlow,
                    onClick = onLibraryClick
                )
            }
        }
    }
}

@Composable
private fun PillItem(
    icon: ImageVector,
    label: String,
    tint: Color,
    scale: Float,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .scale(scale),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(28.dp)
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            color = tint,
            fontSize = 12.sp,
            fontWeight = FontWeight.Normal,
            letterSpacing = 1.sp
        )
        // Light bar — centered, wider than icon with natural fade
        Spacer(Modifier.height(4.dp))
        Box(
            Modifier
                .width(48.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(1.5.dp))
                .background(
                    Brush.horizontalGradient(
                        0.0f to Color.Transparent,
                        0.2f to if (isSelected) WarmGold.copy(alpha = 0.3f) else Color.Transparent,
                        0.5f to if (isSelected) WarmGold.copy(alpha = 0.9f) else Color.Transparent,
                        0.8f to if (isSelected) WarmGold.copy(alpha = 0.3f) else Color.Transparent,
                        1.0f to Color.Transparent
                    )
                )
        )
    }
}

// ── Inner soft glow inside the pill ──
private fun DrawScope.drawPillGlow(size: Size) {
    // Soft warm ambient inside the capsule
    drawRoundRect(
        Brush.radialGradient(
            listOf(Color.White.copy(alpha = 0.02f), Color.Transparent),
            center = Offset(size.width / 2, size.height / 3),
            radius = size.width * 0.6f
        ),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(34f, 34f)
    )
}
