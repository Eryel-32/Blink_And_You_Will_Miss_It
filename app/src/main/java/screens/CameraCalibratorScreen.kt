package screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
fun CameraCalibratorScreen(
    onContinue: () -> Unit
) {

    var cameraPermissionGranted by remember { mutableStateOf(false) }
    var faceX by remember { mutableStateOf<Float?>(null) }
    var faceY by remember { mutableStateOf<Float?>(null) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        granted ->
            cameraPermissionGranted = granted
        }

    LaunchedEffect(Unit) { permissionLauncher.launch(Manifest.permission.CAMERA) }
    val faceDetected = faceX != null && faceY != null
    val horizontallyCentered = faceX != null && faceX!! in 0.30f..0.70f
    val verticallyCentered = faceY != null && faceY!! in 0.25f..0.75f
    val correctlyPositioned = faceDetected && horizontallyCentered && verticallyCentered

    val instruction = when {
        !faceDetected -> "Please position your face in front of the camera."
        faceX!! < 0.40f -> "Move your phone to the left. ⬅️"
        faceX!! > 0.60f -> "Move your phone to the right. ➡️"
        faceY!! < 0.35f -> "Tilt your phone up. ⬆️"
        faceY!! > 0.65f -> "Tilt your phone down. ⬇️"

        else ->
            "Your face is correctly positioned! ✅"
    }

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFFE5E5E5)).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Camera Calibration",
            color = Color(0xFF222222),
            fontSize = 32.sp
        )

        Spacer(modifier = Modifier.height(15.dp))

        if (cameraPermissionGranted) {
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
                    onBlinkDetected = {
                        // during calibration this is not needed
                    }
                )
            }

            Spacer(modifier = Modifier.height(15.dp))

            Text(
                text = instruction,
                color = if (correctlyPositioned)
                    Color(0xFF16803D)
                else
                    Color(0xFF222222),

                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onContinue,
                enabled = correctlyPositioned
            ) {
                Text("Continue")
            }

        }

        else {
            Text(
                text = "Camera permission is required to continue.",
                color = Color(0xFF222222),
                fontSize = 22.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }
            ) {
                Text("Grant camera permission")
            }
        }
    }
}

class CameraCalibratorScreen {
}