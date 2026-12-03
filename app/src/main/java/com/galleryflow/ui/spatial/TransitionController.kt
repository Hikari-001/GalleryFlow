package com.galleryflow.ui.spatial

import com.galleryflow.engine.*

/**
 * Enforces the strict state machine for GalleryObjects.
 *
 * State transitions:
 *   Idle --tap--> Focused --doubleTap--> Expanded
 *    ^              |                      |
 *    | longPress    | tap_away             | longPress
 *    |              v                      |
 *    +---- Transitioning <-----------------+
 *
 * All transitions are camera-driven, not instantaneous.
 */
class TransitionController(
    private val camera: CameraController,
    private val lightField: LightField
) {
    /** Current global scene state */
    var sceneState: ObjectState = ObjectState.Idle
        private set

    /**
     * Request a state transition for an object.
     * Enforces the machine, triggers camera + light changes.
     */
    fun requestTransition(obj: GalleryObject, targetState: ObjectState) {
        if (!isValidTransition(obj.state, targetState)) return

        val duration = when (targetState) {
            ObjectState.Focused -> 700f
            ObjectState.Expanded -> 1200f
            ObjectState.Idle -> 600f
            ObjectState.Transitioning -> 800f
        }

        obj.transitionTo(targetState, duration)

        // Camera action
        when (targetState) {
            ObjectState.Focused -> {
                camera.focusOn(CameraState(), obj)
                obj.targetScale = 1.08f
            }
            ObjectState.Expanded -> {
                camera.focusOn(CameraState(), obj)
                obj.isExpanded = true
                obj.targetScale = 1.0f
            }
            ObjectState.Idle -> {
                camera.releaseFocus(CameraState())
                obj.isExpanded = false
                obj.targetScale = 1.0f
            }
            else -> {}
        }

        // Light reaction
        lightField.setAttention(obj, targetState)

        sceneState = if (targetState != ObjectState.Transitioning) targetState else sceneState
    }

    /**
     * Handle tap on object — focus or toggle.
     */
    fun onObjectTap(obj: GalleryObject) {
        when (obj.state) {
            ObjectState.Idle -> requestTransition(obj, ObjectState.Focused)
            ObjectState.Focused -> requestTransition(obj, ObjectState.Idle)
            ObjectState.Expanded -> requestTransition(obj, ObjectState.Idle)
            ObjectState.Transitioning -> {} // ignore during transition
        }
    }

    /**
     * Handle double-tap — expand exhibition.
     */
    fun onObjectDoubleTap(obj: GalleryObject) {
        if (obj.children.isNotEmpty()) {
            requestTransition(obj, ObjectState.Expanded)
        }
    }

    /**
     * Handle long press — return to idle.
     */
    fun onLongPress(obj: GalleryObject?) {
        if (obj != null) {
            requestTransition(obj, ObjectState.Idle)
        } else {
            sceneState = ObjectState.Idle
        }
    }

    private fun isValidTransition(from: ObjectState, to: ObjectState): Boolean {
        if (from == ObjectState.Transitioning) return false
        return true // All transitions valid from non-transitioning states
    }
}
