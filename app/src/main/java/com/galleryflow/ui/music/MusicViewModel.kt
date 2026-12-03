package com.galleryflow.ui.music

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.net.Uri
import android.os.IBinder
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.galleryflow.data.model.MusicTrack
import com.galleryflow.data.repository.MusicRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class MusicUiState(
    val tracks: List<MusicTrack> = emptyList(),
    val currentTrack: MusicTrack? = null,
    val isPlaying: Boolean = false,
    val volume: Float = 0.15f,
    val isLoading: Boolean = false
)

class MusicViewModel(application: Application) : AndroidViewModel(application) {

    private val musicRepository = MusicRepository(application.contentResolver)
    private var musicService: MusicService? = null
    private var isBound = false

    private val _uiState = MutableStateFlow(MusicUiState())
    val uiState: StateFlow<MusicUiState> = _uiState.asStateFlow()

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as MusicService.MusicBinder
            musicService = binder.getService()
            isBound = true
            _uiState.value = _uiState.value.copy(
                isPlaying = musicService?.isPlaying() ?: false
            )
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            musicService = null
            isBound = false
        }
    }

    fun bindService(context: Context) {
        val intent = Intent(context, MusicService::class.java)
        context.bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
    }

    fun unbindService(context: Context) {
        if (isBound) {
            context.unbindService(serviceConnection)
            isBound = false
        }
    }

    fun loadTracks() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val tracks = musicRepository.loadAllMusic()
                _uiState.value = _uiState.value.copy(
                    tracks = tracks,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    tracks = emptyList()
                )
            }
        }
    }

    fun playTrack(track: MusicTrack) {
        musicService?.playTrack(Uri.parse(track.uri))
        _uiState.value = _uiState.value.copy(
            currentTrack = track,
            isPlaying = true
        )
    }

    fun togglePlayPause() {
        val service = musicService ?: return
        if (service.isPlaying()) {
            service.pause()
            _uiState.value = _uiState.value.copy(isPlaying = false)
        } else {
            service.play()
            _uiState.value = _uiState.value.copy(isPlaying = true)
        }
    }

    fun stop() {
        musicService?.stop()
        _uiState.value = _uiState.value.copy(
            isPlaying = false,
            currentTrack = null
        )
    }

    fun setVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 0.25f)
        musicService?.setVolume(clamped)
        _uiState.value = _uiState.value.copy(volume = clamped)
    }

    override fun onCleared() {
        super.onCleared()
        musicService?.stop()
    }
}
