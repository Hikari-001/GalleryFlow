package com.galleryflow.data.local

import androidx.room.TypeConverter
import com.galleryflow.data.model.ColorProfile
import com.galleryflow.data.model.LightingProfile
import com.galleryflow.data.model.Photo
import org.json.JSONArray
import org.json.JSONObject

/**
 * Room TypeConverters for complex types stored as JSON in the database.
 */
class Converters {

    // ── Photo list ↔ JSON ──

    @TypeConverter
    fun photoListToJson(photos: List<Photo>): String {
        val arr = JSONArray()
        photos.forEach { photo ->
            arr.put(JSONObject().apply {
                put("id", photo.id)
                put("uri", photo.uri)
                put("displayName", photo.displayName)
                put("timestamp", photo.timestamp)
                put("mimeType", photo.mimeType)
                put("width", photo.width)
                put("height", photo.height)
                put("size", photo.size)
            })
        }
        return arr.toString()
    }

    @TypeConverter
    fun jsonToPhotoList(json: String): List<Photo> {
        if (json.isBlank()) return emptyList()
        val arr = JSONArray(json)
        val photos = mutableListOf<Photo>()
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            photos.add(
                Photo(
                    id = obj.optLong("id", 0),
                    uri = obj.optString("uri", ""),
                    displayName = obj.optString("displayName", "Unknown"),
                    timestamp = obj.optLong("timestamp", 0),
                    mimeType = obj.optString("mimeType", "image/jpeg"),
                    width = obj.optInt("width", 0),
                    height = obj.optInt("height", 0),
                    size = obj.optLong("size", 0)
                )
            )
        }
        return photos
    }

    // ── ColorProfile ↔ JSON ──

    @TypeConverter
    fun colorProfileToJson(profile: ColorProfile): String {
        return JSONObject().apply {
            put("warmth", profile.warmth.toDouble())
            put("saturation", profile.saturation.toDouble())
            put("brightness", profile.brightness.toDouble())
            put("contrast", profile.contrast.toDouble())
            put("vignetteStrength", profile.vignetteStrength.toDouble())
            put("grainStrength", profile.grainStrength.toDouble())
        }.toString()
    }

    @TypeConverter
    fun jsonToColorProfile(json: String): ColorProfile {
        if (json.isBlank()) return ColorProfile.Default
        val obj = JSONObject(json)
        return ColorProfile(
            warmth = obj.optDouble("warmth", 0.55).toFloat(),
            saturation = obj.optDouble("saturation", 0.85).toFloat(),
            brightness = obj.optDouble("brightness", 0.0).toFloat(),
            contrast = obj.optDouble("contrast", 0.05).toFloat(),
            vignetteStrength = obj.optDouble("vignetteStrength", 0.55).toFloat(),
            grainStrength = obj.optDouble("grainStrength", 0.04).toFloat()
        )
    }

    // ── LightingProfile ↔ JSON ──

    @TypeConverter
    fun lightingProfileToJson(profile: LightingProfile): String {
        return JSONObject().apply {
            put("ambientIntensity", profile.ambientIntensity.toDouble())
            put("colorTemperature", profile.colorTemperature.toDouble())
            put("spotIntensity", profile.spotIntensity.toDouble())
            put("spotAngle", profile.spotAngle.toDouble())
            put("shadowSoftness", profile.shadowSoftness.toDouble())
        }.toString()
    }

    @TypeConverter
    fun jsonToLightingProfile(json: String): LightingProfile {
        if (json.isBlank()) return LightingProfile.Default
        val obj = JSONObject(json)
        return LightingProfile(
            ambientIntensity = obj.optDouble("ambientIntensity", 0.25).toFloat(),
            colorTemperature = obj.optDouble("colorTemperature", 0.3).toFloat(),
            spotIntensity = obj.optDouble("spotIntensity", 0.7).toFloat(),
            spotAngle = obj.optDouble("spotAngle", 30.0).toFloat(),
            shadowSoftness = obj.optDouble("shadowSoftness", 0.5).toFloat()
        )
    }
}
