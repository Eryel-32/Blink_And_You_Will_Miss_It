package ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val GameColorScheme = lightColorScheme(
    primary = GameColor.ButtonPrimaryBg,
    onPrimary = GameColor.ButtonPrimaryText,
    secondary = GameColor.SlopeShadowBlue,
    onSecondary = GameColor.SnowWhite,
    secondaryContainer = GameColor.ButtonSecondaryBg,
    onSecondaryContainer = GameColor.ButtonSecondaryText,
    background = GameColor.Paper,
    onBackground = GameColor.ButtonPrimaryBg,
    surface = GameColor.Paper,
    onSurface = GameColor.ButtonPrimaryBg,
    surfaceVariant = GameColor.HospitalWall,
    onSurfaceVariant = GameColor.HospitalTrim,
    tertiary = GameColor.MedalGold,
    onTertiary = GameColor.ButtonPrimaryBg
)

@Composable
fun BlinkAndYouWillMissItTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = GameColorScheme,
        content = content
    )
}