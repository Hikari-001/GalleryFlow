package com.galleryflow.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A local music track selected by the user for gallery background music.
 */
@Entity(tableName = "music_tracks")
data class MusicTrack(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val uri: String,
    val title: String,
    val artist: String = "Unknown",
    val durationMs: Long = 0,
    val isSelected: Boolean = false
)
