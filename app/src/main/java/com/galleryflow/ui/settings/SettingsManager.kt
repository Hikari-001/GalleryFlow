package com.galleryflow.ui.settings

import android.content.Context
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.graphics.Color

/**
 * Global settings persisted in SharedPreferences.
 * Controls: language, theme color (with full custom palette),
 * auto-scroll, font, API key, about.
 */
class SettingsManager(context: Context) {
    private val p = context.getSharedPreferences("gallery_settings", Context.MODE_PRIVATE)

    // Version counter — incremented on any change, read by composables to trigger recomposition
    private val _version = mutableIntStateOf(0)
    val version: Int get() = _version.intValue

    private fun touch() { _version.intValue++ }

    // ── Onboarding ──
    var hasSeenOnboarding: Boolean get() = p.getBoolean("has_seen_onboarding", false)
        set(v) { p.edit().putBoolean("has_seen_onboarding", v).apply(); touch() }

    // ── Language ──
    var language: String get() = p.getString("language", "zh") ?: "zh"
        set(v) { p.edit().putString("language", v).apply(); touch() }

    // ── Theme Color Preset ──
    var themePreset: String get() = p.getString("theme_preset", "deep_sea") ?: "deep_sea"
        set(v) { p.edit().putString("theme_preset", v).apply(); touch() }

    // ── Custom Palette: Background / Surfaces ──
    var customPrimary: Long get() = p.getLong("custom_primary", 0xFF0B0F14)
        set(v) { p.edit().putLong("custom_primary", v).apply(); touch() }
    var customSecondary: Long get() = p.getLong("custom_secondary", 0xFF1A1C22)
        set(v) { p.edit().putLong("custom_secondary", v).apply(); touch() }
    var customShadow: Long get() = p.getLong("custom_shadow", 0xFF05060A)
        set(v) { p.edit().putLong("custom_shadow", v).apply(); touch() }

    // ── Custom Palette: Accent ──
    var customAccent: Long get() = p.getLong("custom_accent", 0xFFC7B8A5)
        set(v) { p.edit().putLong("custom_accent", v).apply(); touch() }
    var customAccentSecondary: Long get() = p.getLong("custom_accent_secondary", 0xFFA7B3C2)
        set(v) { p.edit().putLong("custom_accent_secondary", v).apply(); touch() }

    // ── Custom Palette: Text Colors ──
    var customTextPrimary: Long get() = p.getLong("custom_text_primary", 0xCCFFFFFF)
        set(v) { p.edit().putLong("custom_text_primary", v).apply(); touch() }
    var customTextSecondary: Long get() = p.getLong("custom_text_secondary", 0x66FFFFFF)
        set(v) { p.edit().putLong("custom_text_secondary", v).apply(); touch() }
    var customTextTertiary: Long get() = p.getLong("custom_text_tertiary", 0x33FFFFFF)
        set(v) { p.edit().putLong("custom_text_tertiary", v).apply(); touch() }

    /**
     * Returns the resolved palette for the current theme.
     * For presets: returns the classic palette.
     * For "custom": returns the user's custom palette.
     */
    fun getThemeColors(): ThemePalette {
        return when (themePreset) {
            "deep_sea" -> ThemePalette(
                background = Color(0xFF0B0F14),
                surface = Color(0xFF1A1C22),
                shadow = Color(0xFF05060A),
                accent = Color(0xFFC7B8A5),
                accentSecondary = Color(0xFFA7B3C2),
                textPrimary = Color(0xCCFFFFFF),
                textSecondary = Color(0x66FFFFFF),
                textTertiary = Color(0x33FFFFFF),
                isLight = false
            )
            "warm_wood" -> ThemePalette(
                background = Color(0xFF3A3226),
                surface = Color(0xFF4A4030),
                shadow = Color(0xFF1A1510),
                accent = Color(0xFFC7B8A5),
                accentSecondary = Color(0xFFA7B3C2),
                textPrimary = Color(0xCCFFFFFF),
                textSecondary = Color(0x66FFFFFF),
                textTertiary = Color(0x33FFFFFF),
                isLight = false
            )
            "forest" -> ThemePalette(
                background = Color(0xFF0F1410),
                surface = Color(0xFF1A2018),
                shadow = Color(0xFF060A06),
                accent = Color(0xFFC7B8A5),
                accentSecondary = Color(0xFFA7B3C2),
                textPrimary = Color(0xCCFFFFFF),
                textSecondary = Color(0x66FFFFFF),
                textTertiary = Color(0x33FFFFFF),
                isLight = false
            )
            "ivory" -> ThemePalette(
                background = Color(0xFFF5F0E8),
                surface = Color(0xFFE8E0D5),
                shadow = Color(0xFFD0C8B8),
                accent = Color(0xFFC7B8A5),
                accentSecondary = Color(0xFF708090),
                textPrimary = Color(0xCC000000),
                textSecondary = Color(0x66000000),
                textTertiary = Color(0x33000000),
                isLight = true
            )
            "system" -> ThemePalette(
                background = Color(0xFF0B0F14),
                surface = Color(0xFF1A1C22),
                shadow = Color(0xFF05060A),
                accent = Color(0xFFC7B8A5),
                accentSecondary = Color(0xFFA7B3C2),
                textPrimary = Color(0xCCFFFFFF),
                textSecondary = Color(0x66FFFFFF),
                textTertiary = Color(0x33FFFFFF),
                isLight = false
            )
            "custom" -> ThemePalette(
                background = Color(customPrimary),
                surface = Color(customSecondary),
                shadow = Color(customShadow),
                accent = Color(customAccent),
                accentSecondary = Color(customAccentSecondary),
                textPrimary = Color(customTextPrimary),
                textSecondary = Color(customTextSecondary),
                textTertiary = Color(customTextTertiary),
                isLight = isLightColor(Color(customPrimary))
            )
            else -> ThemePalette(
                background = Color(0xFF0B0F14),
                surface = Color(0xFF1A1C22),
                shadow = Color(0xFF05060A),
                accent = Color(0xFFC7B8A5),
                accentSecondary = Color(0xFFA7B3C2),
                textPrimary = Color(0xCCFFFFFF),
                textSecondary = Color(0x66FFFFFF),
                textTertiary = Color(0x33FFFFFF),
                isLight = false
            )
        }
    }

    // ── Auto Scroll ──
    var overviewAutoScroll: Boolean get() = p.getBoolean("overview_scroll", false)
        set(v) { p.edit().putBoolean("overview_scroll", v).apply(); touch() }
    var overviewScrollIntervalMs: Int get() = p.getInt("overview_scroll_ms", 3000)
        set(v) { p.edit().putInt("overview_scroll_ms", v).apply(); touch() }
    var insideAutoScroll: Boolean get() = p.getBoolean("inside_scroll", false)
        set(v) { p.edit().putBoolean("inside_scroll", v).apply(); touch() }
    var insideScrollIntervalMs: Int get() = p.getInt("inside_scroll_ms", 3000)
        set(v) { p.edit().putInt("inside_scroll_ms", v).apply(); touch() }

    // ── Font ──
    var fontPreset: String get() = p.getString("font_preset", "modern_sans") ?: "modern_sans"
        set(v) { p.edit().putString("font_preset", v).apply(); touch() }

    // ── API Key (runtime override) ──
    var deepseekApiKey: String get() = p.getString("deepseek_api_key", "") ?: ""
        set(v) { p.edit().putString("deepseek_api_key", v).apply(); touch() }
    var deepseekBaseUrl: String get() = p.getString("deepseek_base_url", "") ?: ""
        set(v) { p.edit().putString("deepseek_base_url", v).apply(); touch() }

    /** Returns effective API key: runtime override > (build-time handled elsewhere) */
    fun getEffectiveApiKey(buildTimeKey: String): String {
        val runtime = deepseekApiKey.trim()
        return runtime.ifBlank { buildTimeKey }
    }

    fun getEffectiveBaseUrl(): String {
        return deepseekBaseUrl.trim()
    }

    // ── Util ──
    companion object {
        @Volatile private var instance: SettingsManager? = null
        fun get(ctx: Context): SettingsManager = instance ?: synchronized(this) {
            instance ?: SettingsManager(ctx.applicationContext).also { instance = it }
        }

        /** Rough heuristic: luminance > 0.5 → light theme */
        fun isLightColor(color: Color): Boolean {
            val lum = 0.299 * color.red + 0.587 * color.green + 0.114 * color.blue
            return lum > 0.5f
        }
    }
}

/**
 * Resolved theme palette — all colors for one theme preset.
 */
data class ThemePalette(
    val background: Color,
    val surface: Color,
    val shadow: Color,
    val accent: Color,
    val accentSecondary: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val isLight: Boolean
)
