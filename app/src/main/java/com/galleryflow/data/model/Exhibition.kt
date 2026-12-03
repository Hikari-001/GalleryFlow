package com.galleryflow.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.galleryflow.data.local.Converters

/**
 * Source of an exhibition — either AI-curated or manually created by the user.
 */
enum class ExhibitionSource { AI, MANUAL }

/**
 * An exhibition — a film-like grouping of photos displayed in the 3D gallery.
 */
@Entity(tableName = "exhibitions")
@TypeConverters(Converters::class)
data class Exhibition(
    @PrimaryKey
    val id: String,
    val title: String,
    val narrative: String,
    val theme: String,
    val photos: List<Photo>,
    val coverIndex: Int = 0,
    val source: ExhibitionSource = ExhibitionSource.AI,
    val colorProfileJson: String = "",
    val lightingProfileJson: String = "",
    val createdAt: Long = System.currentTimeMillis()
) {
    val coverPhoto: Photo
        get() = if (photos.isNotEmpty() && coverIndex < photos.size) {
            photos[coverIndex]
        } else if (photos.isNotEmpty()) {
            photos.first()
        } else {
            throw IllegalStateException("Exhibition must have at least one photo")
        }

    val photoCount: Int
        get() = photos.size

    val isManual: Boolean
        get() = source == ExhibitionSource.MANUAL
}
