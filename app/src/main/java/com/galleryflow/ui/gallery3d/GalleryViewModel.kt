package com.galleryflow.ui.gallery3d

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import com.galleryflow.data.local.AppDatabase
import com.galleryflow.data.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class GalleryUiState(
    val exhibition: Exhibition? = null,
    val lightingProfile: LightingProfile = LightingProfile.Default,
    val colorProfile: ColorProfile = ColorProfile.Default,
    val focusedFrameIndex: Int = -1,
    val isLoading: Boolean = true,
    val error: String? = null
)

class GalleryViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val exhibitionDao = db.exhibitionDao()
    private val prefs = application.getSharedPreferences("gallery_notes", Context.MODE_PRIVATE)

    private val _uiState = MutableStateFlow(GalleryUiState())
    val uiState: StateFlow<GalleryUiState> = _uiState.asStateFlow()

    fun getNote(photoId: Long): String = prefs.getString("note_$photoId", "") ?: ""
    fun setNote(photoId: Long, text: String) { prefs.edit().putString("note_$photoId", text).apply() }

    fun getLabel(photoId: Long, defaultName: String): String = prefs.getString("label_$photoId", defaultName) ?: defaultName
    fun setLabel(photoId: Long, text: String) { prefs.edit().putString("label_$photoId", text).apply() }

    fun loadExhibitionDirect(exhibition: Exhibition) {
        _uiState.value = GalleryUiState(exhibition = exhibition, isLoading = false)
    }

    suspend fun loadExhibition(exhibitionId: String) {
        _uiState.value = _uiState.value.copy(isLoading = true)
        try {
            val e = exhibitionDao.getExhibitionById(exhibitionId)
            if (e != null) _uiState.value = GalleryUiState(exhibition = e, isLoading = false)
            else _uiState.value = GalleryUiState(isLoading = false, error = "Not found")
        } catch (ex: Exception) {
            _uiState.value = GalleryUiState(isLoading = false, error = ex.message)
        }
    }

    fun updateLighting(profile: LightingProfile) { _uiState.value = _uiState.value.copy(lightingProfile = profile) }
    fun updateColor(profile: ColorProfile) { _uiState.value = _uiState.value.copy(colorProfile = profile) }
    fun removePhoto(photoId: Long) {
        val c = _uiState.value.exhibition ?: return
        _uiState.value = _uiState.value.copy(exhibition = c.copy(photos = c.photos.filter { it.id != photoId }))
    }

    fun replacePhoto(oldPhotoId: Long, newPhoto: Photo) {
        val c = _uiState.value.exhibition ?: return
        val updatedPhotos = c.photos.map { if (it.id == oldPhotoId) newPhoto else it }
        _uiState.value = _uiState.value.copy(exhibition = c.copy(photos = updatedPhotos))
    }

    fun addPhotos(newPhotos: List<Photo>) {
        val c = _uiState.value.exhibition ?: return
        // Avoid duplicates by URI
        val existingUris = c.photos.map { it.uri }.toSet()
        val unique = newPhotos.filter { it.uri !in existingUris }
        if (unique.isNotEmpty()) {
            _uiState.value = _uiState.value.copy(exhibition = c.copy(photos = c.photos + unique))
        }
    }
}
