package game

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import ui.GameColor
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun StorySceneCanvas(
    sceneId: String,
    currentAction: String?,
    activeTarget: String?,
    objectState: InteractionState,
    clockState: InteractionState,
    lookOffset: Offset,
    onClockBoundsChanged: (Rect?) -> Unit = {},
    onObjectScreenCenter: (Offset?) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val outlineColor = GameColor.ButtonPrimaryBg
    val strokeWidth = 3.dp.value

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val panX = lookOffset.x.coerceIn(-220f, 220f)
        val panY = lookOffset.y.coerceIn(-120f, 120f)

        val isTutorial = sceneId.contains("tutorial", ignoreCase = true)
        val isSlopeOrClockScene = !isTutorial && (
                sceneId.contains("ski", ignoreCase = true) ||
                        sceneId.contains("slope", ignoreCase = true) ||
                        sceneId.contains("clock", ignoreCase = true) ||
                        sceneId.contains("shack", ignoreCase = true) ||
                        activeTarget == "clock"
                )

        if (isSlopeOrClockScene) {
            onObjectScreenCenter(null)
            drawSkiSlopeWithShackAndClock(
                w = w,
                h = h,
                panX = panX,
                panY = panY,
                clockState = clockState,
                outlineColor = outlineColor,
                strokeWidth = strokeWidth,
                onClockBoundsChanged = onClockBoundsChanged
            )
        } else {
            onClockBoundsChanged(null)
            drawLivingRoom(
                w = w,
                h = h,
                panX = panX,
                panY = panY,
                objectState = objectState,
                outlineColor = outlineColor,
                strokeWidth = strokeWidth,
                onObjectScreenCenter = onObjectScreenCenter
            )
        }
    }
}

private fun DrawScope.drawLivingRoom(
    w: Float,
    h: Float,
    panX: Float,
    panY: Float,
    objectState: InteractionState,
    outlineColor: Color,
    strokeWidth: Float,
    onObjectScreenCenter: (Offset?) -> Unit
) {
    // base paper background
    drawRect(color = GameColor.Paper, size = size)

    val floorTop = h * 0.64f + panY * 0.4f

    // back wall
    drawRect(
        color = GameColor.HospitalWall,
        topLeft = Offset(0f, 0f),
        size = Size(w, floorTop)
    )

    // wooden floor
    drawRect(
        color = GameColor.BedroomWood,
        topLeft = Offset(0f, floorTop),
        size = Size(w, h - floorTop)
    )
    drawLine(
        color = outlineColor,
        start = Offset(0f, floorTop),
        end = Offset(w, floorTop),
        strokeWidth = strokeWidth
    )

    // window on the left-center wall
    val winLeft = w * 0.11f + panX * 0.65f
    val winTop = h * 0.14f + panY * 0.45f
    val winW = w * 0.25f
    val winH = h * 0.24f
    drawRoundRect(
        color = GameColor.AlpineSky,
        topLeft = Offset(winLeft, winTop),
        size = Size(winW, winH),
        cornerRadius = CornerRadius(12f, 12f)
    )
    drawRoundRect(
        color = outlineColor,
        topLeft = Offset(winLeft, winTop),
        size = Size(winW, winH),
        cornerRadius = CornerRadius(12f, 12f),
        style = Stroke(width = strokeWidth)
    )
    drawLine(
        color = outlineColor,
        start = Offset(winLeft + winW / 2f, winTop),
        end = Offset(winLeft + winW / 2f, winTop + winH),
        strokeWidth = strokeWidth * 0.7f
    )
    drawLine(
        color = outlineColor,
        start = Offset(winLeft, winTop + winH / 2f),
        end = Offset(winLeft + winW, winTop + winH / 2f),
        strokeWidth = strokeWidth * 0.7f
    )

    // framed picture hanging on the wall to the right of the window
    val artLeft = w * 0.44f + panX * 0.65f
    val artTop = h * 0.16f + panY * 0.45f
    val artW = w * 0.19f
    val artH = h * 0.16f
    drawRect(
        color = GameColor.SnowWhite,
        topLeft = Offset(artLeft, artTop),
        size = Size(artW, artH)
    )
    // little hill & sun sketch inside the wall frame
    drawCircle(
        color = GameColor.SunGold,
        radius = artH * 0.18f,
        center = Offset(artLeft + artW * 0.72f, artTop + artH * 0.34f)
    )
    drawLine(
        color = GameColor.PineGreen,
        start = Offset(artLeft + 8f, artTop + artH - 10f),
        end = Offset(artLeft + artW - 8f, artTop + artH * 0.55f),
        strokeWidth = strokeWidth * 0.8f
    )
    drawRect(
        color = outlineColor,
        topLeft = Offset(artLeft, artTop),
        size = Size(artW, artH),
        style = Stroke(width = strokeWidth)
    )

    // living room rug
    val rugLeft = w * 0.20f + panX * 0.5f
    val rugTop = floorTop + h * 0.04f
    val rugW = w * 0.60f
    val rugH = h * 0.22f
    drawRoundRect(
        color = GameColor.CrayonCoral.copy(alpha = 0.82f),
        topLeft = Offset(rugLeft, rugTop),
        size = Size(rugW, rugH),
        cornerRadius = CornerRadius(24f, 24f)
    )
    drawRoundRect(
        color = outlineColor,
        topLeft = Offset(rugLeft, rugTop),
        size = Size(rugW, rugH),
        cornerRadius = CornerRadius(24f, 24f),
        style = Stroke(width = strokeWidth)
    )

    // floor lamp standing to the left of the sofa
    val lampX = w * 0.44f + panX * 0.72f
    val lampBaseY = floorTop + h * 0.01f
    val shadeTop = h * 0.33f + panY * 0.48f
    drawLine(
        color = outlineColor,
        start = Offset(lampX, lampBaseY),
        end = Offset(lampX, shadeTop + 34f),
        strokeWidth = strokeWidth * 1.1f
    )
    drawLine(
        color = outlineColor,
        start = Offset(lampX - 24f, lampBaseY),
        end = Offset(lampX + 24f, lampBaseY),
        strokeWidth = strokeWidth * 1.1f
    )
    val shadePath = Path().apply {
        moveTo(lampX - 22f, shadeTop)
        lineTo(lampX + 22f, shadeTop)
        lineTo(lampX + 34f, shadeTop + 36f)
        lineTo(lampX - 34f, shadeTop + 36f)
        close()
    }
    drawPath(path = shadePath, color = GameColor.SunGold)
    drawPath(path = shadePath, color = outlineColor, style = Stroke(width = strokeWidth))

    // sofa
    val sofaLeft = w * 0.50f + panX * 0.78f
    val sofaTop = floorTop - h * 0.13f
    val sofaW = w * 0.40f
    val sofaH = h * 0.19f
    val armW = sofaW * 0.13f
    val backH = sofaH * 0.46f

    // back frame
    drawRoundRect(
        color = GameColor.SlopeShadowBlue,
        topLeft = Offset(sofaLeft + armW * 0.5f, sofaTop),
        size = Size(sofaW - armW, backH),
        cornerRadius = CornerRadius(14f, 14f)
    )
    drawRoundRect(
        color = outlineColor,
        topLeft = Offset(sofaLeft + armW * 0.5f, sofaTop),
        size = Size(sofaW - armW, backH),
        cornerRadius = CornerRadius(14f, 14f),
        style = Stroke(width = strokeWidth)
    )

    // two backrest cushions
    val innerW = sofaW - armW * 2f
    val cushionW = innerW / 2f
    for (i in 0..1) {
        val cLeft = sofaLeft + armW + i * cushionW
        drawRoundRect(
            color = GameColor.SlopeShadowBlue.copy(alpha = 0.92f),
            topLeft = Offset(cLeft + 3f, sofaTop + 6f),
            size = Size(cushionW - 6f, backH - 10f),
            cornerRadius = CornerRadius(10f, 10f)
        )
        drawRoundRect(
            color = outlineColor,
            topLeft = Offset(cLeft + 3f, sofaTop + 6f),
            size = Size(cushionW - 6f, backH - 10f),
            cornerRadius = CornerRadius(10f, 10f),
            style = Stroke(width = strokeWidth * 0.85f)
        )
    }

    // two seat cushions
    val seatTop = sofaTop + backH - 4f
    val seatH = sofaH - backH + 4f
    for (i in 0..1) {
        val sLeft = sofaLeft + armW + i * cushionW
        val seatColor = when (objectState) {
            InteractionState.SELECTED -> GameColor.SunGold
            InteractionState.HOVERED -> GameColor.SunGold.copy(alpha = 0.85f)
            else -> GameColor.SlopeShadowBlue
        }
        drawRoundRect(
            color = seatColor,
            topLeft = Offset(sLeft + 2f, seatTop),
            size = Size(cushionW - 4f, seatH),
            cornerRadius = CornerRadius(10f, 10f)
        )
        drawRoundRect(
            color = outlineColor,
            topLeft = Offset(sLeft + 2f, seatTop),
            size = Size(cushionW - 4f, seatH),
            cornerRadius = CornerRadius(10f, 10f),
            style = Stroke(width = strokeWidth * 0.9f)
        )
    }

    // pillow resting on the left side of the sofa
    val pillowLeft = sofaLeft + armW + 10f
    val pillowTop = sofaTop + backH * 0.25f
    drawRoundRect(
        color = GameColor.BannerRose,
        topLeft = Offset(pillowLeft, pillowTop),
        size = Size(cushionW * 0.42f, backH * 0.65f),
        cornerRadius = CornerRadius(10f, 10f)
    )
    drawRoundRect(
        color = outlineColor,
        topLeft = Offset(pillowLeft, pillowTop),
        size = Size(cushionW * 0.42f, backH * 0.65f),
        cornerRadius = CornerRadius(10f, 10f),
        style = Stroke(width = strokeWidth * 0.85f)
    )

    // left and right armrests
    drawRoundRect(
        color = GameColor.SlopeShadowBlue,
        topLeft = Offset(sofaLeft, sofaTop + backH * 0.25f),
        size = Size(armW, sofaH - backH * 0.25f),
        cornerRadius = CornerRadius(12f, 12f)
    )
    drawRoundRect(
        color = outlineColor,
        topLeft = Offset(sofaLeft, sofaTop + backH * 0.25f),
        size = Size(armW, sofaH - backH * 0.25f),
        cornerRadius = CornerRadius(12f, 12f),
        style = Stroke(width = strokeWidth)
    )
    drawRoundRect(
        color = GameColor.SlopeShadowBlue,
        topLeft = Offset(sofaLeft + sofaW - armW, sofaTop + backH * 0.25f),
        size = Size(armW, sofaH - backH * 0.25f),
        cornerRadius = CornerRadius(12f, 12f)
    )
    drawRoundRect(
        color = outlineColor,
        topLeft = Offset(sofaLeft + sofaW - armW, sofaTop + backH * 0.25f),
        size = Size(armW, sofaH - backH * 0.25f),
        cornerRadius = CornerRadius(12f, 12f),
        style = Stroke(width = strokeWidth)
    )

    // coffee table in front of the sofa
    val tableLeft = w * 0.28f + panX * 0.65f
    val tableTop = floorTop + h * 0.08f
    val tableW = w * 0.34f
    val tableH = h * 0.09f
    drawRoundRect(
        color = GameColor.Podium,
        topLeft = Offset(tableLeft, tableTop),
        size = Size(tableW, tableH),
        cornerRadius = CornerRadius(10f, 10f)
    )
    drawRoundRect(
        color = outlineColor,
        topLeft = Offset(tableLeft, tableTop),
        size = Size(tableW, tableH),
        cornerRadius = CornerRadius(10f, 10f),
        style = Stroke(width = strokeWidth)
    )
    // table legs
    val legBottom = tableTop + tableH + 28f
    drawLine(
        color = outlineColor,
        start = Offset(tableLeft + 18f, tableTop + tableH),
        end = Offset(tableLeft + 18f, legBottom),
        strokeWidth = strokeWidth
    )
    drawLine(
        color = outlineColor,
        start = Offset(tableLeft + tableW - 18f, tableTop + tableH),
        end = Offset(tableLeft + tableW - 18f, legBottom),
        strokeWidth = strokeWidth
    )

    // little mug on the coffee table
    val mugCenter = Offset(tableLeft + tableW * 0.68f, tableTop + tableH * 0.45f)
    drawCircle(color = GameColor.SnowWhite, radius = 14f, center = mugCenter)
    drawCircle(
        color = outlineColor,
        radius = 14f,
        center = mugCenter,
        style = Stroke(width = strokeWidth * 0.8f)
    )

    onObjectScreenCenter(mugCenter)
}

private fun DrawScope.drawSkiSlopeWithShackAndClock(
    w: Float,
    h: Float,
    panX: Float,
    panY: Float,
    clockState: InteractionState,
    outlineColor: Color,
    strokeWidth: Float,
    onClockBoundsChanged: (Rect?) -> Unit
) {
    // alpine sky
    drawRect(color = GameColor.AlpineSky, size = size)

    // sun
    val sunCenter = Offset(w * 0.16f + panX * 0.25f, h * 0.15f + panY * 0.25f)
    drawCircle(color = GameColor.SunGold, radius = 44f, center = sunCenter)
    drawCircle(
        color = GameColor.SunOutline,
        radius = 44f,
        center = sunCenter,
        style = Stroke(width = strokeWidth * 0.8f)
    )

    // sloping snow hill
    val slopePath = Path().apply {
        moveTo(0f, h * 0.56f + panY * 0.35f)
        quadraticTo(
            w * 0.5f,
            h * 0.42f + panY * 0.35f,
            w,
            h * 0.68f + panY * 0.35f
        )
        lineTo(w, h)
        lineTo(0f, h)
        close()
    }
    drawPath(path = slopePath, color = GameColor.SnowWhite)
    drawPath(path = slopePath, color = outlineColor, style = Stroke(width = strokeWidth))

    // pine trees along the slope
    val treePositions = listOf(
        Offset(w * 0.12f + panX * 0.55f, h * 0.55f + panY * 0.35f),
        Offset(w * 0.24f + panX * 0.55f, h * 0.51f + panY * 0.35f),
        Offset(w * 0.82f + panX * 0.55f, h * 0.62f + panY * 0.35f),
        Offset(w * 0.91f + panX * 0.55f, h * 0.66f + panY * 0.35f)
    )
    treePositions.forEach { base ->
        val treeW = 56f
        val treeH = 95f
        val canopy = Path().apply {
            moveTo(base.x, base.y - treeH)
            lineTo(base.x - treeW / 2f, base.y)
            lineTo(base.x + treeW / 2f, base.y)
            close()
        }
        drawPath(path = canopy, color = GameColor.PineGreen)
        drawPath(path = canopy, color = outlineColor, style = Stroke(width = strokeWidth * 0.8f))
    }

    // wooden slope restaurant
    val shackLeft = w * 0.34f + panX * 0.8f
    val shackTop = h * 0.34f + panY * 0.5f
    val shackW = w * 0.38f
    val shackH = h * 0.28f

    drawRect(
        color = GameColor.BedroomWood,
        topLeft = Offset(shackLeft, shackTop),
        size = Size(shackW, shackH)
    )
    drawRect(
        color = outlineColor,
        topLeft = Offset(shackLeft, shackTop),
        size = Size(shackW, shackH),
        style = Stroke(width = strokeWidth)
    )

    val roofPath = Path().apply {
        moveTo(shackLeft - 24f, shackTop)
        lineTo(shackLeft + shackW / 2f, shackTop - 68f)
        lineTo(shackLeft + shackW + 24f, shackTop)
        close()
    }
    drawPath(path = roofPath, color = GameColor.SlopeShadowBlue)
    drawPath(path = roofPath, color = outlineColor, style = Stroke(width = strokeWidth))

    // door and lit window on the restaurant shack
    val doorW = shackW * 0.22f
    val doorH = shackH * 0.52f
    drawRect(
        color = GameColor.Podium,
        topLeft = Offset(shackLeft + shackW * 0.14f, shackTop + shackH - doorH),
        size = Size(doorW, doorH)
    )
    drawRect(
        color = GameColor.SunGold,
        topLeft = Offset(shackLeft + shackW * 0.64f, shackTop + shackH * 0.48f),
        size = Size(shackW * 0.22f, shackH * 0.26f)
    )

    // big wall clock mounted on the wooden restaurant shack
    val clockCenter = Offset(shackLeft + shackW * 0.5f, shackTop + shackH * 0.28f)
    val clockRadius = 38f
    val faceFill = when (clockState) {
        InteractionState.SELECTED -> GameColor.SunGold
        InteractionState.HOVERED -> GameColor.BannerRose
        else -> GameColor.SnowWhite
    }

    drawCircle(color = faceFill, radius = clockRadius, center = clockCenter)
    drawCircle(
        color = outlineColor,
        radius = clockRadius,
        center = clockCenter,
        style = Stroke(width = strokeWidth)
    )

    val hourRad = (-60.0 * PI / 180.0)
    val minRad = (30.0 * PI / 180.0)
    drawLine(
        color = outlineColor,
        start = clockCenter,
        end = Offset(
            clockCenter.x + (cos(hourRad) * clockRadius * 0.5f).toFloat(),
            clockCenter.y + (sin(hourRad) * clockRadius * 0.5f).toFloat()
        ),
        strokeWidth = strokeWidth
    )
    drawLine(
        color = outlineColor,
        start = clockCenter,
        end = Offset(
            clockCenter.x + (cos(minRad) * clockRadius * 0.72f).toFloat(),
            clockCenter.y + (sin(minRad) * clockRadius * 0.72f).toFloat()
        ),
        strokeWidth = strokeWidth * 0.8f
    )
    drawCircle(color = outlineColor, radius = 4f, center = clockCenter)

    onClockBoundsChanged(
        Rect(
            left = clockCenter.x - clockRadius,
            top = clockCenter.y - clockRadius,
            right = clockCenter.x + clockRadius,
            bottom = clockCenter.y + clockRadius
        )
    )
}