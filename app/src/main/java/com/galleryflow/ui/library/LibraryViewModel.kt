package com.galleryflow.ui.library

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.galleryflow.data.model.Photo
import com.galleryflow.data.repository.PhotoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LibraryUiState(
    val photos: List<Photo> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
    val isSelectionMode: Boolean = false,
    val selectedPhotos: Set<Long> = emptySet(), // photo ids
    val selectionCount: Int = 0
)

class LibraryViewModel(application: Application) : AndroidViewModel(application) {

    private val photoRepository = PhotoRepository(application.contentResolver)

    private val _uiState = MutableStateFlow(LibraryUiState())
    val uiState: StateFlow<LibraryUiState> = _uiState.asStateFlow()

    init {
        loadPhotos()
    }

    fun loadPhotos() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val photos = photoRepository.loadAllPhotos()
                _uiState.value = _uiState.value.copy(
                    photos = photos,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load photos"
                )
            }
        }
    }

    // ── Selection ──

    fun enterSelectionMode() {
        _uiState.value = _uiState.value.copy(
            isSelectionMode = true,
            selectedPhotos = emptySet()
        )
    }

    fun exitSelectionMode() {
        _uiState.value = _uiState.value.copy(
            isSelectionMode = false,
            selectedPhotos = emptySet()
        )
    }

    fun togglePhotoSelection(photoId: Long) {
        val current = _uiState.value
        val newSelection = current.selectedPhotos.toMutableSet()
        if (newSelection.contains(photoId)) {
            newSelection.remove(photoId)
        } else {
            newSelection.add(photoId)
        }
        _uiState.value = current.copy(
            selectedPhotos = newSelection,
            selectionCount = newSelection.size
        )
    }

    fun isSelected(photoId: Long): Boolean {
        return _uiState.value.selectedPhotos.contains(photoId)
    }

    /** Get the list of selected Photo objects */
    fun getSelectedPhotos(): List<Photo> {
        val selectedIds = _uiState.value.selectedPhotos
        return _uiState.value.photos.filter { selectedIds.contains(it.id) }
    }
}
