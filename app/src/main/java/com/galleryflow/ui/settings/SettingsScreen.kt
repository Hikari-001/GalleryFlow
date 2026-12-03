package com.galleryflow.ui.settings

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.galleryflow.ui.theme.*

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    val s = remember { SettingsManager.get(ctx) }
    val str = AppStrings.remember(ctx)
    var lang by remember { mutableStateOf(s.language) }
    var theme by remember { mutableStateOf(s.themePreset) }
    var ovScroll by remember { mutableStateOf(s.overviewAutoScroll) }
    var ovInterval by remember { mutableFloatStateOf(s.overviewScrollIntervalMs / 1000f) }
    var inScroll by remember { mutableStateOf(s.insideAutoScroll) }
    var inInterval by remember { mutableFloatStateOf(s.insideScrollIntervalMs / 1000f) }
    var font by remember { mutableStateOf(s.fontPreset) }

    // Custom palette state — derived from SettingsManager
    var customBgR by remember { mutableIntStateOf(((s.customPrimary shr 16) and 0xFF).toInt()) }
    var customBgG by remember { mutableIntStateOf(((s.customPrimary shr 8) and 0xFF).toInt()) }
    var customBgB by remember { mutableIntStateOf((s.customPrimary and 0xFF).toInt()) }
    var customSurfR by remember { mutableIntStateOf(((s.customSecondary shr 16) and 0xFF).toInt()) }
    var customSurfG by remember { mutableIntStateOf(((s.customSecondary shr 8) and 0xFF).toInt()) }
    var customSurfB by remember { mutableIntStateOf((s.customSecondary and 0xFF).toInt()) }
    var customAccR by remember { mutableIntStateOf(((s.customAccent shr 16) and 0xFF).toInt()) }
    var customAccG by remember { mutableIntStateOf(((s.customAccent shr 8) and 0xFF).toInt()) }
    var customAccB by remember { mutableIntStateOf((s.customAccent and 0xFF).toInt()) }
    var customT1R by remember { mutableIntStateOf(((s.customTextPrimary shr 16) and 0xFF).toInt()) }
    var customT1G by remember { mutableIntStateOf(((s.customTextPrimary shr 8) and 0xFF).toInt()) }
    var customT1B by remember { mutableIntStateOf((s.customTextPrimary and 0xFF).toInt()) }
    var customT2R by remember { mutableIntStateOf(((s.customTextSecondary shr 16) and 0xFF).toInt()) }
    var customT2G by remember { mutableIntStateOf(((s.customTextSecondary shr 8) and 0xFF).toInt()) }
    var customT2B by remember { mutableIntStateOf((s.customTextSecondary and 0xFF).toInt()) }

    // API Key state
    var apiKey by remember { mutableStateOf(s.deepseekApiKey) }
    var apiUrl by remember { mutableStateOf(s.deepseekBaseUrl) }
    var showKey by remember { mutableStateOf(false) }
    var keySavedHint by remember { mutableStateOf(false) }

    fun pushPalette() {
        s.customPrimary = (0xFFL shl 24) or (customBgR.toLong() shl 16) or (customBgG.toLong() shl 8) or customBgB.toLong()
        s.customSecondary = (0xFFL shl 24) or (customSurfR.toLong() shl 16) or (customSurfG.toLong() shl 8) or customSurfB.toLong()
        s.customAccent = (0xFFL shl 24) or (customAccR.toLong() shl 16) or (customAccG.toLong() shl 8) or customAccB.toLong()
        s.customTextPrimary = (0xFFL shl 24) or (customT1R.toLong() shl 16) or (customT1G.toLong() shl 8) or customT1B.toLong()
        s.customTextSecondary = (0xFFL shl 24) or (customT2R.toLong() shl 16) or (customT2G.toLong() shl 8) or customT2B.toLong()
    }

    Scaffold(
        containerColor = DeepSeaBlue,
        topBar = {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 48.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White.copy(alpha = 0.6f)) }
                Text(str.get("settings_title"), color = WarmGold, fontSize = 18.sp, letterSpacing = 3.sp, fontWeight = FontWeight.Light)
            }
        }
    ) { pad ->
        Column(Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {

            // ═══════════════════════════════════════════
            // LANGUAGE
            // ═══════════════════════════════════════════
            SectionHeader(str.get("language_label"))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("zh" to str.get("chinese"), "en" to str.get("english"), "ja" to str.get("japanese")).forEach { (code, label) ->
                    FilterChip(selected = lang == code, onClick = { lang = code; s.language = code },
                        label = { Text(label, fontSize = 12.sp) },
                        colors = chipColors())
                }
            }

            Spacer(Modifier.height(28.dp))

            // ═══════════════════════════════════════════
            // THEME COLOR
            // ═══════════════════════════════════════════
            SectionHeader(str.get("theme_color"))
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("deep_sea" to str.get("deep_sea"), "warm_wood" to str.get("warm_wood"), "forest" to str.get("forest"), "ivory" to str.get("ivory"), "system" to str.get("system"), "custom" to str.get("custom"))
                    .forEach { (code, label) ->
                        FilterChip(selected = theme == code, onClick = {
                            theme = code; s.themePreset = code
                            if (code == "custom") pushPalette()
                        },
                            label = { Text(label, fontSize = 11.sp) }, colors = chipColors())
                    }
            }

            // ── Custom Palette Editor ──
            AnimatedVisibility(visible = theme == "custom", enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                Column {
                    Spacer(Modifier.height(16.dp))

                    // ╔══════════════════════════════════╗
                    // ║     LIVE PREVIEW CARD            ║
                    // ╚══════════════════════════════════╝
                    LiveColorPreview(
                        str = str,
                        bg = Color(customBgR, customBgG, customBgB),
                        surface = Color(customSurfR, customSurfG, customSurfB),
                        accent = Color(customAccR, customAccG, customAccB),
                        text1 = Color(customT1R, customT1G, customT1B),
                        text2 = Color(customT2R, customT2G, customT2B),
                        isLight = SettingsManager.isLightColor(Color(customBgR, customBgG, customBgB))
                    )

                    Spacer(Modifier.height(20.dp))

                    // ── Background Color ──
                    PaletteSection(str.get("background"), Color(customBgR, customBgG, customBgB),
                        { r -> customBgR = r; pushPalette() },
                        { g -> customBgG = g; pushPalette() },
                        { b -> customBgB = b; pushPalette() })

                    Spacer(Modifier.height(12.dp))

                    // ── Surface Color ──
                    PaletteSection(str.get("surface_card"), Color(customSurfR, customSurfG, customSurfB),
                        { r -> customSurfR = r; pushPalette() },
                        { g -> customSurfG = g; pushPalette() },
                        { b -> customSurfB = b; pushPalette() })

                    Spacer(Modifier.height(12.dp))

                    // ── Accent Color ──
                    PaletteSection(str.get("accent"), Color(customAccR, customAccG, customAccB),
                        { r -> customAccR = r; pushPalette() },
                        { g -> customAccG = g; pushPalette() },
                        { b -> customAccB = b; pushPalette() })

                    Spacer(Modifier.height(16.dp))
                    Divider(color = TextTertiary.copy(alpha = 0.15f))
                    Spacer(Modifier.height(14.dp))

                    // ── Text Primary ──
                    TextColorSection(str.get("text_primary"), Color(customT1R, customT1G, customT1B),
                        { r -> customT1R = r; pushPalette() },
                        { g -> customT1G = g; pushPalette() },
                        { b -> customT1B = b; pushPalette() })

                    Spacer(Modifier.height(8.dp))

                    // ── Text Secondary ──
                    TextColorSection(str.get("text_secondary"), Color(customT2R, customT2G, customT2B),
                        { r -> customT2R = r; pushPalette() },
                        { g -> customT2G = g; pushPalette() },
                        { b -> customT2B = b; pushPalette() })
                }
            }

            Spacer(Modifier.height(28.dp))

            // ═══════════════════════════════════════════
            // AUTO SCROLL
            // ═══════════════════════════════════════════
            SectionHeader(str.get("auto_scroll"))

            // ── Overview Flow ──
            AutoScrollCard(
                title = str.get("overview_flow"),
                enabled = ovScroll,
                onToggle = { ovScroll = it; s.overviewAutoScroll = it },
                seconds = ovInterval,
                onSecondsChange = { ovInterval = it; s.overviewScrollIntervalMs = (it * 1000).toInt() },
                valueRange = 0f..5f,
                str = str
            )

            Spacer(Modifier.height(8.dp))

            // ── Inside Exhibition ──
            AutoScrollCard(
                title = str.get("inside_exhibition"),
                enabled = inScroll,
                onToggle = { inScroll = it; s.insideAutoScroll = it },
                seconds = inInterval,
                onSecondsChange = { inInterval = it; s.insideScrollIntervalMs = (it * 1000).toInt() },
                valueRange = 0f..5f,
                str = str
            )

            Spacer(Modifier.height(28.dp))

            // ═══════════════════════════════════════════
            // FONT
            // ═══════════════════════════════════════════
            SectionHeader(str.get("font_system"))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(
                    "modern_sans" to "Modern Sans",
                    "serif_museum" to "Serif Museum",
                    "mono_archive" to "Mono Archive",
                    "elegant_serif" to "Elegant Serif",
                    "japanese_minimal" to "Japanese Minimal",
                    "system_font" to "System Font"
                ).forEach { (code, label) ->
                    Row(Modifier.fillMaxWidth().clickable { font = code; s.fontPreset = code }.padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = font == code, onClick = { font = code; s.fontPreset = code },
                            colors = RadioButtonDefaults.colors(selectedColor = WarmGold, unselectedColor = TextTertiary.copy(alpha = 0.4f)))
                        Spacer(Modifier.width(8.dp))
                        Text(label, color = if (font == code) TextPrimary else TextSecondary, fontSize = 13.sp)
                    }
                }
            }

            Spacer(Modifier.height(28.dp))

            // ═══════════════════════════════════════════
            // API KEY
            // ═══════════════════════════════════════════
            SectionHeader(str.get("api_key_label"))
            Text(
                str.get("api_key_hint"),
                color = TextTertiary, fontSize = 11.sp, lineHeight = 16.sp
            )
            Spacer(Modifier.height(12.dp))

            // API Key field
            Text(str.get("api_key_field"), color = TextSecondary, fontSize = 12.sp)
            Spacer(Modifier.height(4.dp))
            OutlinedTextField(
                value = apiKey,
                onValueChange = { apiKey = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("sk-...", color = TextTertiary.copy(alpha = 0.4f), fontSize = 13.sp) },
                textStyle = androidx.compose.ui.text.TextStyle(color = TextPrimary, fontSize = 13.sp, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace),
                singleLine = true,
                visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showKey = !showKey }) {
                        Icon(
                            if (showKey) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                            contentDescription = if (showKey) "Hide key" else "Show key",
                            tint = TextSecondary
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                colors = apiFieldColors(),
                shape = RoundedCornerShape(8.dp)
            )

            // Key status hint
            if (apiKey.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    str.get("runtime_key_set") + " (${apiKey.take(6)}…)",
                    color = WarmGold.copy(alpha = 0.7f), fontSize = 10.sp
                )
            }

            Spacer(Modifier.height(10.dp))

            // Base URL field
            Text(str.get("base_url"), color = TextSecondary, fontSize = 12.sp)
            Spacer(Modifier.height(4.dp))
            OutlinedTextField(
                value = apiUrl,
                onValueChange = { apiUrl = it },
                modifier = Modifier.fillMaxWidth(),
                textStyle = androidx.compose.ui.text.TextStyle(color = TextPrimary, fontSize = 13.sp, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                colors = apiFieldColors(),
                shape = RoundedCornerShape(8.dp)
            )

            // Save button
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = {
                    s.deepseekApiKey = apiKey
                    s.deepseekBaseUrl = apiUrl
                    keySavedHint = true
                }) {
                    Text(str.get("save_api"), color = WarmGold, fontSize = 13.sp)
                }
            }

            // Saved confirmation
            AnimatedVisibility(visible = keySavedHint) {
                Text(str.get("api_saved"), color = WarmGold.copy(alpha = 0.6f), fontSize = 11.sp)
                LaunchedEffect(Unit) { kotlinx.coroutines.delay(2000); keySavedHint = false }
            }

            Spacer(Modifier.height(32.dp))

            // ═══════════════════════════════════════════
            // ABOUT
            // ═══════════════════════════════════════════
            SectionHeader(str.get("about_label"))
            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Gallery Flow",
                        color = WarmGold,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Light,
                        letterSpacing = 4.sp
                    )
                    Spacer(Modifier.height(2.dp))
                    Text("v1.0.0",
                        color = TextTertiary,
                        fontSize = 11.sp,
                        letterSpacing = 2.sp
                    )
                    Spacer(Modifier.height(10.dp))
                    Text("An exhibition environment.",
                        color = TextSecondary.copy(alpha = 0.7f),
                        fontSize = 12.sp,
                        letterSpacing = 1.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    Text("by Hikari",
                        color = TextTertiary.copy(alpha = 0.6f),
                        fontSize = 11.sp,
                        letterSpacing = 2.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Text("liangzhneglin001@gmail.com",
                        color = TextTertiary.copy(alpha = 0.4f),
                        fontSize = 10.sp,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    TextButton(onClick = {
                        s.hasSeenOnboarding = false
                    }) {
                        Text("Replay Tutorial",
                            color = WarmGold.copy(alpha = 0.5f),
                            fontSize = 10.sp,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(60.dp))
        }
    }
}

// ═══════════════════════════════════════════════
// LIVE PREVIEW CARD
// ═══════════════════════════════════════════════
@Composable
private fun LiveColorPreview(
    str: AppStrings.Holder,
    bg: Color, surface: Color, accent: Color,
    text1: Color, text2: Color, isLight: Boolean
) {
    val previewBorder = if (isLight) Color(0x1A000000) else Color(0x1AFFFFFF)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(1.dp, previewBorder, RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        Text(str.get("preview_label"), color = text2.copy(alpha = 0.5f), fontSize = 9.sp, letterSpacing = 3.sp)
        Spacer(Modifier.height(12.dp))

        // Simulated card surface
        Box(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(surface)
                .padding(16.dp)
        ) {
            Column {
                // Accent bar
                Box(Modifier.fillMaxWidth().height(2.dp).background(accent))
                Spacer(Modifier.height(10.dp))
                Text(str.get("exhibition_title"), color = text1, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(4.dp))
                Text(str.get("preview_narrative"),
                    color = text2, fontSize = 12.sp, lineHeight = 17.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.clip(RoundedCornerShape(4.dp)).background(accent.copy(alpha = 0.2f)).padding(horizontal = 8.dp, vertical = 3.dp)) {
                        Text(str.get("theme_tag"), color = accent, fontSize = 10.sp, letterSpacing = 1.sp)
                    }
                    Box(Modifier.clip(RoundedCornerShape(4.dp)).background(accent.copy(alpha = 0.2f)).padding(horizontal = 8.dp, vertical = 3.dp)) {
                        Text(str.get("photos_tag"), color = accent, fontSize = 10.sp, letterSpacing = 1.sp)
                    }
                }
            }
        }
    }
}

// ═══════════════════════════════════════════════
// COLOR PICKER SECTIONS
// ═══════════════════════════════════════════════
@Composable
private fun PaletteSection(
    label: String, color: Color,
    onR: (Int) -> Unit, onG: (Int) -> Unit, onB: (Int) -> Unit
) {
    val r = (color.red * 255).toInt()
    val g = (color.green * 255).toInt()
    val bVal = (color.blue * 255).toInt()

    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(20.dp).background(color, RoundedCornerShape(4.dp)))
            Spacer(Modifier.width(8.dp))
            Text(label, color = TextSecondary, fontSize = 11.sp, letterSpacing = 1.sp, modifier = Modifier.width(110.dp))
        }
        Spacer(Modifier.height(2.dp))
        Row(Modifier.fillMaxWidth().padding(start = 28.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("R", color = TextTertiary, fontSize = 9.sp, modifier = Modifier.width(14.dp))
            Slider((r / 255f), { onR((it * 255).toInt()) },
                Modifier.weight(1f), colors = sliderColors(color))
            Text("$r", color = TextTertiary, fontSize = 9.sp, modifier = Modifier.width(28.dp))
        }
        Row(Modifier.fillMaxWidth().padding(start = 28.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("G", color = TextTertiary, fontSize = 9.sp, modifier = Modifier.width(14.dp))
            Slider((g / 255f), { onG((it * 255).toInt()) },
                Modifier.weight(1f), colors = sliderColors(color))
            Text("$g", color = TextTertiary, fontSize = 9.sp, modifier = Modifier.width(28.dp))
        }
        Row(Modifier.fillMaxWidth().padding(start = 28.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("B", color = TextTertiary, fontSize = 9.sp, modifier = Modifier.width(14.dp))
            Slider((bVal / 255f), { onB((it * 255).toInt()) },
                Modifier.weight(1f), colors = sliderColors(color))
            Text("$bVal", color = TextTertiary, fontSize = 9.sp, modifier = Modifier.width(28.dp))
        }
    }
}

@Composable
private fun TextColorSection(
    label: String, color: Color,
    onR: (Int) -> Unit, onG: (Int) -> Unit, onB: (Int) -> Unit
) {
    val r = (color.red * 255).toInt()
    val g = (color.green * 255).toInt()
    val bVal = (color.blue * 255).toInt()

    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(16.dp).background(color, RoundedCornerShape(4.dp)))
            Spacer(Modifier.width(8.dp))
            Text(label, color = TextSecondary, fontSize = 11.sp, letterSpacing = 1.sp)
        }
        Spacer(Modifier.height(2.dp))
        Row(Modifier.fillMaxWidth().padding(start = 24.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("R", color = TextTertiary, fontSize = 9.sp, modifier = Modifier.width(14.dp))
            Slider((r / 255f), { onR((it * 255).toInt()) },
                Modifier.weight(1f), colors = sliderColors(color))
            Text("$r", color = TextTertiary, fontSize = 9.sp, modifier = Modifier.width(28.dp))
        }
        Row(Modifier.fillMaxWidth().padding(start = 24.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("G", color = TextTertiary, fontSize = 9.sp, modifier = Modifier.width(14.dp))
            Slider((g / 255f), { onG((it * 255).toInt()) },
                Modifier.weight(1f), colors = sliderColors(color))
            Text("$g", color = TextTertiary, fontSize = 9.sp, modifier = Modifier.width(28.dp))
        }
        Row(Modifier.fillMaxWidth().padding(start = 24.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("B", color = TextTertiary, fontSize = 9.sp, modifier = Modifier.width(14.dp))
            Slider((bVal / 255f), { onB((it * 255).toInt()) },
                Modifier.weight(1f), colors = sliderColors(color))
            Text("$bVal", color = TextTertiary, fontSize = 9.sp, modifier = Modifier.width(28.dp))
        }
    }
}

// ═══════════════════════════════════════════════
// SHARED STYLING HELPERS
// ═══════════════════════════════════════════════
// ═══════════════════════════════════════════════
// AUTO SCROLL CARD — continuous slider + time
// ═══════════════════════════════════════════════
@Composable
private fun AutoScrollCard(
    title: String,
    enabled: Boolean,
    onToggle: (Boolean) -> Unit,
    seconds: Float,
    onSecondsChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    str: AppStrings.Holder
) {
    val shape = RoundedCornerShape(10.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(CardSurface)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            // Title
            Text(title, color = TextPrimary, fontSize = 12.sp, letterSpacing = 0.5.sp)

            // Slider section (animated in/out)
            AnimatedVisibility(
                visible = enabled,
                enter = expandVertically(tween(250)) + fadeIn(tween(150)),
                exit = shrinkVertically(tween(200)) + fadeOut(tween(100))
            ) {
                Column {
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Slider(
                            value = seconds,
                            onValueChange = onSecondsChange,
                            valueRange = valueRange,
                            modifier = Modifier.weight(1f),
                            colors = SliderDefaults.colors(
                                thumbColor = WarmGold,
                                activeTrackColor = WarmGold,
                                inactiveTrackColor = WarmGold.copy(alpha = 0.10f)
                            )
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = formatSeconds(seconds) + "s",
                            color = WarmGold,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.width(38.dp)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.width(10.dp))
        Switch(
            checked = enabled,
            onCheckedChange = onToggle,
            colors = switchColors()
        )
    }
}

private fun formatSeconds(s: Float): String {
    val whole = s.toInt()
    val frac = ((s - whole) * 10).toInt()
    return if (frac == 0) "$whole" else "$whole.$frac"
}

@Composable private fun SectionHeader(t: String) {
    Text(t.uppercase(), color = WarmGold.copy(alpha = 0.6f), fontSize = 10.sp, letterSpacing = 3.sp)
    Spacer(Modifier.height(8.dp))
}

@Composable private fun chipColors() = FilterChipDefaults.filterChipColors(
    selectedContainerColor = WarmGold.copy(alpha = 0.25f),
    selectedLabelColor = WarmGold
)

@Composable private fun switchColors() = SwitchDefaults.colors(
    checkedThumbColor = WarmGold,
    checkedTrackColor = WarmGold.copy(alpha = 0.3f),
    uncheckedThumbColor = TextTertiary,
    uncheckedTrackColor = TextTertiary.copy(alpha = 0.1f)
)

@Composable private fun sliderColors(c: Color) = SliderDefaults.colors(
    thumbColor = c,
    activeTrackColor = c,
    inactiveTrackColor = c.copy(alpha = 0.15f)
)

@Composable private fun apiFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedBorderColor = WarmGold.copy(alpha = 0.5f),
    unfocusedBorderColor = TextTertiary.copy(alpha = 0.2f),
    cursorColor = WarmGold,
    focusedContainerColor = Color.Transparent,
    unfocusedContainerColor = Color.Transparent
)
