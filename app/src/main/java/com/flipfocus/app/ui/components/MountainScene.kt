package com.flipfocus.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.flipfocus.app.ui.theme.*
import kotlin.math.sin

const val SCENE_W = 300f
const val SCENE_H = 620f

private val FAR = listOf(
    0f to 250f, 18f to 236f, 34f to 242f, 52f to 222f, 66f to 230f, 84f to 210f,
    100f to 218f, 118f to 204f, 136f to 214f, 150f to 200f, 168f to 212f, 186f to 198f,
    204f to 208f, 222f to 194f, 240f to 206f, 258f to 196f, 276f to 210f, 300f to 202f,
    300f to SCENE_H, 0f to SCENE_H
)

private val MID = listOf(
    0f to 286f, 24f to 262f, 40f to 270f, 62f to 240f, 78f to 250f, 96f to 226f,
    112f to 236f, 124f to 228f, 140f to 246f, 160f to 256f, 176f to 238f, 194f to 214f,
    206f to 222f, 220f to 206f, 236f to 226f, 252f to 240f, 270f to 232f, 300f to 250f,
    300f to SCENE_H, 0f to SCENE_H
)

private val MAIN = listOf(
    0f to 350f, 30f to 320f, 52f to 330f, 80f to 296f, 100f to 304f, 126f to 262f,
    142f to 270f, 164f to 214f, 176f to 226f, 190f to 176f, 200f to 190f, 212f to 182f,
    226f to 214f, 244f to 232f, 262f to 262f, 280f to 276f, 300f to 290f,
    300f to SCENE_H, 0f to SCENE_H
)

private val MAIN_SHADOW = listOf(
    190f to 176f, 200f to 190f, 212f to 182f, 226f to 214f, 244f to 232f,
    262f to 262f, 236f to 300f, 206f to 256f
)

private val MAIN_SNOW = listOf(
    190f to 176f, 178f to 200f, 187f to 195f, 192f to 207f, 199f to 197f,
    205f to 201f, 212f to 182f, 200f to 190f
)

@Composable
fun MountainScene(modifier: Modifier = Modifier, dim: Float = 0f) {
    Canvas(modifier) {
        val sx = size.width / SCENE_W
        val sy = size.height / SCENE_H

        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(SkyTop, SkyHorizon),
                startY = 0f,
                endY = 280f * sy
            ),
            size = Size(size.width, 280f * sy)
        )

        val moonCenter = Offset(82f * sx, 214f * sy)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Moon.copy(alpha = 0.22f), Color.Transparent),
                center = moonCenter,
                radius = 80f * sx
            ),
            radius = 80f * sx,
            center = moonCenter
        )
        drawCircle(Moon.copy(alpha = 0.95f), radius = 26f * sx, center = moonCenter)

        drawPoly(FAR, RidgeFar, sx, sy)
        drawPoly(MID, RidgeMid, sx, sy)
        drawPoly(listOf(96f to 226f, 90f to 235f, 96f to 232f, 100f to 237f, 103f to 231f), SnowCap, sx, sy)
        drawPoly(listOf(220f to 206f, 212f to 216f, 219f to 213f, 224f to 219f, 228f to 213f), SnowCap, sx, sy)
        drawMist(248f, 24f, 0.18f, sy)

        drawPoly(MAIN, RidgeMain, sx, sy)
        drawPoly(MAIN_SHADOW, RidgeShadow, sx, sy)
        drawPoly(listOf(126f to 262f, 142f to 270f, 150f to 300f, 132f to 292f), RidgeShadow, sx, sy)
        drawPoly(MAIN_SNOW, SnowCap, sx, sy)
        drawPoly(listOf(164f to 214f, 158f to 226f, 164f to 223f, 168f to 229f, 172f to 222f), SnowCap, sx, sy)
        drawMist(318f, 20f, 0.14f, sy)

        val near = Path().apply {
            moveTo(0f, 400f * sy)
            cubicTo(30f * sx, 386f * sy, 55f * sx, 392f * sy, 80f * sx, 382f * sy)
            cubicTo(110f * sx, 370f * sy, 140f * sx, 378f * sy, 170f * sx, 364f * sy)
            cubicTo(200f * sx, 352f * sy, 230f * sx, 366f * sy, 260f * sx, 354f * sy)
            cubicTo(280f * sx, 348f * sy, 292f * sx, 352f * sy, size.width, 350f * sy)
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }
        drawPath(near, RidgeNear)

        var x = 0f
        var k = 0
        while (x < 310f) {
            val h = 18f + ((k * 37) % 29)
            val base = 414f + sin(x / 40f) * 4f
            val tree = Path().apply {
                moveTo((x - h * 0.28f) * sx, base * sy)
                lineTo(x * sx, (base - h) * sy)
                lineTo((x + h * 0.28f) * sx, base * sy)
                close()
            }
            drawPath(tree, Pine)
            x += 6f + ((k * 13) % 7)
            k++
        }
        drawRect(Ground, topLeft = Offset(0f, 410f * sy), size = Size(size.width, size.height))

        if (dim > 0f) drawRect(Color(0xFF0E1822).copy(alpha = dim))
    }
}

private fun DrawScope.drawPoly(points: List<Pair<Float, Float>>, color: Color, sx: Float, sy: Float) {
    val path = Path().apply {
        points.forEachIndexed { i, (x, y) ->
            if (i == 0) moveTo(x * sx, y * sy) else lineTo(x * sx, y * sy)
        }
        close()
    }
    drawPath(path, color)
}

private fun DrawScope.drawMist(y: Float, height: Float, alpha: Float, sy: Float) {
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color.Transparent, Color.White.copy(alpha = alpha), Color.Transparent),
            startY = y * sy,
            endY = (y + height) * sy
        ),
        topLeft = Offset(0f, y * sy),
        size = Size(size.width, height * sy)
    )
}