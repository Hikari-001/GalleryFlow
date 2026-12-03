package com.galleryflow.data.local

import androidx.room.*
import com.galleryflow.data.model.MusicTrack
import kotlinx.coroutines.flow.Flow

@Dao
interface MusicTrackDao {

    @Query("SELECT * FROM music_tracks ORDER BY title ASC")
    fun getAllTracks(): Flow<List<MusicTrack>>

    @Query("SELECT * FROM music_tracks WHERE isSelected = 1")
    fun getSelectedTracks(): Flow<List<MusicTrack>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(track: MusicTrack)

    @Update
    suspend fun update(track: MusicTrack)

    @Delete
    suspend fun delete(track: MusicTrack)

    @Query("DELETE FROM music_tracks")
    suspend fun deleteAll()
}
