package game

import kotlinx.serialization.Serializable

@Serializable
enum class GameAction {
    NONE,
    EXPLORE,
    OBJECT_LOOK,
    OBJECT_BLINK,
    CLOCK_LOOK,
    CLOCK_BLINK
}