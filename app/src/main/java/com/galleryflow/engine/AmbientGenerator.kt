package com.galleryflow.engine

import androidx.compose.ui.graphics.Color

/**
 * Generates dynamic background tones that shift slowly over time.
 * No static backgrounds. Uses preset cinematic palettes.
 */
class AmbientGenerator {

    private val palettes = listOf(
        Pair(Color(0xFF0B0D12), Color(0xFF0F1118)),
        Pair(Color(0xFF0A0C11), Color(0xFF0D1016)),
        Pair(Color(0xFF0C0E13), Color(0xFF0E1015))
    )

    private var currentIndex = 0
    private var blendFactor = 0f

    fun getBackground(time: Float): Pair<Color, Color> {
        val idx = ((time * 0.05f) % palettes.size).toInt()
        val next = (idx + 1) % palettes.size
        val t = ((time * 0.05f) % 1f)

        val a = palettes[idx]
        val b = palettes[next]

        val blended = Color(
            (a.first.red + (b.first.red - a.first.red) * t).coerceIn(0f, 1f),
            (a.first.green + (b.first.green - a.first.green) * t).coerceIn(0f, 1f),
            (a.first.blue + (b.first.blue - a.first.blue) * t).coerceIn(0f, 1f)
        )
        val tint = Color(
            (a.second.red + (b.second.red - a.second.red) * t).coerceIn(0f, 1f),
            (a.second.green + (b.second.green - a.second.green) * t).coerceIn(0f, 1f),
            (a.second.blue + (b.second.blue - a.second.blue) * t).coerceIn(0f, 1f)
        )
        return Pair(blended, tint)
    }

    /** No-op — palette sampling not needed with preset approach */
    fun updatePalette(bitmaps: List<*>?) {}
}
