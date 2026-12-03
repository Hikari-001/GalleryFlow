package com.galleryflow.ui.exhibition

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.galleryflow.data.local.AppDatabase
import com.galleryflow.data.model.*
import com.galleryflow.data.repository.PhotoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

data class CreateExhibitionUiState(
    val selectedPhotos: List<Photo> = emptyList(),
    val title: String = "",
    val narrative: String = "",
    val theme: String = "memory",
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null
)

class CreateExhibitionViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val exhibitionDao = db.exhibitionDao()
    private val photoRepository = PhotoRepository(application.contentResolver)
    private val prefs = application.getSharedPreferences("gallery_custom_themes", Context.MODE_PRIVATE)

    private val _uiState = MutableStateFlow(CreateExhibitionUiState())
    val uiState: StateFlow<CreateExhibitionUiState> = _uiState.asStateFlow()

    private val _customThemes = MutableStateFlow<List<Pair<String, String>>>(emptyList())
    val customThemes: StateFlow<List<Pair<String, String>>> = _customThemes.asStateFlow()

    init {
        loadCustomThemes()
    }

    private fun loadCustomThemes() {
        val set = prefs.getStringSet("custom_themes", emptySet()) ?: emptySet()
        _customThemes.value = set.map { label ->
            val key = "custom_" + label.lowercase().replace(Regex("[\\s/]+"), "_").replace(Regex("[^a-z0-9_]"), "")
            key to label
        }
    }

    /** Returns built-in + user custom themes combined */
    fun allThemes(): List<Pair<String, String>> = THEMES + _customThemes.value

    /** Add a new custom theme and auto-select it */
    fun addCustomTheme(label: String) {
        val trimmed = label.trim()
        if (trimmed.isEmpty() || trimmed.length > 16) return
        // Don't duplicate built-in labels
        if (THEMES.any { it.second.equals(trimmed, ignoreCase = true) }) {
            updateTheme(THEMES.first { it.second.equals(trimmed, ignoreCase = true) }.first)
            return
        }
        val current = (prefs.getStringSet("custom_themes", emptySet()) ?: emptySet()).toMutableSet()
        if (current.add(trimmed)) {
            prefs.edit().putStringSet("custom_themes", current).apply()
            loadCustomThemes()
        }
        val key = "custom_" + trimmed.lowercase().replace(Regex("[\\s/]+"), "_").replace(Regex("[^a-z0-9_]"), "")
        updateTheme(key)
    }

    /** Remove a custom theme from saved presets */
    fun removeCustomTheme(label: String) {
        val current = (prefs.getStringSet("custom_themes", emptySet()) ?: emptySet()).toMutableSet()
        if (current.remove(label)) {
            prefs.edit().putStringSet("custom_themes", current).apply()
            loadCustomThemes()
            // If currently selected, revert to first built-in
            val state = _uiState.value
            val key = "custom_" + label.lowercase().replace(Regex("[\\s/]+"), "_").replace(Regex("[^a-z0-9_]"), "")
            if (state.theme == key) {
                _uiState.value = state.copy(theme = THEMES.first().first)
            }
        }
    }

    /** Expose reload for external callers (e.g. after deletion from UI) */
    fun reloadCustomThemes() { loadCustomThemes() }

    fun initPhotos(photos: List<Photo>) {
        if (photos.isNotEmpty()) {
            val theme = suggestTheme(photos)
            _uiState.value = _uiState.value.copy(
                selectedPhotos = photos,
                title = autoGenerateTitle(photos),
                narrative = generateNarrative(photos, theme),
                theme = theme
            )
        }
    }

    /** Load photos by their MediaStore IDs */
    fun loadPhotosByIds(ids: List<Long>) {
        viewModelScope.launch {
            try {
                val allPhotos = photoRepository.loadAllPhotos()
                val selected = allPhotos.filter { ids.contains(it.id) }
                if (selected.isNotEmpty()) {
                    initPhotos(selected)
                }
            } catch (_: Exception) { }
        }
    }

    fun updateTitle(title: String) {
        _uiState.value = _uiState.value.copy(title = title)
    }

    fun updateNarrative(narrative: String) {
        _uiState.value = _uiState.value.copy(narrative = narrative)
    }

    fun updateTheme(theme: String) {
        _uiState.value = _uiState.value.copy(theme = theme)
    }

    fun saveExhibition() {
        val state = _uiState.value
        if (state.selectedPhotos.isEmpty()) return

        viewModelScope.launch {
            _uiState.value = state.copy(isSaving = true, error = null)
            try {
                val exhibition = Exhibition(
                    id = "manual_${UUID.randomUUID()}",
                    title = state.title.ifBlank { "Untitled Exhibition" },
                    narrative = state.narrative.ifBlank { "A collection of moments." },
                    theme = state.theme,
                    photos = state.selectedPhotos,
                    source = ExhibitionSource.MANUAL,
                    colorProfileJson = "",
                    lightingProfileJson = ""
                )
                exhibitionDao.insert(exhibition)
                _uiState.value = _uiState.value.copy(isSaving = false, isSaved = true)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    error = e.message ?: "Failed to save"
                )
            }
        }
    }

    companion object {
        val THEMES = listOf(
            "night" to "Night",
            "city" to "City",
            "warmth" to "Warmth",
            "solitude" to "Solitude",
            "journey" to "Journey",
            "memory" to "Memory",
            "light" to "Light",
            "stillness" to "Stillness"
        )

        private fun autoGenerateTitle(photos: List<Photo>): String {
            val themes = listOf(
                "Fragments of Light", "Quiet Hours", "Echoes & Shadows",
                "Between Moments", "The Space Between", "Undiscovered Stillness",
                "A Certain Light", "Memory Surface", "Drift", "Passage"
            )
            return themes[photos.size % themes.size]
        }

        private fun generateNarrative(photos: List<Photo>, theme: String): String {
            val count = photos.size
            return when (theme) {
                "night" -> "$count frames captured in the quiet darkness."
                "city" -> "A walk through $count moments in the urban landscape."
                "warmth" -> "$count glimpses of light that lingers."
                "solitude" -> "A solitary collection of $count quiet reflections."
                "journey" -> "$count steps along an unfolding path."
                else -> "$count moments woven into a visual story."
            }
        }

        private fun suggestTheme(photos: List<Photo>): String {
            return THEMES[photos.size % THEMES.size].first
        }
    }
}
