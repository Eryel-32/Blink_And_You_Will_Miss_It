package camera

import com.google.mlkit.vision.face.Face

class BlinkCheck {
    private var eyesWereClosed = false
    fun detectBlink(face: Face): Boolean {

        val leftEye = face.leftEyeOpenProbability
        val rightEye = face.rightEyeOpenProbability

        // may return null if it cannot classify the eyes.
        if (leftEye == null || rightEye == null) {
            return false
        }

        val eyesClosed = leftEye < 0.4f && rightEye < 0.4f
        val eyesOpen = leftEye > 0.6f && rightEye > 0.6f

        if (eyesClosed) {
            eyesWereClosed = true
        }

        if (eyesWereClosed && eyesOpen) {
            eyesWereClosed = false
            return true
        }

        return false
    }

    fun reset() {
        eyesWereClosed = false
    }
}
