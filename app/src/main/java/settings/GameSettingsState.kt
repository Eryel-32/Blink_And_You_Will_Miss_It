package settings

data class GameSettingsState(
    val sensitivity: Float = 50f,
    val musicVolume: Float = 70f,
    val soundVolume: Float = 70f,
    val cameraEnabled: Boolean = true,
    val fontSize: Float = 24f,
    val subtitlesEnabled: Boolean = true
)