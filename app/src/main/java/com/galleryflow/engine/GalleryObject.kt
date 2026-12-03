package com.galleryflow.engine

/**
 * States every GalleryObject must pass through.
 * Transitions are NEVER instantaneous — physics-driven only.
 */
enum class ObjectState { Idle, Focused, Expanded, Transitioning }

/**
 * Material determines surface rendering quality.
 */
enum class Material { Vinyl, Paper, Metal, Glass }

/**
 * 3D spatial position with velocity for physics simulation.
 */
data class ObjectPosition(
    val x: Float = 0f,
    val y: Float = 0f,
    val z: Float = 0f
) {
    operator fun plus(other: ObjectPosition) = ObjectPosition(x + other.x, y + other.y, z + other.z)
    operator fun times(f: Float) = ObjectPosition(x * f, y * f, z * f)
    fun lerp(target: ObjectPosition, t: Float) = ObjectPosition(
        x + (target.x - x) * t,
        y + (target.y - y) * t,
        z + (target.z - z) * t
    )
    fun distanceTo(other: ObjectPosition): Float {
        val dx = x - other.x; val dy = y - other.y; val dz = z - other.z
        return kotlin.math.sqrt(dx * dx + dy * dy + dz * dz)
    }
}

/**
 * Unified GalleryObject — the only primitive in the spatial system.
 */
class GalleryObject(
    val id: String,
    var state: ObjectState = ObjectState.Idle,
    var material: Material = Material.Paper,

    /** Intrinsic aspect ratio (w/h). SACRED — NEVER distorted. */
    var aspectRatio: Float = 1.5f,

    /** Current spatial position */
    var position: ObjectPosition = ObjectPosition(),
    /** Target position (animation destination) */
    var targetPosition: ObjectPosition = ObjectPosition(),
    /** Velocity for inertia simulation */
    var velocity: ObjectPosition = ObjectPosition(),

    var scale: Float = 1f,
    var targetScale: Float = 1f,
    var rotation: Float = 0f,
    var alpha: Float = 1f,
    var targetAlpha: Float = 1f,

    /** Blur radius in dp (lagged behind motion) */
    var blurRadius: Float = 0f,
    var targetBlur: Float = 0f,

    /** Photo URI for rendering */
    val photoUri: String? = null,

    /** Metadata */
    var title: String? = null,
    var narrative: String? = null,

    /** Children — for exhibition objects that expand into multiple framed pieces */
    var children: List<GalleryObject> = emptyList(),

    /** Whether this object is expanded (exhibition containing children) */
    var isExpanded: Boolean = false,

    /** State transition progress 0..1, for interpolation during Transitioning */
    var transitionProgress: Float = 0f,
    var transitionDuration: Float = 800f, // ms
    var transitionElapsed: Float = 0f
) {
    /**
     * Initiate a state transition. Never instantaneous.
     */
    fun transitionTo(targetState: ObjectState, durationMs: Float = 800f) {
        if (state == targetState && targetState != ObjectState.Transitioning) return
        state = ObjectState.Transitioning
        transitionProgress = 0f
        transitionDuration = durationMs
        transitionElapsed = 0f
    }

    /**
     * Tick the transition forward. Returns true when complete.
     */
    fun tickTransition(dtMs: Float): Boolean {
        if (state != ObjectState.Transitioning) return true
        transitionElapsed += dtMs
        transitionProgress = (transitionElapsed / transitionDuration).coerceIn(0f, 1f)
        return transitionProgress >= 1f
    }

    /**
     * Compute rendered size preserving aspect ratio.
     * @param frameWidth Available frame width
     * @return Pair(width, height) maintaining intrinsic aspect ratio
     */
    fun getRenderSize(frameWidth: Float): Pair<Float, Float> {
        val h = frameWidth / aspectRatio
        return Pair(frameWidth, h)
    }

    companion object {
        /** Apply a gentle floating motion offset based on time. For idle objects. */
        fun floatOffset(id: String, time: Float, amplitude: Float = 8f): ObjectPosition {
            val seed = id.hashCode()
            return ObjectPosition(
                x = kotlin.math.sin(time * 0.7f + seed) * amplitude * 0.5f,
                y = kotlin.math.sin(time * 0.5f + seed * 2) * amplitude,
                z = kotlin.math.cos(time * 0.3f + seed) * amplitude * 0.3f
            )
        }
    }
}
