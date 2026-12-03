package com.galleryflow.data.local

import androidx.room.*
import com.galleryflow.data.model.Exhibition
import kotlinx.coroutines.flow.Flow

@Dao
interface ExhibitionDao {

    @Query("SELECT * FROM exhibitions ORDER BY createdAt DESC")
    fun getAllExhibitions(): Flow<List<Exhibition>>

    @Query("SELECT * FROM exhibitions WHERE id = :id")
    suspend fun getExhibitionById(id: String): Exhibition?

    @Query("SELECT * FROM exhibitions WHERE source = :source ORDER BY createdAt DESC")
    fun getExhibitionsBySource(source: String): Flow<List<Exhibition>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(exhibition: Exhibition)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(exhibitions: List<Exhibition>)

    @Update
    suspend fun update(exhibition: Exhibition)

    @Delete
    suspend fun delete(exhibition: Exhibition)

    @Query("DELETE FROM exhibitions WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM exhibitions")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM exhibitions")
    suspend fun count(): Int
}
