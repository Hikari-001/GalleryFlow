package com.galleryflow.ui.gallery3d

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color as AndroidColor
import com.galleryflow.data.model.Photo
import kotlinx.coroutines.*
import java.io.InputStream
import java.net.URL

/**
 * Manages the procedural 3D gallery scene.
 *
 * Constructs a gallery room with walls, floor, ceiling,
 * track lights, and dynamically placed photo frames.
 *
 * Uses Filament directly for geometry/materials since SceneView's
 * higher-level nodes don't cover procedural mesh generation.
 *
 * Scene units: meters (1 unit = 1 meter)
 * Room dimensions: 8m wide × 5m deep × 3.5m tall
 */
class GallerySceneManager {

    // ── Room dimensions ──
    data class RoomConfig(
        val width: Float = 8.0f,     // X axis
        val depth: Float = 5.0f,     // Z axis
        val height: Float = 3.5f,    // Y axis
        val wallThickness: Float = 0.1f
    )

    // ── Frame layout ──
    data class FramePlacement(
        val photoIndex: Int,
        val positionX: Float,
        val positionY: Float,
        val positionZ: Float,
        val width: Float,
        val height: Float,
        val rotationY: Float = 0f  // slight rotation for salon-style
    )

    private val room = RoomConfig()

    /**
     * Calculate frame positions on the back wall.
     * Uses a gallery-style layout: center-justified grid with
     * varying sizes for visual interest.
     */
    fun calculateFrameLayout(photos: List<Photo>): List<FramePlacement> {
        if (photos.isEmpty()) return emptyList()

        val placements = mutableListOf<FramePlacement>()
        val wallMargin = 0.4f
        val availableWidth = room.width - 2 * wallMargin
        val availableHeight = room.height - 1.0f // above floor level

        when {
            photos.size == 1 -> {
                // Single large center piece
                placements.add(FramePlacement(
                    photoIndex = 0,
                    positionX = 0f,
                    positionY = room.height * 0.55f,
                    positionZ = -(room.depth / 2f - room.wallThickness),
                    width = 2.0f,
                    height = 2.5f
                ))
            }
            photos.size <= 3 -> {
                // Horizontal row
                val spacing = availableWidth / (photos.size + 1)
                photos.forEachIndexed { i, _ ->
                    placements.add(FramePlacement(
                        photoIndex = i,
                        positionX = -availableWidth / 2 + spacing * (i + 1),
                        positionY = room.height * 0.55f,
                        positionZ = -(room.depth / 2f - room.wallThickness),
                        width = 1.5f,
                        height = 2.0f
                    ))
                }
            }
            photos.size <= 6 -> {
                // Two rows
                val cols = (photos.size + 1) / 2
                photos.forEachIndexed { i, _ ->
                    val row = i / cols
                    val col = i % cols
                    val xSpacing = availableWidth / (cols + 1)
                    placements.add(FramePlacement(
                        photoIndex = i,
                        positionX = -availableWidth / 2 + xSpacing * (col + 1),
                        positionY = room.height * 0.6f - row * 2.0f,
                        positionZ = -(room.depth / 2f - room.wallThickness),
                        width = 1.2f,
                        height = 1.6f
                    ))
                }
            }
            else -> {
                // Salon-style hang: 3 rows, varied sizes
                val rows = 3
                val cols = (photos.size + rows - 1) / rows
                photos.forEachIndexed { i, _ ->
                    val row = i / cols
                    val col = i % cols
                    val rowCount = minOf(cols, photos.size - row * cols)
                    val xSpacing = availableWidth / (rowCount + 1)
                    val sizeVariation = 0.8f + (i % 3) * 0.2f // vary frame sizes
                    placements.add(FramePlacement(
                        photoIndex = i,
                        positionX = -availableWidth / 2 + xSpacing * (col + 1),
                        positionY = room.height * 0.65f - row * 1.5f,
                        positionZ = -(room.depth / 2f - room.wallThickness),
                        width = 1.0f * sizeVariation,
                        height = 1.35f * sizeVariation,
                        rotationY = (i % 5 - 2) * 2f // subtle angle variation
                    ))
                }
            }
        }

        return placements
    }

    /**
     * Generate vertex positions for a simple quad (wall/floor/ceiling plane).
     * Returns 6 vertices (2 triangles) with positions.
     */
    fun createPlaneVertices(
        centerX: Float, centerY: Float, centerZ: Float,
        width: Float, height: Float,
        normal: Triple<Float, Float, Float>
    ): FloatArray {
        val hw = width / 2
        val hh = height / 2

        // Determine plane orientation from normal
        val (nx, ny, nz) = normal

        return when {
            ny > 0.9f -> floatArrayOf( // Horizontal plane (floor/ceiling)
                centerX - hw, centerY, centerZ - hh,  // bottom-left
                centerX + hw, centerY, centerZ - hh,  // bottom-right
                centerX + hw, centerY, centerZ + hh,  // top-right
                centerX - hw, centerY, centerZ - hh,  // bottom-left
                centerX + hw, centerY, centerZ + hh,  // top-right
                centerX - hw, centerY, centerZ + hh   // top-left
            )
            nz > 0.9f || nz < -0.9f -> floatArrayOf( // Wall (Z-facing)
                centerX - hw, centerY - hh, centerZ,
                centerX + hw, centerY - hh, centerZ,
                centerX + hw, centerY + hh, centerZ,
                centerX - hw, centerY - hh, centerZ,
                centerX + hw, centerY + hh, centerZ,
                centerX - hw, centerY + hh, centerZ
            )
            else -> floatArrayOf( // Wall (X-facing)
                centerX, centerY - hh, centerZ - hw,
                centerX, centerY - hh, centerZ + hw,
                centerX, centerY + hh, centerZ + hw,
                centerX, centerY - hh, centerZ - hw,
                centerX, centerY + hh, centerZ + hw,
                centerX, centerY + hh, centerZ - hw
            )
        }
    }

    companion object {
        /** Dark wood floor color */
        val FloorColor = floatArrayOf(0.12f, 0.08f, 0.04f, 1f)
        /** Matte black ceiling */
        val CeilingColor = floatArrayOf(0.04f, 0.04f, 0.06f, 1f)
        /** Gallery white walls (warm tone) */
        val WallColor = floatArrayOf(0.18f, 0.17f, 0.16f, 1f)
        /** Frame border: dark gold */
        val FrameBorderColor = floatArrayOf(0.55f, 0.48f, 0.38f, 1f)
    }
}
