package com.galleryflow.ui.onboarding

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.galleryflow.ui.settings.AppStrings
import com.galleryflow.ui.settings.SettingsManager
import com.galleryflow.ui.theme.*
import kotlinx.coroutines.launch
import kotlin.math.*
import kotlin.random.Random

data class OnboardingSlide(
    val emoji: String,
    val titleKey: String,
    val descKey: String
)

val slides = listOf(
    OnboardingSlide("◈", "onb_title_1", "onb_desc_1"),
    OnboardingSlide("◉", "onb_title_2", "onb_desc_2"),
    OnboardingSlide("◎", "onb_title_3", "onb_desc_3"),
    OnboardingSlide("◉", "onb_title_4", "onb_desc_4"),
)

@Composable
fun OnboardingScreen(onDone: () -> Unit) {
    val ctx = LocalContext.current
    val str = AppStrings.remember(ctx)
    val pagerState = rememberPagerState(pageCount = { slides.size })
    val scope = rememberCoroutineScope()
    val settings = remember { SettingsManager.get(ctx) }

    val t = rememberInfiniteTransition(label = "onb")
    val glow by t.animateFloat(0.06f, 0.14f, infiniteRepeatable(tween(4000, easing = FastOutSlowInEasing), RepeatMode.Reverse), "gl")
    val glowR by t.animateFloat(0.5f, 0.72f, infiniteRepeatable(tween(5000, easing = FastOutSlowInEasing), RepeatMode.Reverse), "gr")

    // 8 orb phases
    val orbP = (1..8).map { i ->
        t.animateFloat(0f, 1f, infiniteRepeatable(tween(10000 + i * 1200, easing = LinearEasing), RepeatMode.Restart), "o$i").value
    }

    // 60 sparkles
    val spk = remember { val r = Random(42); List(60) { r.nextFloat() } }
    val spkCol = remember { listOf(
        Color(0xFFFFF5E8), Color(0xFFFFE4C4), Color(0xFFFFDAB9),
        Color(0xFFE6D5B8), Color(0xFFD4C5A9), Color(0xFFC7B8A5),
        Color(0xFFB8C5D6), Color(0xFFD0C8D8), Color(0xFFC8D8D0), Color(0xFFD8CCC0),
    )}

    val pagerOffset = pagerState.currentPageOffsetFraction

    Box(Modifier.fillMaxSize().background(DeepSeaBlue)) {

        // ═══ BACKGROUND CANVAS ═══
        Canvas(Modifier.fillMaxSize()) {
            // Ambient
            drawRect(WarmGold.copy(alpha = 0.02f), Offset.Zero, size)

            // Central glow
            val gx = size.width * 0.5f + sin(pagerOffset * PI).toFloat() * size.width * 0.2f
            val gy = size.height * 0.35f + cos(pagerOffset * PI).toFloat() * size.height * 0.08f
            val gr = size.width * glowR
            drawCircle(Brush.radialGradient(
                listOf(WarmGold.copy(alpha = glow), WarmGold.copy(alpha = glow * 0.3f), Color.Transparent),
                center = Offset(gx, gy), radius = gr
            ), gr, Offset(gx, gy))

            // Orbs
            val orbDefs = listOf(
                Triple(0.25f, 0.28f, 75f to Color(0xFFE8D5B0).copy(alpha = 0.07f)),
                Triple(0.72f, 0.20f, 95f to Color(0xFFC8B8D0).copy(alpha = 0.06f)),
                Triple(0.50f, 0.60f, 120f to Color(0xFFA8B8CC).copy(alpha = 0.06f)),
                Triple(0.18f, 0.68f, 85f to Color(0xFFD8C8B8).copy(alpha = 0.05f)),
                Triple(0.82f, 0.62f, 105f to Color(0xFFC0C8C0).copy(alpha = 0.04f)),
                Triple(0.40f, 0.14f, 70f to Color(0xFFE8DDD0).copy(alpha = 0.06f)),
                Triple(0.08f, 0.42f, 90f to Color(0xFFD0C0A8).copy(alpha = 0.05f)),
                Triple(0.65f, 0.45f, 80f to Color(0xFFB8C8D8).copy(alpha = 0.05f)),
            )
            orbDefs.forEachIndexed { i, (bx, by, pair) ->
                val (sz, col) = pair
                val p = orbP[i]
                val dx = sin(p * 2f * PI.toFloat() + i * 1.7f) * size.width * 0.22f
                val dy = cos(p * 2f * PI.toFloat() * 0.7f + i * 1.3f) * size.height * 0.20f
                val o = Offset(bx * size.width + dx, by * size.height + dy)
                drawCircle(Brush.radialGradient(listOf(col, col.copy(alpha = 0f)), center = o, radius = sz * density), sz * density, o)
            }

            // Sparkles
            spk.forEachIndexed { i, s ->
                val flicker = abs(sin((orbP[i % 8] * 3f + s) * PI.toFloat()))
                val alpha = (0.04f + flicker * 0.22f) * (0.55f + 0.45f * (1f - abs(pagerOffset)))
                val sx = (s * 0.72f + 0.14f + sin(orbP[i % 8] * 2f * PI.toFloat() + s * 7f) * 0.10f) * size.width
                val sy = ((i / 60f) * 0.82f + 0.09f + cos(orbP[(i + 3) % 8] * 2f * PI.toFloat() + s * 5f) * 0.08f) * size.height
                drawCircle(spkCol[i % 10].copy(alpha = alpha), 1.2f + flicker * 3f, Offset(sx, sy))
            }

            // Vignette
            val vr = size.minDimension * 1.1f
            drawCircle(Brush.radialGradient(listOf(Color.Transparent, Color.Transparent, DeepSeaBlue.copy(alpha = 0.5f)), center = center, radius = vr), vr, center)
            drawRect(Brush.verticalGradient(listOf(Color.Transparent, DeepSeaBlue.copy(alpha = 0.6f)), startY = size.height * 0.58f, endY = size.height), Offset(0f, size.height * 0.58f), Size(size.width, size.height * 0.42f))
        }

        // ═══ CONTENT ═══
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.weight(0.12f))

            HorizontalPager(state = pagerState, modifier = Modifier.weight(0.65f)) { page ->
                val slide = slides[page]
                val off = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                val absOff = abs(off).coerceIn(0f, 1f)
                val contentAlpha = 1f - absOff * 0.6f

                Column(
                    Modifier.fillMaxSize().padding(horizontal = 40.dp).graphicsLayer { alpha = contentAlpha },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // ═══ SLIDE-SPECIFIC ANIMATED ICON ═══
                    SlideIcon(page, off)

                    Spacer(Modifier.height(32.dp))

                    Text(str.get(slide.titleKey),
                        fontSize = 24.sp, fontWeight = FontWeight.Light,
                        color = TextPrimary, letterSpacing = 4.sp, textAlign = TextAlign.Center)

                    Spacer(Modifier.height(16.dp))

                    Text(str.get(slide.descKey),
                        fontSize = 14.sp, color = TextSecondary,
                        lineHeight = 24.sp, textAlign = TextAlign.Center, letterSpacing = 0.5.sp)
                }
            }

            Spacer(Modifier.height(16.dp))

            // Dots
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(slides.size) { i ->
                    val cur = pagerState.currentPage == i
                    val w by animateDpAsState(if (cur) 22.dp else 6.dp, tween(300), label = "d$i")
                    Box(Modifier.width(w).height(6.dp).clip(RoundedCornerShape(3.dp))
                        .background(if (cur) WarmGold else TextTertiary.copy(alpha = 0.25f)))
                }
            }

            Spacer(Modifier.height(32.dp))

            val isLast = pagerState.currentPage == slides.size - 1
            Button(onClick = {
                if (isLast) { settings.hasSeenOnboarding = true; onDone() }
                else scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
            }, modifier = Modifier.fillMaxWidth().padding(horizontal = 48.dp).height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = WarmGold),
                shape = RoundedCornerShape(25.dp)
            ) {
                Text(if (isLast) str.get("onb_enter") else str.get("onb_next"),
                    color = DeepSeaBlue, fontSize = 14.sp, letterSpacing = 3.sp, fontWeight = FontWeight.Medium)
            }

            if (!isLast) {
                Spacer(Modifier.height(14.dp))
                TextButton(onClick = { settings.hasSeenOnboarding = true; onDone() }) {
                    Text(str.get("onb_skip"), color = TextTertiary.copy(alpha = 0.35f), fontSize = 11.sp, letterSpacing = 2.sp)
                }
            }
            Spacer(Modifier.height(48.dp))
        }
    }
}

// ═══════════════════════════════════════════
// PER-SLIDE SKELOMORPHIC ICON ANIMATIONS
// ═══════════════════════════════════════════
@Composable
private fun SlideIcon(page: Int, offset: Float) {
    val t = rememberInfiniteTransition(label = "ic$page")
    val focus = 1f - abs(offset).coerceIn(0f, 1f)

    when (page) {
        0 -> StackIcon(t, focus)
        1 -> FlipCardIcon(t, focus)
        2 -> AIIcon(t, focus)
        3 -> EnterIcon(t, focus)
    }
}

// ── Slide 0: Photo stack assembling ──
@Composable
private fun StackIcon(t: InfiniteTransition, focus: Float) {
    val s1 by t.animateFloat(-4f, 4f, infiniteRepeatable(tween(2000, easing = FastOutSlowInEasing), RepeatMode.Reverse), "s1")
    val s2 by t.animateFloat(4f, -4f, infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse), "s2")
    val s3 by t.animateFloat(-3f, 3f, infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse), "s3")
    val glowP by t.animateFloat(0.5f, 1f, infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse), "gp")

    Box(Modifier.size(140.dp), contentAlignment = Alignment.Center) {
        // Stacked frames
        Box(Modifier.size(80.dp, 100.dp).offset(x = (s3 * focus).dp, y = (s3 * 0.5f * focus).dp)
            .graphicsLayer { rotationZ = s3 * 1.5f * focus }
            .clip(RoundedCornerShape(10.dp))
            .background(MistBlue.copy(alpha = 0.15f))
            .border(1.dp, MistBlue.copy(alpha = 0.3f * focus), RoundedCornerShape(10.dp)))
        Box(Modifier.size(80.dp, 100.dp).offset(x = (s2 * focus).dp, y = (s2 * 0.5f * focus).dp)
            .graphicsLayer { rotationZ = s2 * 1.5f * focus }
            .clip(RoundedCornerShape(10.dp))
            .background(WarmGold.copy(alpha = 0.12f))
            .border(1.dp, WarmGold.copy(alpha = 0.4f * focus), RoundedCornerShape(10.dp)))
        Box(Modifier.size(80.dp, 100.dp).offset(x = (s1 * focus).dp, y = (s1 * 0.5f * focus).dp)
            .graphicsLayer { rotationZ = s1 * 1.5f * focus }
            .clip(RoundedCornerShape(10.dp))
            .background(WarmGold.copy(alpha = 0.25f * focus))
            .border(1.5.dp, WarmGold.copy(alpha = 0.6f * focus), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center) {
            Text("◈", color = WarmGold.copy(alpha = 0.8f * glowP * focus), fontSize = 28.sp)
        }
    }
}

// ── Slide 1: Card flipping + color dots + music note ──
@Composable
private fun FlipCardIcon(t: InfiniteTransition, focus: Float) {
    val flip by t.animateFloat(0f, 180f, infiniteRepeatable(tween(2500, easing = FastOutSlowInEasing), RepeatMode.Reverse), "flip")
    val hueP by t.animateFloat(0f, 1f, infiniteRepeatable(tween(3000, easing = LinearEasing), RepeatMode.Restart), "hp")
    val noteY by t.animateFloat(0f, -16f, infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse), "ny")

    Box(Modifier.size(160.dp).graphicsLayer { cameraDistance = 20f * density }, contentAlignment = Alignment.Center) {
        // Card
        val frontVisible = (flip % 360f) < 90f || (flip % 360f) > 270f
        Box(Modifier.size(90.dp, 120.dp).graphicsLayer {
            rotationY = flip * focus; this.cameraDistance = 20f * density
        }.clip(RoundedCornerShape(12.dp))
            .background(if (frontVisible) Color(0xFF3A3430) else Color(0xFFE8E0D0).copy(alpha = 0.7f))
            .border(1.dp, WarmGold.copy(alpha = 0.6f * focus), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (frontVisible) {
                Text("🖼", fontSize = 32.sp)
            } else {
                Column(Modifier.padding(10.dp).graphicsLayer { rotationY = 180f }, horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("✎", color = Color(0xFF5A5040), fontSize = 18.sp)
                    Text("…", color = Color(0xFF8A8070), fontSize = 10.sp)
                }
            }
        }

        // Floating color dots
        val colors = listOf(Color(0xFFFF9A76), Color(0xFFA7C7E7), Color(0xFFC3B1E1), Color(0xFFF4C2C2), Color(0xFFB5EAD7))
        colors.forEachIndexed { i, c ->
            val angle = hueP * 2f * PI.toFloat() + i * (2f * PI.toFloat() / 5f)
            val r = 50f * focus
            Box(Modifier.size(8.dp).offset(x = (cos(angle) * r).dp, y = (sin(angle) * r).dp)
                .clip(RoundedCornerShape(4.dp)).background(c.copy(alpha = 0.7f * focus)))
        }

        // Music note
        Text("♪", Modifier.offset(x = (-60f * focus).dp, y = (-20f + noteY * focus).dp),
            color = MistBlue.copy(alpha = 0.7f * focus), fontSize = 20.sp)
    }
}

// ── Slide 2: AI neural-style grouping ──
@Composable
private fun AIIcon(t: InfiniteTransition, focus: Float) {
    val pulse by t.animateFloat(0.8f, 1.2f, infiniteRepeatable(tween(2000, easing = FastOutSlowInEasing), RepeatMode.Reverse), "ps")
    val rot by t.animateFloat(0f, 360f, infiniteRepeatable(tween(8000, easing = LinearEasing), RepeatMode.Restart), "rot")

    Box(Modifier.size(140.dp), contentAlignment = Alignment.Center) {
        // Central core
        Box(Modifier.size((40f * pulse * focus).dp).clip(RoundedCornerShape(20.dp))
            .background(Brush.radialGradient(listOf(WarmGold, WarmGold.copy(alpha = 0.3f))))
            .graphicsLayer { scaleX = pulse; scaleY = pulse; alpha = focus })

        // Orbiting dots
        val dots = 6
        repeat(dots) { i ->
            val angle = rot.toFloat() * PI.toFloat() / 180f + i * (2f * PI.toFloat() / dots)
            val orbit = 55f * focus
            Box(Modifier.size(6.dp).offset(x = (cos(angle) * orbit).dp, y = (sin(angle) * orbit).dp)
                .clip(RoundedCornerShape(3.dp))
                .background(if (i % 2 == 0) WarmGold.copy(alpha = 0.8f) else MistBlue.copy(alpha = 0.8f)))
        }

        // Connecting lines hint (small dots forming a ring)
        repeat(12) { i ->
            val a = i * (2f * PI.toFloat() / 12f)
            val r = 38f * focus
            Box(Modifier.size(3.dp).offset(x = (cos(a) * r).dp, y = (sin(a) * r).dp)
                .clip(RoundedCornerShape(2.dp))
                .background(TextTertiary.copy(alpha = 0.3f)))
        }

        Text("◎", Modifier.align(Alignment.Center), color = WarmGold.copy(alpha = 0.9f * focus), fontSize = 48.sp)
    }
}

// ── Slide 3: Enter / welcome aura ──
@Composable
private fun EnterIcon(t: InfiniteTransition, focus: Float) {
    val aura by t.animateFloat(0.6f, 1f, infiniteRepeatable(tween(2000, easing = FastOutSlowInEasing), RepeatMode.Reverse), "au")
    val r1 by t.animateFloat(0f, 360f, infiniteRepeatable(tween(12000, easing = LinearEasing), RepeatMode.Restart), "r1")
    val r2 by t.animateFloat(0f, 360f, infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart), "r2")

    Box(Modifier.size(140.dp), contentAlignment = Alignment.Center) {
        // Outer aura ring
        Canvas(Modifier.size(120.dp)) {
            val cx = size.width / 2f; val cy = size.height / 2f
            repeat(24) { i ->
                val a = i * (2f * PI.toFloat() / 24f) + r1.toFloat() * PI.toFloat() / 180f
                val dist = 48f * density * aura * focus
                drawCircle(WarmGold.copy(alpha = 0.12f * aura * focus), 2f, Offset(cx + cos(a) * dist, cy + sin(a) * dist))
            }
            repeat(16) { i ->
                val a = i * (2f * PI.toFloat() / 16f) + r2.toFloat() * PI.toFloat() / 180f
                val dist = 38f * density * aura * focus
                drawCircle(MistBlue.copy(alpha = 0.10f * aura * focus), 1.5f, Offset(cx + cos(a) * dist, cy + sin(a) * dist))
            }
            // Center glow
            drawCircle(Brush.radialGradient(listOf(WarmGold.copy(alpha = 0.3f * aura * focus), Color.Transparent), center = Offset(cx, cy), radius = 40f * density), 40f * density, Offset(cx, cy))
        }
        Text("◉", color = WarmGold.copy(alpha = 0.85f * focus), fontSize = 52.sp,
            modifier = Modifier.scale(aura * focus))
    }
}
