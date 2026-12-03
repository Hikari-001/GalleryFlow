package com.galleryflow.engine

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.*

/**
 * Perspective projection: 3D → 2D screen coordinates.
 * Renders GalleryObjects with material-dependent shading.
 */
class SpatialRenderer {

    /** Field of view in degrees */
    private val fov = 60f

    /**
     * Project a 3D position to 2D screen coordinates.
     */
    fun project(
        worldPos: ObjectPosition,
        camera: CameraState,
        viewportWidth: Float,
        viewportHeight: Float
    ): Offset {
        val cx = viewportWidth / 2
        val cy = viewportHeight / 2

        // Camera-relative position
        val rx = worldPos.x - camera.x
        val ry = worldPos.y - camera.y
        val rz = worldPos.z - camera.z

        // Simple perspective projection
        val fovScale = 500f / camera.zoom
        val depth = rz + 10f // ensure positive
        val screenX = cx + (rx / depth) * fovScale
        val screenY = cy + (ry / depth) * fovScale

        return Offset(screenX, screenY)
    }

    /**
     * Render a GalleryObject onto the DrawScope canvas.
     * Preserves aspect ratio, applies material shader.
     */
    fun DrawScope.renderObject(
        obj: GalleryObject,
        camera: CameraState,
        bitmap: ImageBitmap?,
        time: Float
    ) {
        val vw = size.width
        val vh = size.height

        // Floating idle motion
        val floatOff = if (obj.state == ObjectState.Idle) {
            GalleryObject.floatOffset(obj.id, time)
        } else ObjectPosition()

        val worldPos = obj.position.plus(floatOff)
        val screenPos = project(worldPos, camera, vw, vh)

        // Aspect-ratio-preserved size
        val baseWidth = vw * 0.22f * obj.scale * camera.zoom
        val (frameW, frameH) = obj.getRenderSize(baseWidth)

        val frameLeft = screenPos.x - frameW / 2
        val frameTop = screenPos.y - frameH / 2

        // Skip off-screen objects
        if (frameLeft + frameW < -100 || frameLeft > vw + 100 ||
            frameTop + frameH < -100 || frameTop > vh + 100) return

        val alpha = obj.alpha.coerceIn(0f, 1f)

        // ── Material-dependent rendering ──
        when (obj.material) {
            Material.Metal -> renderMetalFrame(obj, bitmap, frameLeft, frameTop, frameW, frameH, alpha)
            Material.Glass -> renderGlassFrame(obj, bitmap, frameLeft, frameTop, frameW, frameH, alpha)
            Material.Vinyl -> renderVinylFrame(obj, bitmap, frameLeft, frameTop, frameW, frameH, alpha)
            Material.Paper -> renderPaperFrame(obj, bitmap, frameLeft, frameTop, frameW, frameH, alpha)
        }

        // ── State-dependent overlays ──
        renderStateOverlay(obj, frameLeft, frameTop, frameW, frameH, alpha)
    }

    // ── Material shaders ──

    private fun DrawScope.renderPaperFrame(
        obj: GalleryObject, bmp: ImageBitmap?,
        x: Float, y: Float, w: Float, h: Float, alpha: Float
    ) {
        // Warm paper: soft shadow + warm mat
        drawRect(Color.Black.copy(alpha = 0.15f * alpha), Offset(x + 4, y + 4), Size(w, h))
        drawRect(Color(0xFF2A2520).copy(alpha = alpha), Offset(x - 6, y - 6), Size(w + 12, h + 12))
        if (bmp != null) {
            drawImage(bmp, IntOffset(x.toInt(), y.toInt()), IntSize(w.toInt(), h.toInt()), alpha = alpha)
        }
        drawRect(Color.White.copy(alpha = 0.03f * alpha), Offset(x, y), Size(w, h))
    }

    private fun DrawScope.renderVinylFrame(
        obj: GalleryObject, bmp: ImageBitmap?,
        x: Float, y: Float, w: Float, h: Float, alpha: Float
    ) {
        // Matte dark: deep shadow + minimal frame
        drawRect(Color.Black.copy(alpha = 0.3f * alpha), Offset(x + 8, y + 8), Size(w, h))
        drawRect(Color(0xFF111111).copy(alpha = alpha), Offset(x - 3, y - 3), Size(w + 6, h + 6))
        if (bmp != null) {
            drawImage(bmp, IntOffset(x.toInt(), y.toInt()), IntSize(w.toInt(), h.toInt()), alpha = alpha * 0.95f)
        }
    }

    private fun DrawScope.renderMetalFrame(
        obj: GalleryObject, bmp: ImageBitmap?,
        x: Float, y: Float, w: Float, h: Float, alpha: Float
    ) {
        // Reflective: deeper shadow + metallic border gradient
        drawRect(Color.Black.copy(alpha = 0.25f * alpha), Offset(x + 6, y + 6), Size(w, h))
        drawRect(
            Brush.linearGradient(
                listOf(Color(0xFF3A3520), Color(0xFF504828), Color(0xFF3A3520)),
                Offset(x, y), Offset(x + w, y + h)
            ).let { it },
            Offset(x - 4, y - 4), Size(w + 8, h + 8)
        )
        if (bmp != null) {
            drawImage(bmp, IntOffset(x.toInt(), y.toInt()), IntSize(w.toInt(), h.toInt()), alpha = alpha)
        }
        // Reflection highlight
        drawRect(
            Brush.linearGradient(
                listOf(Color.White.copy(alpha = 0.06f * alpha), Color.Transparent),
                Offset(x, y), Offset(x + w, y + h * 0.3f)
            ),
            Offset(x, y), Size(w, h)
        )
    }

    private fun DrawScope.renderGlassFrame(
        obj: GalleryObject, bmp: ImageBitmap?,
        x: Float, y: Float, w: Float, h: Float, alpha: Float
    ) {
        // Transparent: subtle shadow + glass edge
        drawRect(Color.White.copy(alpha = 0.02f * alpha), Offset(x - 8, y - 8), Size(w + 16, h + 16))
        drawRect(Color.Black.copy(alpha = 0.1f * alpha), Offset(x + 3, y + 3), Size(w, h))
        if (bmp != null) {
            drawImage(bmp, IntOffset(x.toInt(), y.toInt()), IntSize(w.toInt(), h.toInt()), alpha = alpha * 0.9f)
        }
        // Glass reflection
        drawRect(
            Brush.verticalGradient(
                listOf(Color.White.copy(alpha = 0.08f * alpha), Color.Transparent, Color.Transparent, Color.White.copy(alpha = 0.02f * alpha)),
                0f, h
            ),
            Offset(x, y), Size(w, h)
        )
    }

    // ── State overlay ──

    private fun DrawScope.renderStateOverlay(
        obj: GalleryObject, x: Float, y: Float, w: Float, h: Float, alpha: Float
    ) {
        when (obj.state) {
            ObjectState.Focused -> {
                // Warm glow halo
                drawRect(
                    Brush.radialGradient(
                        listOf(WarmGold.copy(alpha = 0.08f * alpha), Color.Transparent),
                        center = Offset(x + w / 2, y + h / 2),
                        radius = w * 0.8f
                    ),
                    Offset(x - 20, y - 20), Size(w + 40, h + 40)
                )
            }
            ObjectState.Expanded -> {
                // Stronger cinematic glow
                drawRect(
                    Brush.radialGradient(
                        listOf(WarmGold.copy(alpha = 0.15f * alpha), Color.Transparent, Color.Transparent),
                        center = Offset(x + w / 2, y + h / 2),
                        radius = w * 1.5f
                    ),
                    Offset(x - 60, y - 60), Size(w + 120, h + 120)
                )
            }
            ObjectState.Transitioning -> {
                // Motion blur ring
                val intensity = obj.transitionProgress
                drawRect(
                    Brush.radialGradient(
                        listOf(Color.White.copy(alpha = 0.03f * intensity), Color.Transparent),
                        center = Offset(x + w / 2, y + h / 2),
                        radius = w * 0.6f
                    ),
                    Offset(x - 10, y - 10), Size(w + 20, h + 20)
                )
            }
            else -> {} // Idle: no overlay
        }
    }

    companion object {
        val WarmGold = Color(0xFFC7B8A5)
    }
}
