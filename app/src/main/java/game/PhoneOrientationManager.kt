package game

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.math.abs

class PhoneOrientationManager(context: Context) : SensorEventListener {
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    var orientationStatus by mutableStateOf(if (accelerometer != null) OrientationState.CHECKING else OrientationState.UNAVAILABLE)
        private set

    fun start() {
        accelerometer?.let {
            sensorManager.registerListener(
                this,
                it,
                SensorManager.SENSOR_DELAY_UI
            )
        }
    }

    fun stop() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {

        if (event == null) return

        // Get acceleration values for each axis
        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]

        // phones tilt in each direction
        val horizontalTilt = abs(x)
        val forwardTilt = abs(y)
        val verticalTilt = abs(z)

        // check if the phone is held horizontally and update its status
        orientationStatus = when {
            verticalTilt < 7f -> OrientationState.CHECKING
            horizontalTilt > 3f -> OrientationState.TILT_LEFT_RIGHT
            forwardTilt > 3f -> OrientationState.TILT_FORWARD_BACKWARD

            else -> OrientationState.CORRECT
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Not needed
    }
}


