package com.galleryflow.engine

import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool
import android.content.Context

/**
 * Layered spatial audio system.
 *
 * Layer 1: Base ambient texture (room tone / drone) — always present
 * Layer 2: Emotional score (adaptive cinematic ambient) — shifts with scene mood
 * Layer 3: Interaction sounds (focus, transitions) — one-shot
 *
 * Sound is the SLOWEST reacting system layer.
 */
class SoundField(context: Context) {

    private val soundPool = SoundPool.Builder()
        .setMaxStreams(6)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    /** Current ambient intensity 0..1 */
    var ambientLevel: Float = 0.15f
        private set
    private var targetAmbient: Float = 0.15f

    /** Current score intensity 0..1 */
    var scoreLevel: Float = 0f
        private set
    private var targetScore: Float = 0f

    /** Motion intensity tracker */
    var motionIntensity: Float = 0f

    /** Scene state influence */
    var sceneState: ObjectState = ObjectState.Idle

    /**
     * Evolve the sound field based on scene context.
     * Call each frame with delta time.
     */
    fun tick(dt: Float) {
        // Set targets based on scene state
        when (sceneState) {
            ObjectState.Focused -> {
                targetAmbient = 0.1f
                targetScore = 0.2f
            }
            ObjectState.Expanded -> {
                targetAmbient = 0.05f
                targetScore = 0.35f
            }
            ObjectState.Transitioning -> {
                targetAmbient = 0.12f
                targetScore = 0.15f
            }
            ObjectState.Idle -> {
                targetAmbient = 0.15f
                targetScore = 0.05f
            }
        }

        // Motion influence — more motion = less ambient
        targetAmbient = (targetAmbient - motionIntensity * 0.05f).coerceIn(0.02f, 0.3f)

        // SLOW evolution — sound is the slowest layer
        val soundLag = 0.3f
        ambientLevel += (targetAmbient - ambientLevel) * soundLag * dt
        scoreLevel += (targetScore - scoreLevel) * soundLag * dt
    }

    /** Trigger an interaction sound */
    fun playInteraction(type: InteractionSound) {
        // In production: play specific sound effects
        // Currently: volume modulation for haptic feedback illusion
        val volume = when (type) {
            InteractionSound.FOCUS -> 0.15f
            InteractionSound.EXPAND -> 0.25f
            InteractionSound.COLLAPSE -> 0.1f
        }
        // Volume pulse handled externally via ambientLevel dip
        ambientLevel = (ambientLevel + volume).coerceIn(0f, 0.3f)
    }

    fun release() {
        soundPool.release()
    }

    enum class InteractionSound { FOCUS, EXPAND, COLLAPSE }
}
