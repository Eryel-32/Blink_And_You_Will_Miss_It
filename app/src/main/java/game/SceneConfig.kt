package game

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import screens.AudioSettingsScreen
import screens.CameraSettingsScreen
import screens.ConfigurationsScreen
import screens.SensitivityConfigurationScreen
import screens.TextSettingsScreen

@Composable
fun SceneConfiguration(
    content: @Composable (
        openConfigurations: () -> Unit,
        configurationsOpen: Boolean
    ) -> Unit
) {

    var currentConfigScreen by remember { mutableStateOf("none") }
    val configurationsOpen = currentConfigScreen != "none"

    Box(modifier = Modifier.fillMaxSize()) {
        // keeps game alive
        content({ currentConfigScreen = "configurations" }, configurationsOpen)

        // display config screen above the game
        if (configurationsOpen) {

            Surface(modifier = Modifier.fillMaxSize()) {

                when (currentConfigScreen) {
                    "configurations" -> ConfigurationsScreen(onCameraSettings = { currentConfigScreen = "camera" },
                        onSensitivitySettings = { currentConfigScreen = "sensitivity" },
                        onTextSettings = { currentConfigScreen = "text" },
                        onAudioSettings = { currentConfigScreen = "audio" },
                        onBack = { currentConfigScreen = "none" }
                    )

                    "camera" -> CameraSettingsScreen(onBack = { currentConfigScreen = "configurations" })
                    "sensitivity" -> SensitivityConfigurationScreen(onBack = { currentConfigScreen = "configurations" })
                    "text" -> TextSettingsScreen(onBack = { currentConfigScreen = "configurations" })
                    "audio" -> AudioSettingsScreen(onBack = { currentConfigScreen = "configurations" })
                }
            }
        }
    }
}

class SceneConfig {
}