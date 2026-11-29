package game

import android.content.Context
import kotlinx.serialization.json.Json

// loads json story files form the assets folder and converst it to akotlin object for the game to process using StoryEvent
class StoryLoader(
    private val context: Context
) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = false
        classDiscriminator = "type"
    }

    fun loadScene(fileName: String): List<StoryEvent> {
        val jsonString = context.assets.open(fileName).bufferedReader().use { it.readText() }

        return json.decodeFromString<List<StoryEvent>>(jsonString)
    }
}