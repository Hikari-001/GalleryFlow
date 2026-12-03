package com.galleryflow.data.model

/**
 * User-adjustable lighting profile for the 3D gallery scene.
 * Controls ambient light, spot/track lights, and light color temperature.
 */
data class LightingProfile(
    /** 0.0 (pitch black) to 1.0 (fully bright ambient) */
    val ambientIntensity: Float = 0.25f,
    /** 2800K (warm) to 6500K (cool) via normalized 0..1 */
    val colorTemperature: Float = 0.3f,
    /** 0.0 to 1.0 — intensity of track/spot lights on frames */
    val spotIntensity: Float = 0.7f,
    /** Spotlight cone angle in degrees */
    val spotAngle: Float = 30f,
    /** Shadow softness 0..1 */
    val shadowSoftness: Float = 0.5f
) {
    companion object {
        val Default = LightingProfile()
        val GalleryWarm = LightingProfile(
            ambientIntensity = 0.3f, colorTemperature = 0.2f, spotIntensity = 0.8f
        )
        val GalleryCool = LightingProfile(
            ambientIntensity = 0.25f, colorTemperature = 0.8f, spotIntensity = 0.6f
        )
        val Dramatic = LightingProfile(
            ambientIntensity = 0.1f, colorTemperature = 0.35f, spotIntensity = 0.9f, spotAngle = 20f
        )

        /** Convert normalized temperature (0..1) to Kelvin */
        fun toKelvin(normalized: Float): Float {
            return 2800f + (6500f - 2800f) * normalized.coerceIn(0f, 1f)
        }
    }
}
