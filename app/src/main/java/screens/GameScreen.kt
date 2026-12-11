package screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.pointerInput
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
import game.SceneManager
import game.StoryLoader
import game.StorySceneCanvas
import kotlinx.coroutines.delay
import ui.GameColor
import androidx.compose.ui.Alignment
import androidx.compose.ui.layout.onGloballyPositioned

// helper to compute slower, readable dialogue duration
private fun dialogueDurationMs(text: String): Long {
    return maxOf(4500L, text.length * 65L)
}

// this will be where the game takes place
@Composable
fun GameScreen(
    onContinue: () -> Unit,
    onOpenConfigurations: () -> Unit,
    configurationsOpen: Boolean,
    initialSceneIndex: Int = 0,
    onSaveProgress: (currentScene: Int, storyCompleted: Boolean) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val density = LocalDensity.current

    // reads the settings
    val dataStore = remember { ConfigurationsDataStore(context) }
    val sensitivity by dataStore.sensitivity.collectAsState(initial = 50f)
    val cameraEnabled by dataStore.cameraEnabled.collectAsState(initial = true)
    val fontSize by dataStore.fontSize.collectAsState(initial = 24f)
    val subtitlesEnabled by dataStore.subtitlesEnabled.collectAsState(initial = true)

    // loads story and tracks the scene and their moments
    val storyLoader = remember { StoryLoader(context) }
    val sceneManager = remember { SceneManager(storyLoader) }

    // starts from initialSceneIndex
    LaunchedEffect(initialSceneIndex) {
        sceneManager.loadStory(fileName = "story.json", startSceneIndex = initialSceneIndex)
    }

    val currentScene = sceneManager.currentScene
    val currentMoment = sceneManager.currentMoment

    // turns the index into a 1 based number for saving progress
    fun toSavedSceneNumber(index: Int): Int = index.coerceAtLeast(1)

    // camera controller
    val cameraController = remember { CameraController() }

    // sensitivity of the camera
    val sensitivityMultiplier = (sensitivity / 50f).coerceIn(0.2f, 3.0f)

    // interaction manager
    val interactionManager = remember { InteractionManager() }

    // object and clock screen anchors
    var objectScreenCenter by remember { mutableStateOf<Offset?>(null) }
    var clockBounds by remember { mutableStateOf<Rect?>(null) }

    // screen size and gaze/look pointer position
    var screenSize by remember { mutableStateOf(IntSize.Zero) }
    var pointerPosition by remember { mutableStateOf(Offset.Zero) }
    val pointerSizePx = with(density) { 12.dp.toPx() }
    val eyeSizeDp = 48.dp
    val eyeSizePx = with(density) { eyeSizeDp.toPx() }

    fun clampPointer(pos: Offset): Offset {
        if (screenSize.width <= 0 || screenSize.height <= 0) return pos
        val maxX = (screenSize.width - pointerSizePx).coerceAtLeast(0f)
        val maxY = (screenSize.height - pointerSizePx).coerceAtLeast(0f)
        return Offset(
            x = pos.x.coerceIn(0f, maxX),
            y = pos.y.coerceIn(0f, maxY)
        )
    }

    // center pointer on screen once screenSize is known
    LaunchedEffect(screenSize) {
        if (screenSize.width > 0 && screenSize.height > 0 && pointerPosition == Offset.Zero) {
            pointerPosition = clampPointer(
                Offset(screenSize.width / 2f, screenSize.height / 2f)
            )
        }
    }

    // tracks actions, waiting for blink, and target objects
    var activeAction by remember { mutableStateOf<String?>(null) }
    var waitingForBlink by remember { mutableStateOf(false) }
    var activeTarget by remember { mutableStateOf<String?>(null) }

    // moves to the next scene
    fun moveToNextScene() {
        val nextIndex = sceneManager.currentSceneIndex + 1

        if (nextIndex < sceneManager.scenes.size) {
            sceneManager.goToScene(nextIndex)
            activeAction = null
            activeTarget = null
            waitingForBlink = false
            interactionManager.updateHoveredObject(null)
            onSaveProgress(toSavedSceneNumber(nextIndex), false)
        } else {
            onSaveProgress(toSavedSceneNumber(sceneManager.currentSceneIndex), true)
            onContinue()
        }
    }

    // moves to the next moment in the scene
    fun advanceMoment() {
        waitingForBlink = false
        val sceneFinished = sceneManager.advanceMoment()

        if (sceneFinished) {
            moveToNextScene()
        }
    }

    // runs the current moment and pauses dialogue countdown when configurationsOpen is true
    LaunchedEffect(
        sceneManager.currentSceneIndex,
        sceneManager.currentMomentIndex,
        currentMoment,
        configurationsOpen
    ) {
        val moment = currentMoment ?: return@LaunchedEffect

        when (moment.type) {
            "dialogue" -> {
                waitingForBlink = false
                val spokenText = moment.text.orEmpty()
                var remainingMs = dialogueDurationMs(spokenText)

                while (remainingMs > 0L) {
                    if (configurationsOpen) {
                        delay(100L)
                        continue
                    }
                    val stepMs = minOf(100L, remainingMs)
                    delay(stepMs)
                    remainingMs -= stepMs
                }

                if (!configurationsOpen) {
                    advanceMoment()
                }
            }

            "stage" -> {
                val action = moment.action.orEmpty()
                activeAction = action

                if (moment.target != null) {
                    activeTarget = moment.target
                }

                when (action) {
                    "SHOW_OBJECT" -> {
                        val objId = moment.target ?: "tutorial_object"
                        interactionManager.registerObject(objId, GameAction.OBJECT_BLINK)
                        interactionManager.makeAvailable(objId)
                        waitingForBlink = false
                        delay(1000L)
                        advanceMoment()
                    }

                    "OBJECT_LOOK", "CLOCK_LOOK" -> {
                        val objId = moment.target ?: if (action == "CLOCK_LOOK") "clock" else "tutorial_object"
                        val gameAction = if (action == "CLOCK_LOOK") GameAction.CLOCK_LOOK else GameAction.OBJECT_LOOK
                        interactionManager.registerObject(objId, gameAction)
                        interactionManager.makeAvailable(objId)
                        waitingForBlink = true
                    }

                    "OBJECT_BLINK", "CLOCK_BLINK", "CAMERA_BLINK" -> {
                        val objId = moment.target ?: if (action == "CLOCK_BLINK") "clock" else "tutorial_object"
                        val gameAction = when (action) {
                            "CLOCK_BLINK" -> GameAction.CLOCK_BLINK
                            "OBJECT_BLINK" -> GameAction.OBJECT_BLINK
                            else -> GameAction.NONE
                        }

                        if (gameAction != GameAction.NONE) {
                            interactionManager.registerObject(objId, gameAction)
                            interactionManager.makeAvailable(objId)
                        }
                        waitingForBlink = true
                    }

                    "PAUSE" -> {
                        waitingForBlink = false
                        delay(1800L)
                        advanceMoment()
                    }

                    "FADE_TO_BLACK" -> {
                        waitingForBlink = false
                        delay(1200L)
                        advanceMoment()
                    }

                    "END_SCENE" -> {
                        waitingForBlink = false
                        delay(600L)
                        moveToNextScene()
                    }

                    else -> {
                        waitingForBlink = false
                        delay(1200L)
                        advanceMoment()
                    }
                }
            }

            "prompt" -> {
                val objId = moment.target ?: "tutorial_object"
                activeTarget = objId
                interactionManager.registerObject(objId, GameAction.OBJECT_BLINK)
                interactionManager.makeAvailable(objId)
                waitingForBlink = true
            }

            else -> {
                advanceMoment()
            }
        }
    }

    // interaction state
    val trackedObjectId = activeTarget ?: "tutorial_object"
    val interactionState = interactionManager.getState(trackedObjectId)
    val selectedObjectId = interactionManager.selectedObjectId

    // compute bounding box around the interactable object's on-screen center
    val objectBounds: Rect? = remember(objectScreenCenter) {
        objectScreenCenter?.let { center ->
            val half = eyeSizePx * 0.9f
            Rect(
                left = center.x - half,
                top = center.y - half,
                right = center.x + half,
                bottom = center.y + half
            )
        }
    }

    // clock state
    val clockState = remember(activeAction, activeTarget, selectedObjectId, interactionManager.hoveredObjectId) {
        when {
            selectedObjectId == "clock" -> InteractionState.SELECTED
            interactionManager.hoveredObjectId == "clock" || (activeTarget == "clock" && activeAction == "CLOCK_LOOK") ->
                InteractionState.HOVERED
            activeTarget == "clock" -> InteractionState.AVAILABLE
            else -> InteractionState.HIDDEN
        }
    }

    // finishes selection after blinking and advances moment
    LaunchedEffect(selectedObjectId) {
        val selectedId = selectedObjectId

        if (selectedId != null) {
            if (selectedId == "clock") {
                val nextIdx = (sceneManager.currentSceneIndex + 1)
                    .coerceAtMost((sceneManager.scenes.size - 1).coerceAtLeast(0))
                onSaveProgress(toSavedSceneNumber(nextIdx), false)
            }
            delay(1000L)
            interactionManager.finishSelection(selectedId)
            advanceMoment()
        }
    }

    // Subtitles
    val subtitle = when (currentMoment?.type) {
        "dialogue" -> {
            val speaker = currentMoment.speaker
            val text = currentMoment.text.orEmpty()
            if (!speaker.isNullOrBlank()) "$speaker: $text" else text
        }
        "prompt" -> currentMoment.text.orEmpty()
        else -> ""
    }

    // game screen
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GameColor.FadeBlack)
            .onGloballyPositioned { coords ->
                screenSize = coords.size
            }
            .pointerInput(
                sensitivity,
                configurationsOpen,
                selectedObjectId,
                objectBounds,
                clockBounds,
                trackedObjectId,
                sceneManager.currentSceneIndex,
                sceneManager.currentMomentIndex
            ) {
                detectDragGestures(
                    onDragStart = { position ->
                        if (!configurationsOpen) {
                            val clamped = clampPointer(position)
                            pointerPosition = clamped

                            if (selectedObjectId == null) {
                                val targetRect = if (trackedObjectId == "clock") clockBounds else objectBounds
                                if (targetRect?.contains(clamped) == true) {
                                    interactionManager.updateHoveredObject(trackedObjectId)
                                }
                            }
                        }
                    },

                    onDrag = { change, dragAmount ->
                        if (!configurationsOpen) {
                            change.consume()

                            cameraController.moveCamera(
                                deltaX = dragAmount.x * sensitivityMultiplier,
                                deltaY = dragAmount.y * sensitivityMultiplier,
                                sensitivity = sensitivity
                            )

                            // pointer tracks where you're looking/pointing
                            val nextLookPos = clampPointer(
                                Offset(
                                    x = pointerPosition.x + dragAmount.x * sensitivityMultiplier,
                                    y = pointerPosition.y + dragAmount.y * sensitivityMultiplier
                                )
                            )
                            pointerPosition = nextLookPos

                            if (selectedObjectId == null) {
                                val targetRect = if (trackedObjectId == "clock") clockBounds else objectBounds
                                if (targetRect?.contains(nextLookPos) == true) {
                                    interactionManager.updateHoveredObject(trackedObjectId)
                                }
                            }
                        }
                    },

                    onDragEnd = {},

                    onDragCancel = {}
                )
            }
    ) {
        // environment layer (first person sketch canvas)
        Box(modifier = Modifier.fillMaxSize()) {
            StorySceneCanvas(
                sceneId = currentScene?.id ?: "tutorial",
                currentAction = activeAction,
                activeTarget = activeTarget,
                objectState = interactionState,
                clockState = clockState,
                lookOffset = Offset(cameraController.offsetX, cameraController.offsetY),
                onClockBoundsChanged = { bounds -> clockBounds = bounds },
                onObjectScreenCenter = { center -> objectScreenCenter = center },
                modifier = Modifier.fillMaxSize()
            )

            // eye sits directly on the interactable object (not centered on screen)
            val eyeAnchor: Offset? = when {
                trackedObjectId == "clock" && clockState != InteractionState.HIDDEN -> clockBounds?.center
                trackedObjectId != "clock" && interactionState != InteractionState.HIDDEN -> objectScreenCenter
                else -> null
            }

            val currentEyeState: InteractionState? = when {
                trackedObjectId == "clock" && clockState != InteractionState.HIDDEN -> clockState
                trackedObjectId != "clock" && interactionState != InteractionState.HIDDEN -> interactionState
                else -> null
            }

            if (eyeAnchor != null && currentEyeState != null) {
                val eyeDrawableRes = when (currentEyeState) {
                    InteractionState.SELECTED -> R.drawable.eye_selected
                    InteractionState.HOVERED -> R.drawable.eye_hover
                    InteractionState.AVAILABLE, InteractionState.HIDDEN -> R.drawable.eye_available
                }

                Image(
                    painter = painterResource(id = eyeDrawableRes),
                    contentDescription = "Interactive object eye",
                    modifier = Modifier
                        .offset(
                            x = with(density) { (eyeAnchor.x - eyeSizePx / 2f).toDp() },
                            y = with(density) { (eyeAnchor.y - eyeSizePx / 2f).toDp() }
                        )
                        .size(eyeSizeDp)
                )
            }
        }

        // game pointer indicates where the user is looking
        if (!configurationsOpen) {
            val clampedPosition = clampPointer(pointerPosition)
            GamePointer(
                modifier = Modifier
                    .offset(
                        x = with(density) { clampedPosition.x.toDp() },
                        y = with(density) { clampedPosition.y.toDp() }
                    )
                    .zIndex(5f),
                isHovering = interactionState == InteractionState.HOVERED ||
                        clockState == InteractionState.HOVERED
            )
        }

        // subtitle layer
        if (subtitlesEnabled && subtitle.isNotEmpty()) {
            Text(
                text = subtitle,
                fontSize = fontSize.sp,
                color = GameColor.SubtitleTextWhite,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 32.dp)
                    .background(
                        color = GameColor.HudBackdropDark.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .zIndex(2f)
            )
        }

        // Config button
        Box(modifier = Modifier.align(Alignment.TopEnd).padding(20.dp).zIndex(3f)) {
            ConfigButton(onClick = onOpenConfigurations)
        }

        // Blink detection
        if (cameraEnabled && !configurationsOpen) {
            CameraPreview(
                modifier = Modifier.size(1.dp).alpha(0f),
                onFacePosition = { _, _ -> },
                onBlinkDetected = {
                    if (!configurationsOpen) {
                        if (interactionManager.hoveredObjectId != null) {
                            interactionManager.onBlink()
                        } else if (trackedObjectId == "clock" && waitingForBlink) {
                            interactionManager.registerObject("clock", GameAction.CLOCK_BLINK)
                            interactionManager.makeAvailable("clock")
                            interactionManager.updateHoveredObject("clock")
                            interactionManager.onBlink()
                        } else if (waitingForBlink && trackedObjectId != "clock") {
                            advanceMoment()
                        }
                    }
                }
            )
        }
    }
}