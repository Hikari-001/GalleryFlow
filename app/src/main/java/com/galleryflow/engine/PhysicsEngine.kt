package com.galleryflow.engine

import kotlin.math.*

/**
 * Physics simulation engine.
 * All motion follows simulated physics — inertia-based easing,
 * overshoot + settle for focus, blur lag.
 */
class PhysicsEngine {

    /** Spring stiffness for focus settle */
    private val springStiffness = 8f
    /** Spring damping (0=no damping, 1=critical) */
    private val springDamping = 0.6f
    /** Overshoot factor for focus transitions */
    private val overshootAmount = 1.08f

    /**
     * Simulate one tick for all objects.
     * @param objects All gallery objects
     * @param dt Delta time in seconds
     */
    fun simulate(objects: List<GalleryObject>, dt: Float) {
        for (obj in objects) {
            tickObject(obj, dt)
        }
    }

    /**
     * Physics tick for a single object.
     */
    private fun tickObject(obj: GalleryObject, dt: Float) {
        // Handle state transition
        if (obj.state == ObjectState.Transitioning) {
            val done = obj.tickTransition(dt * 1000f)
            if (done) {
                // Determine next state based on context
                obj.state = if (obj.isExpanded) ObjectState.Expanded
                            else if (obj.scale > 1.05f) ObjectState.Focused
                            else ObjectState.Idle
            }
        }

        // Spring physics for position
        val dx = obj.targetPosition.x - obj.position.x
        val dy = obj.targetPosition.y - obj.position.y
        val dz = obj.targetPosition.z - obj.position.z

        val ax = dx * springStiffness - obj.velocity.x * springDamping * 4f
        val ay = dy * springStiffness - obj.velocity.y * springDamping * 4f
        val az = dz * springStiffness - obj.velocity.z * springDamping * 4f

        obj.velocity = ObjectPosition(
            obj.velocity.x + ax * dt,
            obj.velocity.y + ay * dt,
            obj.velocity.z + az * dt
        )

        obj.position = ObjectPosition(
            obj.position.x + obj.velocity.x * dt,
            obj.position.y + obj.velocity.y * dt,
            obj.position.z + obj.velocity.z * dt
        )

        // Scale spring (with overshoot for focus)
        val scaleDiff = obj.targetScale - obj.scale
        val scaleForce = scaleDiff * springStiffness * 1.5f
        obj.scale += scaleForce * dt
        if (obj.state == ObjectState.Transitioning) {
            // Overshoot during transition
            val rawOvershoot = 1f + (overshootAmount - 1f) * (1f - obj.transitionProgress).coerceIn(0f, 1f)
            obj.scale *= (1f + (rawOvershoot - 1f) * 0.1f)
        }

        // Alpha interpolation (smooth)
        obj.alpha += (obj.targetAlpha - obj.alpha) * 5f * dt

        // Blur — LAGS behind motion (key visual principle)
        val motionIntensity = sqrt(
            obj.velocity.x * obj.velocity.x +
            obj.velocity.y * obj.velocity.y +
            obj.velocity.z * obj.velocity.z
        )
        obj.targetBlur = motionIntensity * 0.5f
        obj.blurRadius += (obj.targetBlur - obj.blurRadius) * 2f * dt

        // Rotation (time-based, not animation-based)
        obj.rotation += dt * 0.1f
    }

    /**
     * Ease-out cubic (for camera damping).
     */
    fun easeOutCubic(t: Float): Float {
        val t1 = t.coerceIn(0f, 1f)
        return 1f - (1f - t1) * (1f - t1) * (1f - t1)
    }
}
