package screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import camera.CameraPreview
import com.griffith.blink_and_you_will_miss_it.R
import data.ConfigurationsDataStore
import game.CameraController
import game.ConfigButton
import game.GameAction
import game.GamePointer
import game.InteractionManager
import game.InteractionState
import kotlinx.coroutines.delay

// this will be where the game takes place
// for now its a testing ground
@Composable
fun GameScreen(
    onContinue: () -> Unit,
    onOpenConfigurations: () -> Unit,
    configurationsOpen: Boolean
) {

    val context = LocalContext.current
    val density = LocalDensity.current

    // raeds the settings
    val dataStore = remember { ConfigurationsDataStore(context) }
    val sensitivity by dataStore.sensitivity.collectAsState(initial = 50f)
    val cameraEnabled by dataStore.cameraEnabled.collectAsState(initial = true)
    val fontSize by dataStore.fontSize.collectAsState(initial = 24f)
    val subtitlesEnabled by dataStore.subtitlesEnabled.collectAsState(initial = true)

    //camera controller
    val cameraController = remember { CameraController() }


    //interaction manager
    val interactionManager = remember {
        InteractionManager()
    }

    // regiseter temporary object
    LaunchedEffect(Unit) {
        interactionManager.registerObject(
            objectId = "test_object",
            action = GameAction.OBJECT_BLINK
        )
        interactionManager.makeAvailable("test_object")
    }

    // Current interaction state
    val interactionState = interactionManager.getState("test_object")
    val selectedObjectId = interactionManager.selectedObjectId

    // object possition
    var eyeBounds by remember { mutableStateOf<Rect?>(null) }

    // pointer position
    var screenSize by remember { mutableStateOf(IntSize.Zero) }
    var pointerPosition by remember { mutableStateOf(Offset.Zero) }
    val pointerSizePx = with(density) { 12.dp.toPx() }

    fun clampPointer(pos: Offset): Offset {
        if (screenSize.width <= 0 || screenSize.height <= 0) return pos
        val maxX = (screenSize.width - pointerSizePx).coerceAtLeast(0f)
        val maxY = (screenSize.height - pointerSizePx).coerceAtLeast(0f)
        return Offset(
            x = pos.x.coerceIn(0f, maxX),
            y = pos.y.coerceIn(0f, maxY)
        )
    }

    // State
    LaunchedEffect(selectedObjectId) {
        val selectedId = selectedObjectId

        if (selectedId != null) {
            delay(3000L)
            interactionManager.finishSelection(selectedId)
        }
    }

    // Subtitles
    val subtitle = when (interactionState) {
        InteractionState.HIDDEN -> ""
        InteractionState.AVAILABLE -> "Look around. There's something to discover."
        InteractionState.HOVERED -> "You're looking at something..."
        InteractionState.SELECTED -> "You blinked!"
    }

    // agme screen
    Box(
        modifier = Modifier.fillMaxSize().background(Color(0xFF333333)).pointerInput(
            sensitivity,
            configurationsOpen,
            selectedObjectId,
            eyeBounds
        ) {
            detectDragGestures(

                //  starts dragging
                onDragStart = { position ->
                    if (!configurationsOpen) {
                        pointerPosition = position
                    }

                    if (!configurationsOpen && selectedObjectId == null) {
                        val isOverObject = eyeBounds?.contains(position) == true

                        if (isOverObject) {
                            interactionManager.updateHoveredObject("test_object"
                            )
                        }

                        else {
                            interactionManager.updateHoveredObject(null)
                        }
                    }
                },

                //  moves the camera
                onDrag = { change, dragAmount ->
                    if (!configurationsOpen) {
                        change.consume()

                        pointerPosition = clampPointer(change.position)

                        cameraController.moveCamera(
                            deltaX = dragAmount.x,
                            deltaY = dragAmount.y,
                            sensitivity = sensitivity
                        )

                        // player is looking  at the interactive object
                        if (selectedObjectId == null) {
                            val isOverObject = eyeBounds?.contains(change.position) == true

                            if (isOverObject) {
                                interactionManager.updateHoveredObject("test_object")

                            }

                            else {
                                interactionManager.updateHoveredObject(null)
                            }
                        }
                    }
                },

                // Keep the hovered state after the finger
                // is released so the player can blink.
                onDragEnd = {},

                onDragCancel = {}
            )
        }
    ) {

        //  environment layer
        Box(
            modifier = Modifier.fillMaxSize().graphicsLayer {
                translationX = cameraController.offsetX
                translationY = cameraController.offsetY
            }
        ) {

            // temp background
            Box(modifier = Modifier.fillMaxSize().background(Color.White))

            // interactive object marker
            if (interactionState != InteractionState.HIDDEN) {

                Image(
                    painter = painterResource(id = when (interactionState) {
                        InteractionState.HIDDEN -> R.drawable.eye_available
                        InteractionState.AVAILABLE -> R.drawable.eye_available
                        InteractionState.HOVERED -> R.drawable.eye_hover
                        InteractionState.SELECTED -> R.drawable.eye_selected
                    }
                    ),

                    contentDescription = "Interactive object",

                    modifier = Modifier.align(Alignment.Center).size(64.dp).onGloballyPositioned { coordinates ->
                        eyeBounds = coordinates.boundsInRoot()
                    }
                )
            }
        }

        // game pointer
        if (!configurationsOpen) {
            val clampedPosition = clampPointer(pointerPosition)
            GamePointer(
                modifier = Modifier.offset(x = with(density) { clampedPosition.x.toDp() }, y = with(density) { clampedPosition.y.toDp() }).zIndex(5f),
                isHovering = interactionState == InteractionState.HOVERED
            )
        }

        // subtitle layer
        if (subtitlesEnabled && subtitle.isNotEmpty()) {
            Text(
                text = subtitle,
                fontSize = fontSize.sp,
                color = Color.White,

                modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 24.dp, vertical = 45.dp).zIndex(2f)
            )
        }

        // Config button
        Box(modifier = Modifier.align(Alignment.TopEnd).padding(20.dp).zIndex(3f)) {
            ConfigButton(onClick = onOpenConfigurations)
        }

        // bLinnk detections
        if (cameraEnabled && !configurationsOpen) {
            CameraPreview(
                modifier = Modifier.size(1.dp).alpha(0f),
                onFacePosition = { _, _ -> },
                onBlinkDetected = {

                    if (!configurationsOpen && interactionManager.hoveredObjectId != null) {
                        interactionManager.onBlink()
                    }
                }
            )
        }
    }
}