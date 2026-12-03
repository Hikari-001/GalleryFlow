package com.galleryflow.data.model

import androidx.compose.ui.graphics.Color
import com.galleryflow.ui.theme.WarmGold
import com.galleryflow.ui.theme.MistBlue

/**
 * User-adjustable color grading profile applied to the 3D gallery.
 *
 * All values are normalized 0..1 unless noted otherwise.
 */
data class ColorProfile(
    /** 0=cool blue tone, 1=warm gold tone */
    val warmth: Float = 0f,
    /** 0=black & white, 1=natural, >1=more vivid */
    val saturation: Float = 1f, // 1 = no saturation change
    /** -1.0 (dark) to +1.0 (bright) */
    val brightness: Float = 0.0f,
    /** -1.0 (flat) to +1.0 (high contrast) */
    val contrast: Float = 0.0f,
    /** 0=none, 1=full vignette */
    val vignetteStrength: Float = 0f,
    /** 0=none, 1=heavy grain */
    val grainStrength: Float = 0f
) {
    /** Resolved warmth color for use in overlays/tint */
    val warmthColor: Color
        get() = lerpColor(MistBlue, WarmGold, warmth)

    companion object {
        val Default = ColorProfile()
        val WarmCinema = ColorProfile(warmth = 0.75f, saturation = 0.7f, brightness = 0.05f, vignetteStrength = 0.7f)
        val CoolMood = ColorProfile(warmth = 0.2f, saturation = 0.6f, brightness = -0.05f, vignetteStrength = 0.5f)
        val VividPop = ColorProfile(warmth = 0.5f, saturation = 1.3f, brightness = 0.1f, contrast = 0.15f)
        val VintageFilm = ColorProfile(warmth = 0.7f, saturation = 0.4f, brightness = -0.08f, contrast = 0.1f, grainStrength = 0.1f)

        private fun lerpColor(a: Color, b: Color, fraction: Float): Color {
            val f = fraction.coerceIn(0f, 1f)
            return Color(
                red = a.red + (b.red - a.red) * f,
                green = a.green + (b.green - a.green) * f,
                blue = a.blue + (b.blue - a.blue) * f,
                alpha = a.alpha + (b.alpha - a.alpha) * f
            )
        }
    }
}
