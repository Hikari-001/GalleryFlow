package com.galleryflow.ui.music

import android.app.Service
import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import android.os.Binder
import android.os.IBinder

/**
 * Background music service for gallery ambiance.
 *
 * Wraps MediaPlayer with seamless looping and low volume (10-25%)
 * for non-intrusive cinematic background audio.
 */
class MusicService : Service() {

    private var mediaPlayer: MediaPlayer? = null
    private var currentVolume: Float = 0.15f // default 15%

    inner class MusicBinder : Binder() {
        fun getService(): MusicService = this@MusicService
    }

    private val binder = MusicBinder()

    override fun onBind(intent: Intent?): IBinder = binder

    override fun onCreate() {
        super.onCreate()
        mediaPlayer = MediaPlayer().apply {
            isLooping = true
            setVolume(currentVolume, currentVolume)
        }
    }

    fun playTrack(uri: Uri) {
        mediaPlayer?.apply {
            reset()
            try {
                setDataSource(this@MusicService, uri)
                prepare()
                start()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun play() {
        mediaPlayer?.start()
    }

    fun pause() {
        mediaPlayer?.pause()
    }

    fun stop() {
        mediaPlayer?.apply {
            if (isPlaying) stop()
            reset()
        }
    }

    fun setVolume(volume: Float) {
        currentVolume = volume.coerceIn(0f, 0.25f) // capped at 25%
        mediaPlayer?.setVolume(currentVolume, currentVolume)
    }

    fun isPlaying(): Boolean = mediaPlayer?.isPlaying ?: false

    fun getVolume(): Float = currentVolume

    override fun onDestroy() {
        mediaPlayer?.apply {
            if (isPlaying) stop()
            release()
        }
        mediaPlayer = null
        super.onDestroy()
    }
}
