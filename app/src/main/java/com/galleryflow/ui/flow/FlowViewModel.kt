package com.galleryflow.ui.flow

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.galleryflow.data.local.AppDatabase
import com.galleryflow.data.model.Exhibition
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class FlowUiState(
    val exhibitions: List<Exhibition> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

class FlowViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val exhibitionDao = db.exhibitionDao()

    private val _uiState = MutableStateFlow(FlowUiState())
    val uiState: StateFlow<FlowUiState> = _uiState.asStateFlow()

    init {
        // Load exhibitions from Room only — no AI curation
        viewModelScope.launch {
            exhibitionDao.getAllExhibitions().collect { list ->
                _uiState.value = FlowUiState(exhibitions = list, isLoading = false)
            }
        }
    }

    fun deleteExhibition(exhibition: Exhibition) {
        viewModelScope.launch {
            exhibitionDao.deleteById(exhibition.id)
        }
    }

    fun updateExhibition(exhibition: Exhibition) {
        viewModelScope.launch {
            exhibitionDao.update(exhibition)
        }
    }

    fun saveExhibition(exhibition: Exhibition) {
        viewModelScope.launch { exhibitionDao.insert(exhibition) }
    }

    fun removePhotoFromExhibition(exhibition: Exhibition, photoId: Long) {
        viewModelScope.launch {
            val updatedPhotos = exhibition.photos.filter { it.id != photoId }
            if (updatedPhotos.isEmpty()) {
                exhibitionDao.deleteById(exhibition.id)
            } else {
                exhibitionDao.insert(exhibition.copy(photos = updatedPhotos))
            }
        }
    }
}
