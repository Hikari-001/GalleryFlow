package com.galleryflow.ui.gallery3d

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.galleryflow.data.model.Photo
import kotlinx.coroutines.*
import java.io.InputStream
import java.net.URL

/**
 * Loads photo bitmaps and prepares them as textures for the 3D gallery frames.
 *
 * In a production build, this would use Filament's Texture + Material APIs.
 * For the SceneView/Filament pipeline, we load Bitmaps and bind them
 * to dynamically generated materials on quad geometry.
 */
class FrameRenderer {

    /**
     * Load a photo bitmap from its URI.
     * Supports content:// URIs (MediaStore) and file:// URIs.
     */
    suspend fun loadBitmap(photo: Photo, contentResolver: android.content.ContentResolver): Bitmap? {
        return withContext(Dispatchers.IO) {
            try {
                val uri = android.net.Uri.parse(photo.uri)
                val inputStream: InputStream? = contentResolver.openInputStream(uri)
                inputStream?.use { stream ->
                    // Decode with downscaling to keep texture memory manageable
                    val options = BitmapFactory.Options().apply {
                        inJustDecodeBounds = true
                    }
                    BitmapFactory.decodeStream(stream, null, options)
                    // Reset stream
                    val stream2 = contentResolver.openInputStream(uri)
                    val sampleSize = calculateSampleSize(
                        options.outWidth, options.outHeight,
                        maxWidth = 1024, maxHeight = 1024
                    )
                    val decodeOptions = BitmapFactory.Options().apply {
                        inSampleSize = sampleSize
                    }
                    stream2?.use { s ->
                        BitmapFactory.decodeStream(s, null, decodeOptions)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }
    }

    private fun calculateSampleSize(
        width: Int, height: Int,
        maxWidth: Int, maxHeight: Int
    ): Int {
        var sampleSize = 1
        while (width / sampleSize > maxWidth || height / sampleSize > maxHeight) {
            sampleSize *= 2
        }
        return sampleSize
    }

    /**
     * Data class representing a rendered frame ready for the 3D scene.
     */
    data class RenderedFrame(
        val photoIndex: Int,
        val bitmap: Bitmap?,
        val placement: GallerySceneManager.FramePlacement
    )
}
