package com.galleryflow.data.model

/**
 * Represents a local photo from the device's MediaStore.
 */
data class Photo(
    val id: Long,
    val uri: String,
    val displayName: String,
    val timestamp: Long,
    val mimeType: String = "image/jpeg",
    val width: Int = 0,
    val height: Int = 0,
    val size: Long = 0L
)
