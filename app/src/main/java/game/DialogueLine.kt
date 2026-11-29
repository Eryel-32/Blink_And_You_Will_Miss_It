package game

import androidx.annotation.RawRes
import kotlin.time.Duration

data class DialogueLine (
    val text: String,
    val action: GameAction = GameAction.NONE,

    @RawRes
    val audio: Int? = null,
    val fallbackDuration: Long = 3000L
)