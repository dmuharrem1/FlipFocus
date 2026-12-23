package com.flipfocus.app.service

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PointF
import kotlin.math.hypot

object ClimbArt {

    private const val SCALE = 2f
    private const val W = 460
    private const val H = 200

    private val route = listOf(
        PointF(245f, 170f),
        PointF(272f, 158f),
        PointF(292f, 161f),
        PointF(315f, 140f),
        PointF(338f, 124f),
        PointF(330f, 108f),
        PointF(348f, 88f),
        PointF(360f, 61f)
    )

    fun render(progress: Float): Bitmap {
        val bitmap = Bitmap.createBitmap((W * SCALE).toInt(), (H * SCALE).toInt(), Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.scale(SCALE, SCALE)
        val fill = Paint(Paint.ANTI_ALIAS_FLAG)

        fill.color = 0xE6F6E3C5.toInt()
        canvas.drawCircle(410f, 16f, 13f, fill)

        fill.color = 0xFF3D5266.toInt()
        canvas.drawPath(
            polygon(180f, 200f, 250f, 130f, 290f, 155f, 360f, 60f, 430f, 140f, 460f, 125f, 460f, 200f),
            fill
        )

        fill.color = 0xFFF1F4F7.toInt()
        canvas.drawPath(polygon(360f, 60f, 342f, 85f, 352f, 82f, 360f, 90f, 368f, 81f, 378f, 86f), fill)

        fill.color = 0xFF22323F.toInt()
        canvas.drawPath(
            polygon(0f, 200f, 140f, 178f, 220f, 186f, 310f, 172f, 390f, 180f, 460f, 172f, 460f, 200f),
            fill
        )

        val (done, rest, climber) = split(progress.coerceIn(0f, 1f))
        val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        line.color = 0x99F4D9B0.toInt()
        line.strokeWidth = 2f
        line.pathEffect = DashPathEffect(floatArrayOf(4f, 5f), 0f)
        canvas.drawPath(rest, line)

        line.color = 0xFFF4D9B0.toInt()
        line.strokeWidth = 3f
        line.pathEffect = null
        canvas.drawPath(done, line)

        val pole = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFF1F4F7.toInt()
            strokeWidth = 2f
        }
        canvas.drawLine(360f, 61f, 360f, 36f, pole)
        fill.color = 0xFFF4D9B0.toInt()
        canvas.drawPath(polygon(361f, 36f, 378f, 41f, 361f, 46f), fill)

        fill.color = 0xFF1B2733.toInt()
        canvas.drawCircle(climber.x, climber.y, 8f, fill)
        fill.color = 0xFFF4D9B0.toInt()
        canvas.drawCircle(climber.x, climber.y, 6f, fill)

        return bitmap
    }

    private fun polygon(vararg c: Float): Path = Path().apply {
        moveTo(c[0], c[1])
        var i = 2
        while (i < c.size) {
            lineTo(c[i], c[i + 1])
            i += 2
        }
        close()
    }

    private fun split(progress: Float): Triple<Path, Path, PointF> {
        val lengths = route.zipWithNext { a, b -> hypot(b.x - a.x, b.y - a.y) }
        var remaining = lengths.sum() * progress
        val done = Path().apply { moveTo(route[0].x, route[0].y) }
        var climber = route[0]
        var index = 0

        while (index < lengths.size) {
            val a = route[index]
            val b = route[index + 1]
            val len = lengths[index]
            if (remaining >= len) {
                done.lineTo(b.x, b.y)
                climber = b
                remaining -= len
                index++
            } else {
                val t = remaining / len
                climber = PointF(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t)
                done.lineTo(climber.x, climber.y)
                break
            }
        }

        val rest = Path().apply {
            moveTo(climber.x, climber.y)
            for (i in (index + 1) until route.size) lineTo(route[i].x, route[i].y)
        }
        return Triple(done, rest, climber)
    }
}