@file:Suppress("DEPRECATION")

package com.galleryflow.ui.spatial

import android.graphics.BitmapFactory
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.galleryflow.data.local.AppDatabase
import com.galleryflow.data.model.Exhibition
import com.galleryflow.engine.*
import com.galleryflow.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.*

/**
 * SpatialHost — the single Canvas that replaces all screens.
 * Camera-driven, no pages, no panels.
 */
@Composable
fun SpatialHost(
    exhibitions: List<Exhibition>,
    modifier: Modifier = Modifier
) {
    val ctx = LocalContext.current
    val camera = remember { CameraState() }
    val cameraCtrl = remember { CameraController() }
    val physics = remember { PhysicsEngine() }
    val renderer = remember { SpatialRenderer() }
    val lightField = remember { LightField() }
    val ambient = remember { AmbientGenerator() }
    val transitionCtrl = remember { TransitionController(cameraCtrl, lightField) }

    // GalleryObjects built from exhibitions
    var objects by remember { mutableStateOf<List<GalleryObject>>(emptyList()) }
    var bitmaps by remember { mutableStateOf<Map<String, ImageBitmap?>>(emptyMap()) }
    var loading by remember { mutableStateOf(true) }
    var showTitle by remember { mutableStateOf(true) }
    var titleText by remember { mutableStateOf("Gallery Flow") }

    // Build objects from exhibitions
    LaunchedEffect(exhibitions) {
        val objs = mutableListOf<GalleryObject>()
        var idx = 0
        for (exh in exhibitions) {
            for (photo in exh.photos) {
                val aspect = if (photo.width > 0 && photo.height > 0)
                    photo.width.toFloat() / photo.height.toFloat() else 4f / 3f
                objs.add(GalleryObject(
                    id = photo.id.toString(),
                    state = ObjectState.Idle,
                    material = Material.entries[idx % Material.entries.size],
                    aspectRatio = aspect,
                    position = ObjectPosition(
                        (idx % 3 - 1) * 3f + (idx % 5 - 2) * 0.5f,
                        (idx / 3) * -2.5f + 1f,
                        -(idx % 4) * 1.5f - 3f
                    ),
                    targetPosition = ObjectPosition(
                        (idx % 3 - 1) * 3f + (idx % 5 - 2) * 0.5f,
                        (idx / 3) * -2.5f + 1f,
                        -(idx % 4) * 1.5f - 3f
                    ),
                    photoUri = photo.uri,
                    title = exh.title,
                    narrative = exh.narrative
                ))
                idx++
            }
        }
        objects = objs
        loading = false
    }

    // Load bitmaps
    LaunchedEffect(objects.size) {
        if (objects.isEmpty()) return@LaunchedEffect
        loading = true
        val bmps = withContext(Dispatchers.IO) {
            objects.map { obj ->
                obj.id to (loadBitmap(obj.photoUri, ctx.contentResolver))
            }.toMap()
        }
        bitmaps = bmps
        ambient.updatePalette(bmps.values.toList())
        loading = false
    }

    // Game loop
    val gameTime = remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        while (true) {
            withFrameMillis { dt ->
                val dtSec = (dt - gameTime.longValue).coerceIn(1, 50) / 1000f
                gameTime.longValue = dt
                cameraCtrl.tick(camera, dtSec)
                physics.simulate(objects, dtSec)
                lightField.tick(dtSec)
            }
        }
    }

    // Time for float animation
    var floatTime by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        while (true) {
            withFrameMillis { floatTime += 0.016f }
        }
    }

    Box(modifier = modifier.fillMaxSize().background(Color(0xFF0B0D12))) {
        if (loading && objects.isEmpty()) {
            Text("Curating…", Modifier.align(Alignment.Center), color = TextTertiary, fontSize = 13.sp, letterSpacing = 3.sp)
        } else {
            // ── THE CANVAS ──
            Canvas(
                modifier = Modifier.fillMaxSize()
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, gestureZoom, _ ->
                            cameraCtrl.orbit(camera, pan.x / size.width, pan.y / size.height)
                            cameraCtrl.dolly(camera, gestureZoom)
                        }
                    }
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onTap = { offset ->
                                // Find tapped object
                                val tapped = findObjectAt(offset, objects, camera, size.width.toFloat(), size.height.toFloat(), renderer)
                                if (tapped != null) {
                                    transitionCtrl.onObjectTap(tapped)
                                    titleText = tapped.title ?: "Gallery Flow"
                                }
                            },
                            onDoubleTap = { offset ->
                                val tapped = findObjectAt(offset, objects, camera, size.width.toFloat(), size.height.toFloat(), renderer)
                                if (tapped != null) transitionCtrl.onObjectDoubleTap(tapped)
                            },
                            onLongPress = { offset ->
                                val tapped = findObjectAt(offset, objects, camera, size.width.toFloat(), size.height.toFloat(), renderer)
                                transitionCtrl.onLongPress(tapped)
                            }
                        )
                    }
            ) {
                val w = size.width; val h = size.height

                // Layer 1: Void background (dynamic)
                val (base, tint) = ambient.getBackground(floatTime)
                drawRect(base)
                drawRect(tint.copy(alpha = 0.3f))

                // Layer 2: Light field
                renderLightField(lightField, w, h)

                // Layer 3: Objects
                for (obj in objects) {
                    val bmp = bitmaps[obj.id] ?: continue
                    with(renderer) {
                        renderObject(obj, camera, bmp, floatTime)
                    }
                }

                // Layer 4: Minimal hint (fades after first interaction)
                if (showTitle && objects.isNotEmpty()) {
                    drawContext.canvas.nativeCanvas.drawText(
                        "drag to explore",
                        w / 2 - 80f, h - 80f,
                        android.graphics.Paint().apply {
                            color = android.graphics.Color.argb(60, 200, 190, 170)
                            textSize = 28f; textAlign = android.graphics.Paint.Align.CENTER
                            isAntiAlias = true
                        }
                    )
                }
            }

            // ── Minimal title overlay (transient) ──
            if (showTitle && objects.isNotEmpty()) {
                Text(
                    titleText,
                    Modifier.align(Alignment.TopCenter).padding(top = 60.dp),
                    color = WarmGold.copy(alpha = 0.5f), fontSize = 13.sp, letterSpacing = 5.sp
                )
                LaunchedEffect(Unit) { kotlinx.coroutines.delay(5000); showTitle = false }
            }
        }
    }
}

/**
 * Find which object was tapped (2D screen → 3D object hit test).
 */
private fun findObjectAt(
    tapPos: Offset,
    objects: List<GalleryObject>,
    camera: CameraState,
    vw: Float, vh: Float,
    renderer: SpatialRenderer
): GalleryObject? {
    var closest: GalleryObject? = null
    var closestDist = Float.MAX_VALUE
    for (obj in objects) {
        val screenPos = renderer.project(obj.position, camera, vw, vh)
        val frameWidth = vw * 0.22f * obj.scale * camera.zoom
        val frameHeight = frameWidth / obj.aspectRatio
        val left = screenPos.x - frameWidth / 2
        val top = screenPos.y - frameHeight / 2
        if (tapPos.x in left..(left + frameWidth) && tapPos.y in top..(top + frameHeight)) {
            val dx = tapPos.x - screenPos.x; val dy = tapPos.y - screenPos.y
            val dist = sqrt(dx * dx + dy * dy)
            if (dist < closestDist) { closest = obj; closestDist = dist }
        }
    }
    return closest
}

private fun loadBitmap(uri: String?, resolver: android.content.ContentResolver): ImageBitmap? {
    if (uri == null) return null
    return try {
        val u = android.net.Uri.parse(uri)
        val stream = resolver.openInputStream(u)
        stream?.use {
            val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize(0, 0, 600) }
            BitmapFactory.decodeStream(it, null, opts)?.asImageBitmap()
        }
    } catch (_: Exception) { null }
}

private fun sampleSize(w: Int, h: Int, max: Int): Int {
    var s = 1; while ((if (w > 0) w else 4096) / s > max || (if (h > 0) h else 4096) / s > max) s *= 2; return s
}
