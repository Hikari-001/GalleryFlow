package com.galleryflow.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Returns the typography for the given font preset.
 * Each preset uses a distinct system FontFamily to ensure
 * the font change is visible across all screens.
 */
fun galleryTypography(fontPreset: String): Typography {
    val family = when (fontPreset) {
        "modern_sans" -> FontFamily.SansSerif
        "serif_museum" -> FontFamily.Serif
        "mono_archive" -> FontFamily.Monospace
        "elegant_serif" -> FontFamily.Cursive
        "japanese_minimal" -> FontFamily.Default // best CJK rendering
        "system_font" -> FontFamily.Default
        else -> FontFamily.Default
    }

    // Thin weight for body text in Serif families
    val bodyWeight = when (fontPreset) {
        "elegant_serif" -> FontWeight.Normal
        "mono_archive" -> FontWeight.Light
        else -> FontWeight.Light
    }

    return Typography(
        displayLarge = TextStyle(
            fontFamily = family, fontWeight = FontWeight.Light,
            fontSize = 36.sp, lineHeight = 44.sp, letterSpacing = 2.sp
        ),
        displayMedium = TextStyle(
            fontFamily = family, fontWeight = FontWeight.Light,
            fontSize = 28.sp, lineHeight = 36.sp, letterSpacing = 1.5.sp
        ),
        headlineLarge = TextStyle(
            fontFamily = family, fontWeight = FontWeight.Normal,
            fontSize = 24.sp, lineHeight = 32.sp, letterSpacing = 1.sp
        ),
        headlineMedium = TextStyle(
            fontFamily = family, fontWeight = FontWeight.Normal,
            fontSize = 20.sp, lineHeight = 28.sp, letterSpacing = 0.5.sp
        ),
        titleLarge = TextStyle(
            fontFamily = family, fontWeight = FontWeight.Medium,
            fontSize = 18.sp, lineHeight = 26.sp
        ),
        titleMedium = TextStyle(
            fontFamily = family, fontWeight = FontWeight.Normal,
            fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.5.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = family, fontWeight = bodyWeight,
            fontSize = 16.sp, lineHeight = 24.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = family, fontWeight = bodyWeight,
            fontSize = 14.sp, lineHeight = 20.sp
        ),
        labelMedium = TextStyle(
            fontFamily = family, fontWeight = FontWeight.Light,
            fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 2.sp
        )
    )
}
