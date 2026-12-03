package com.galleryflow.data.repository

import com.galleryflow.curator.AICurator
import com.galleryflow.curator.CurationEngine
import com.galleryflow.data.model.Exhibition
import com.galleryflow.data.model.Photo

/**
 * Coordinates photo curation — fetches photos, sends to AI,
 * and returns organized exhibitions. Falls back to time-based
 * grouping when AI is unavailable.
 */
class CurationRepository(
    private val photoRepository: PhotoRepository,
    private val aiCurator: AICurator,
    private val curationEngine: CurationEngine
) {

    /**
     * Curate exhibitions from all photos.
     * First tries AI curation; falls back to rule-based engine.
     */
    suspend fun curateExhibitions(): Result<List<Exhibition>> {
        return try {
            val photos = photoRepository.loadAllPhotos()

            if (photos.isEmpty()) {
                return Result.success(emptyList())
            }

            // Try AI curation first
            val aiResult = aiCurator.curate(photos)
            if (aiResult.isSuccess) {
                val exhibitions = aiResult.getOrThrow()
                if (exhibitions.isNotEmpty()) {
                    return Result.success(exhibitions)
                }
            }

            // Fallback: time-based curation
            val fallback = curationEngine.curateByTimeGroups(photos)
            Result.success(fallback)

        } catch (e: Exception) {
            // Ultimate fallback
            try {
                val photos = photoRepository.loadAllPhotos()
                Result.success(curationEngine.curateByTimeGroups(photos))
            } catch (e2: Exception) {
                Result.failure(e2)
            }
        }
    }

    /**
     * Curate a limited set of recent photos for faster results.
     */
    suspend fun curateRecent(limit: Int = 50): Result<List<Exhibition>> {
        return try {
            val photos = photoRepository.getRecentPhotos(limit)

            if (photos.isEmpty()) {
                return Result.success(emptyList())
            }

            val aiResult = aiCurator.curate(photos)
            if (aiResult.isSuccess && aiResult.getOrThrow().isNotEmpty()) {
                return aiResult
            }

            Result.success(curationEngine.curateByTimeGroups(photos))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
