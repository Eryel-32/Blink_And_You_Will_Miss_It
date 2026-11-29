package game

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
// Defines what can happen in the story
sealed interface StoryEvent {

    // dialogue spoken by a character
    @Serializable
    @SerialName("dialogue")
    data class Dialogue(
        val character: String,
        val text: String,
        val action: GameAction = GameAction.NONE,
        val audio: String? = null,
        val fallbackDuration: Long = 3000L
    ) : StoryEvent

    // Narration
    @Serializable
    @SerialName("narration")
    data class Narration(
        val text: String
    ) : StoryEvent

    // Changes background
    @Serializable
    @SerialName("background")
    data class Background(val image: String) : StoryEvent

    // makes a character appear or disappear
    @Serializable
    @SerialName("character")
    data class Character(
        val name: String,
        val visible: Boolean = true,
        val position: String? = null
    ) : StoryEvent

    // Plays a character or environmental animation
    @Serializable
    @SerialName("animation")
    data class Animation(
        val target: String,
        val animation: String,
        val duration: Long = 1000L
    ) : StoryEvent

    // screen transitions and fades
    @Serializable
    @SerialName("fade")
    data class Fade(
        val effect: String,
        val duration: Long = 1000L
    ) : StoryEvent

    // sound effect
    // will add sounds next implemntation
    @Serializable
    @SerialName("sound")
    data class Sound(val file: String) : StoryEvent

    // plays or changes background music
    // no audio yet (will add for the next implementation)
    @Serializable
    @SerialName("music")
    data class Music(
        val file: String?,
        val loop: Boolean = true
    ) : StoryEvent

    // Waits for a specified amount of time
    @Serializable
    @SerialName("wait")
    data class Wait(val duration: Long) : StoryEvent

    // makes object available for interaction
    @Serializable
    @SerialName("interaction")
    data class Interaction(
        val objectId: String,
        val requiredAction: GameAction,
        val description: String? = null
    ) : StoryEvent

    // enables or disables player controls
    @Serializable
    @SerialName("player_control")
    data class PlayerControl(
        val enabled: Boolean,
        val mode: String? = null
    ) : StoryEvent

    // moves the story to another scene
    @Serializable
    @SerialName("transition")
    data class Transition(
        val nextScene: String
    ) : StoryEvent
}