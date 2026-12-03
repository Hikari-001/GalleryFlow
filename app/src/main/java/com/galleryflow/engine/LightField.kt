package com.galleryflow.engine

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope

/**
 * Reactive emotional lighting system.
 * - Follows attention anchor (focal object)
 * - Lags behind camera motion
 * - Shifts color based on scene mood and object state
 */
class LightField {

    /** Current warm/cool balance. 0=cool, 1=warm. Smoothed. */
    var warmth: Float = 0.6f
    private var targetWarmth: Float = 0.6f

    /** Light intensity. Smoothed. */
    var intensity: Float = 0.25f
    private var targetIntensity: Float = 0.25f

    /** Light center position (screen space). Smoothed. */
    var lightCenterX: Float = 0.5f
    var lightCenterY: Float = 0.3f
    private var targetCenterX: Float = 0.5f
    private var targetCenterY: Float = 0.3f

    /** Light radius. Smoothed. */
    var radius: Float = 0.7f
    private var targetRadius: Float = 0.7f

    /** Update targets based on scene state. Called when attention changes. */
    fun setAttention(obj: GalleryObject?, state: ObjectState) {
        when (state) {
            ObjectState.Focused -> {
                targetWarmth = 0.75f
                targetIntensity = 0.4f
                targetRadius = 0.5f
            }
            ObjectState.Expanded -> {
                targetWarmth = 0.6f
                targetIntensity = 0.5f
                targetRadius = 0.9f
            }
            ObjectState.Transitioning -> {
                targetWarmth = 0.5f
                targetIntensity = 0.2f
            }
            ObjectState.Idle -> {
                targetWarmth = 0.6f
                targetIntensity = 0.25f
                targetRadius = 0.7f
            }
        }
    }

    /** Smooth all values toward targets. Light lags behind camera. */
    fun tick(dt: Float) {
        val lag = 1.5f // light lag factor
        warmth += (targetWarmth - warmth) * lag * dt
        intensity += (targetIntensity - intensity) * lag * dt
        radius += (targetRadius - radius) * lag * dt
        lightCenterX += (targetCenterX - lightCenterX) * lag * dt
        lightCenterY += (targetCenterY - lightCenterY) * lag * dt
    }
}

/**
 * Renders the light field onto the canvas.
 */
fun DrawScope.renderLightField(light: LightField, w: Float, h: Float) {
    val warmColor = Color(0xFFFFF3E0).copy(alpha = light.warmth * light.intensity)
    val coolColor = Color(0xFFE8EEFF).copy(alpha = (1f - light.warmth) * light.intensity * 0.5f)

    // Warm central glow
    drawCircle(
        Brush.radialGradient(
            listOf(warmColor, Color.Transparent),
            center = Offset(light.lightCenterX * w, light.lightCenterY * h),
            radius = light.radius * w
        ),
        radius = light.radius * w,
        center = Offset(light.lightCenterX * w, light.lightCenterY * h)
    )

    // Cool ambient fill
    if (coolColor.alpha > 0.01f) {
        drawRect(coolColor)
    }
}
