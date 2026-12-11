package game

import android.content.Context
import kotlinx.serialization.json.Json
import kotlinx.serialization.Serializable

// represnts a moment ib the scene
@Serializable
data class StoryMoment(
    val type: String,
    val speaker: String? = null,
    val text: String? = null,
    val action: String? = null,
    val target: String? = null
)

// one scen entry in story.json
@Serializable
data class StoryScene(
    val id: String,
    val title: String,
    val ageLabel: String? = null,
    val steps: List<StoryMoment>
)

// holds the scenes
@Serializable
private data class StoryRoot(
    val scenes: List<StoryScene>
)

// loads json story files form the assets folder and
// converst it to akotlin object for the game to process
// using StoryEvent
class StoryLoader(
    private val context: Context
) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = false
        classDiscriminator = "type"
    }

    // reads teh json file and returns the list of scenes
    fun loadScenes(fileName: String = "story.json"): List<StoryScene> {
        val jsonString = context.assets.open(fileName).bufferedReader().use { it.readText() }
        return json.decodeFromString<StoryRoot>(jsonString).scenes
    }
}