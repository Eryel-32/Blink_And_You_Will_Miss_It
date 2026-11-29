package game

import androidx.compose.runtime.*

class CameraController {
    var offsetX by mutableFloatStateOf(0f)
        private set
    var offsetY by mutableFloatStateOf(0f)
        private set

    fun moveCamera(
        deltaX: Float,
        deltaY: Float,
        sensitivity: Float
    ) {

        // Convert percentage into a multiplier
        val multiplier = sensitivity / 50f

        offsetX += deltaX * multiplier
        offsetY += deltaY * multiplier
    }

    fun resetCamera() {
        offsetX = 0f
        offsetY = 0f
    }
}