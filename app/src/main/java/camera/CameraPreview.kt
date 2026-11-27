package camera

import android.util.Log
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import java.util.concurrent.Executors

@androidx.annotation.OptIn(ExperimentalGetImage::class)
@Composable
fun CameraPreview(
    modifier: Modifier = Modifier.fillMaxWidth(),
    onFacePosition: (Float?, Float?) -> Unit,
    onBlinkDetected: () -> Unit
) {

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    DisposableEffect(lifecycleOwner) {

        val executor = Executors.newSingleThreadExecutor()
        val mainExecutor = ContextCompat.getMainExecutor(context)

        val options = FaceDetectorOptions.Builder()
            .setPerformanceMode(
                FaceDetectorOptions.PERFORMANCE_MODE_FAST
            )
            .setClassificationMode(
                FaceDetectorOptions.CLASSIFICATION_MODE_ALL
            )
            .build()

        val detector = FaceDetection.getClient(options)
        val blinkCheck = BlinkCheck()

        val cameraProviderFuture =
            ProcessCameraProvider.getInstance(context)

        var cameraProvider: ProcessCameraProvider? = null

        cameraProviderFuture.addListener({

            try {

                cameraProvider = cameraProviderFuture.get()

                val preview = Preview.Builder().build()

                preview.surfaceProvider = previewView.surfaceProvider

                val analysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(
                        ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST
                    )
                    .build()

                analysis.setAnalyzer(executor) { imageProxy ->

                    val mediaImage = imageProxy.image

                    if (mediaImage == null) {
                        imageProxy.close()
                        return@setAnalyzer
                    }

                    val image = InputImage.fromMediaImage(
                        mediaImage,
                        imageProxy.imageInfo.rotationDegrees
                    )

                    detector.process(image)

                        .addOnSuccessListener { faces ->

                            if (faces.isNotEmpty()) {

                                val face = faces.maxByOrNull {
                                    it.boundingBox.width() *
                                            it.boundingBox.height()
                                }

                                if (face != null) {

                                    val centerX =
                                        face.boundingBox.centerX()
                                            .toFloat() /
                                                image.width.toFloat()

                                    val centerY =
                                        face.boundingBox.centerY()
                                            .toFloat() /
                                                image.height.toFloat()

                                    // Report face position
                                    mainExecutor.execute {
                                        onFacePosition(
                                            centerX,
                                            centerY
                                        )
                                    }

                                    // Check for a blink
                                    if (
                                        blinkCheck.detectBlink(face)
                                    ) {

                                        mainExecutor.execute {
                                            onBlinkDetected()
                                        }
                                    }
                                }

                            } else {

                                blinkCheck.reset()

                                mainExecutor.execute {
                                    onFacePosition(null, null)
                                }
                            }
                        }

                        .addOnFailureListener { error ->

                            Log.e(
                                "FaceDetection",
                                "Face detection failed",
                                error
                            )
                        }

                        .addOnCompleteListener {
                            imageProxy.close()
                        }
                }

                cameraProvider?.unbindAll()

                cameraProvider?.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_FRONT_CAMERA, preview, analysis)
            }
            catch (e: Exception) {
                Log.e("CameraPreview", "Unable to start camera", e)
            }
        }, mainExecutor)

        onDispose {
            cameraProvider?.unbindAll()
            detector.close()
            executor.shutdown()
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier
    )
}

class CameraPreview {
}