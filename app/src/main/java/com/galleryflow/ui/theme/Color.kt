package com.galleryflow.ui.theme

import androidx.compose.ui.graphics.Color

// ── Background palette ──
var DeepSeaBlue = Color(0xFF0B0F14)
    internal set
var CinemaGray = Color(0xFF0E1117)
    internal set
val CardSurface = Color(0x0AFFFFFF)       // rgba(255,255,255,0.04)
val CardSurfaceHover = Color(0x0FFFFFFF)  // rgba(255,255,255,0.06)

// ── Accent palette (mutable for custom theme override) ──
var WarmGold = Color(0xFFC7B8A5)
    internal set
var MistBlue = Color(0xFFA7B3C2)
    internal set

// ── Text palette ──
var TextPrimary = Color(0xCCFFFFFF)       // 80% white
    internal set
var TextSecondary = Color(0x66FFFFFF)     // 40% white
    internal set
val TextTertiary = Color(0x33FFFFFF)      // 20% white

// ── Overlay palette ──
val GrainColor = Color(0x08FFFFFF)        // ~3% white dots for film grain
val VignetteEdge = Color(0xFF0B0F14)      // matches DeepSeaBlue
