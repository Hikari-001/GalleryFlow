package com.galleryflow.engine

/**
 * Camera state — the single source of navigation truth.
 * All spatial rendering derives from camera position and target.
 */
data class CameraState(
    /** Camera position in 3D space */
    var x: Float = 0f,
    var y: Float = 0f,
    var z: Float = 8f,

    /** Look-at target */
    var targetX: Float = 0f,
    var targetY: Float = 0f,
    var targetZ: Float = 0f,

    /** Velocity for inertia (drag momentum) */
    var velocityX: Float = 0f,
    var velocityY: Float = 0f,

    /** Zoom level. 1.0 = default. Range 0.3..4.0 */
    var zoom: Float = 1f,
    var targetZoom: Float = 1f,
    var zoomVelocity: Float = 0f,

    /** Currently focused object (null = no focus) */
    var focalObject: GalleryObject? = null,

    /** Orbital camera angle for idle orbiting */
    var orbitAngle: Float = 0f,

    /** Viewport dimensions for projection */
    var viewportWidth: Float = 1080f,
    var viewportHeight: Float = 1920f
)

/**
 * Camera physics controller.
 * Maps gestures to camera operations, applies inertia.
 */
class CameraController {

    /** Drag friction: higher = stops faster */
    private val friction = 0.92f
    /** Zoom friction */
    private val zoomFriction = 0.88f
    /** Minimum velocity to stop */
    private val minVelocity = 0.01f

    /**
     * Apply drag (orbit). dx/dy are normalized to viewport.
     */
    fun orbit(camera: CameraState, dx: Float, dy: Float) {
        camera.orbitAngle += dx * 2f
        camera.targetY = (camera.targetY + dy * 5f).coerceIn(-4f, 4f)
        camera.velocityX = dx * 10f
        camera.velocityY = dy * 10f
    }

    /**
     * Apply pinch zoom (dolly).
     */
    fun dolly(camera: CameraState, factor: Float) {
        camera.targetZoom = (camera.targetZoom * factor).coerceIn(0.3f, 4f)
        camera.zoomVelocity = (factor - 1f) * 5f
    }

    /**
     * Focus on a specific object. Camera orbits to frame it.
     */
    fun focusOn(camera: CameraState, obj: GalleryObject) {
        camera.focalObject = obj
        camera.targetX = obj.position.x
        camera.targetY = obj.position.y
        camera.targetZ = obj.position.z
        camera.targetZoom = 1.2f
        camera.velocityX = 0f
        camera.velocityY = 0f
    }

    /**
     * Release focus. Camera returns to idle floating.
     */
    fun releaseFocus(camera: CameraState) {
        camera.focalObject = null
        camera.targetX = 0f
        camera.targetY = 0f
        camera.targetZ = 0f
        camera.targetZoom = 1f
    }

    /**
     * Tick inertia simulation. Call every frame.
     * @param dt delta time in seconds
     */
    fun tick(camera: CameraState, dt: Float) {
        // Apply velocity to position (orbit angle)
        camera.orbitAngle += camera.velocityX * dt
        camera.targetY += camera.velocityY * dt
        camera.zoom += camera.zoomVelocity * dt

        // Friction decay
        camera.velocityX *= friction
        camera.velocityY *= friction
        camera.zoomVelocity *= zoomFriction

        // Stop tiny velocities
        if (kotlin.math.abs(camera.velocityX) < minVelocity) camera.velocityX = 0f
        if (kotlin.math.abs(camera.velocityY) < minVelocity) camera.velocityY = 0f
        if (kotlin.math.abs(camera.zoomVelocity) < minVelocity) camera.zoomVelocity = 0f

        // Smooth zoom toward target
        camera.zoom += (camera.targetZoom - camera.zoom) * 3f * dt

        // Orbit camera position from angle
        val orbitRadius = 8f / camera.zoom
        camera.x = camera.targetX + kotlin.math.sin(camera.orbitAngle) * orbitRadius
        camera.z = camera.targetZ + kotlin.math.cos(camera.orbitAngle) * orbitRadius * 0.6f
        camera.y = camera.targetY + 1.5f
    }
}
