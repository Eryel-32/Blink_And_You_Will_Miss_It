package game

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.griffith.blink_and_you_will_miss_it.R

//config button on the game
@Composable
fun ConfigButton(
    onClick: () -> Unit
) {
    Image(
        painter = painterResource(R.drawable.config),
        contentDescription = "Configurations",
        modifier = Modifier.size(42.dp).clickable(onClick = onClick)
    )
}

class ConfigButton {
}