package screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import camera.CameraPreview

@Composable
fun BlinkCheckScreen(
    onContinue: () -> Unit
) {
    var faceX by remember { mutableStateOf<Float?>(null) }
    var faceY by remember { mutableStateOf<Float?>(null) }
    var blinkDetected by remember { mutableStateOf(false) }
    val faceDetected = faceX != null && faceY != null

    val instruction = when {
        !faceDetected -> "Please position your face in front of the camera."
        blinkDetected -> "Blink detected! Great job! ✅"

        else -> "Please blink your eyes."
    }

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFFE5E5E5)).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "Blink Check",
            color = Color(0xFF222222),
            fontSize = 32.sp
        )

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = "Let's make sure your camera can detect your blinks!",
            color = Color(0xFF222222),
            fontSize = 16.sp
        )

        Spacer(modifier = Modifier.height(5.dp))

        Box(
            modifier = Modifier.width(300.dp).height(220.dp).background(Color.Black),
            contentAlignment = Alignment.Center
        ) {

            CameraPreview(
                modifier = Modifier.fillMaxSize(),
                onFacePosition = { x, y ->
                    faceX = x
                    faceY = y
                },

                onBlinkDetected = { blinkDetected = true }
            )
        }

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = instruction,
            color = if (blinkDetected)
                Color(0xFF16803D)

            else
                Color(0xFF222222),

            fontSize = 21.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(5.dp))

        Button(
            onClick = onContinue,
            enabled = blinkDetected
        ) {
            Text("Continue")
        }
    }
}

class BlinkingCheck {
}