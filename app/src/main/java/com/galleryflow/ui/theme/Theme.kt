package com.galleryflow.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.galleryflow.ui.settings.SettingsManager

@Composable
fun GalleryFlowTheme(content: @Composable () -> Unit) {
    val ctx = LocalContext.current
    val s = SettingsManager.get(ctx)
    // Read version to trigger recomposition on any settings change
    @Suppress("UNUSED_VARIABLE")
    val recomposeKey = s.version
    val palette = s.getThemeColors()

    val scheme = if (palette.isLight) {
        lightColorScheme(
            primary = palette.accent,
            onPrimary = palette.background,
            secondary = palette.accentSecondary,
            onSecondary = palette.background,
            background = palette.background,
            onBackground = palette.textPrimary,
            surface = palette.surface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.shadow,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.accent.copy(alpha = 0.12f)
        )
    } else {
        darkColorScheme(
            primary = palette.accent,
            onPrimary = palette.background,
            secondary = palette.accentSecondary,
            onSecondary = palette.background,
            background = palette.background,
            onBackground = palette.textPrimary,
            surface = palette.surface,
            onSurface = palette.textPrimary,
            surfaceVariant = CardSurface,
            onSurfaceVariant = palette.textSecondary,
            outline = CardSurfaceHover
        )
    }

    // Update global color references so all screens reflect the theme change immediately
    DeepSeaBlue = palette.background
    CinemaGray = palette.surface
    WarmGold = palette.accent
    MistBlue = palette.accentSecondary
    TextPrimary = palette.textPrimary
    TextSecondary = palette.textSecondary

    // Apply the selected font preset
    val typography = galleryTypography(s.fontPreset)

    MaterialTheme(
        colorScheme = scheme,
        typography = typography,
        content = content
    )
}
