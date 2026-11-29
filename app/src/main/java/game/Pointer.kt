package game

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// pointer
@Composable
fun GamePointer(
    modifier: Modifier = Modifier,
    isHovering: Boolean = false
) {
    Box(modifier = modifier.size(12.dp).background(color = if (isHovering) Color.Gray else Color.DarkGray, shape = CircleShape))
}

class Pointer {
}