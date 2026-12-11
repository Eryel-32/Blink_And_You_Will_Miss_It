package game

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

// manages loading, tracking and clearing scenes
class SceneManager(
    private val storyLoader: StoryLoader
) {
    // loads all scenes
    var scenes: List<StoryScene> by mutableStateOf(emptyList())
        private set

    // index of the current scene
    var currentSceneIndex: Int by mutableIntStateOf(0)
        private set

    // index of the current moment in the scene
    var currentMomentIndex: Int by mutableIntStateOf(0)
        private set

    // active objects in the scene
    val currentScene: StoryScene?
        get() = scenes.getOrNull(currentSceneIndex)

    // moments for the currently active scene
    val currentMoments: List<StoryMoment>
        get() = currentScene?.steps ?: emptyList()

    // active moment inside the scene
    val currentMoment: StoryMoment?
        get() = currentMoments.getOrNull(currentMomentIndex)

    // loads all scenes
    // starts at startSceneIndex
    fun loadStory(fileName: String = "story.json", startSceneIndex: Int = 0) {
        val loadedScenes = storyLoader.loadScenes(fileName)
        scenes = loadedScenes
        if (loadedScenes.isEmpty()) {
            currentSceneIndex = 0
            currentMomentIndex = 0
        }

        else {
            currentSceneIndex = startSceneIndex.coerceIn(0, loadedScenes.lastIndex)
            currentMomentIndex = 0
        }
    }

    // jumps to an specific scene index (for the save)
    fun goToScene(sceneIndex: Int) {
        if (sceneIndex in scenes.indices) {
            currentSceneIndex = sceneIndex
            currentMomentIndex = 0
        }
    }
    // moves to the next moment or returns true if the scene has alreadt finished
    fun advanceMoment(): Boolean {
        val moments = currentMoments
        return if (currentMomentIndex + 1 < moments.size) {
            currentMomentIndex++
            false
        }

        else {
            true
        }
    }

    // clears the scene
    fun clearScene() {
        scenes = emptyList()
        currentSceneIndex = 0
        currentMomentIndex = 0
    }
}