package com.galleryflow.ui.exhibition

import androidx.lifecycle.ViewModel
import com.galleryflow.data.model.Exhibition
import com.galleryflow.data.model.Photo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ExhibitionUiState(
    val exhibition: Exhibition? = null,
    val currentPhotoIndex: Int = 0,
    val isImmersive: Boolean = false,     // UI hidden
    val showNarration: Boolean = true,
    val autoplayEnabled: Boolean = true
)

class ExhibitionViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ExhibitionUiState())
    val uiState: StateFlow<ExhibitionUiState> = _uiState.asStateFlow()

    fun loadExhibition(exhibition: Exhibition, autoplayEnabled: Boolean = true) {
        _uiState.value = ExhibitionUiState(
            exhibition = exhibition,
            currentPhotoIndex = 0,
            autoplayEnabled = autoplayEnabled
        )
    }

    fun nextPhoto() {
        val state = _uiState.value
        val exhibition = state.exhibition ?: return
        if (state.currentPhotoIndex < exhibition.photos.size - 1) {
            _uiState.value = state.copy(
                currentPhotoIndex = state.currentPhotoIndex + 1
            )
        }
    }

    fun previousPhoto() {
        val state = _uiState.value
        if (state.currentPhotoIndex > 0) {
            _uiState.value = state.copy(
                currentPhotoIndex = state.currentPhotoIndex - 1
            )
        }
    }

    fun setPhotoIndex(index: Int) {
        val state = _uiState.value
        val exhibition = state.exhibition ?: return
        if (index in exhibition.photos.indices) {
            _uiState.value = state.copy(currentPhotoIndex = index)
        }
    }

    fun toggleImmersive() {
        _uiState.value = _uiState.value.copy(
            isImmersive = !_uiState.value.isImmersive
        )
    }

    fun toggleNarration() {
        _uiState.value = _uiState.value.copy(
            showNarration = !_uiState.value.showNarration
        )
    }

    fun toggleAutoplay() {
        _uiState.value = _uiState.value.copy(
            autoplayEnabled = !_uiState.value.autoplayEnabled
        )
    }

    val currentPhoto: Photo?
        get() {
            val state = _uiState.value
            return state.exhibition?.photos?.getOrNull(state.currentPhotoIndex)
        }

    val photoCount: Int
        get() = _uiState.value.exhibition?.photos?.size ?: 0
}
