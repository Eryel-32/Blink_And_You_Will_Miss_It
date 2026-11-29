package game

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

// manages loading, tracking and clearing scenes
class SceneManager(
    private val storyLoader: StoryLoader
) {
    var currentScene: String? by mutableStateOf(null)
        private set
    var currentEvents: List<StoryEvent> by mutableStateOf(emptyList())
        private set

    fun loadScene(fileName: String) {
        currentEvents = storyLoader.loadScene(fileName)
        currentScene = fileName
    }

    fun clearScene() {
        currentScene = null
        currentEvents = emptyList()
    }
}