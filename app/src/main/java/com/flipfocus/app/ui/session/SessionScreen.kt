package com.flipfocus.app.ui.session

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flipfocus.app.service.FocusService
import com.flipfocus.app.service.FocusState
import com.flipfocus.app.ui.components.MountainScene
import com.flipfocus.app.ui.components.SCENE_H
import com.flipfocus.app.ui.components.SCENE_W
import com.flipfocus.app.ui.home.GlassChip
import com.flipfocus.app.ui.home.ThinBar
import com.flipfocus.app.ui.theme.*
import com.flipfocus.app.util.TimeFormat

private val ROUTE = listOf(
    70f to 404f, 96f to 384f, 118f to 350f, 112f to 330f, 140f to 300f,
    134f to 282f, 160f to 246f, 172f to 226f, 190f to 180f
)

private val CardShape = RoundedCornerShape(26.dp)

private fun Modifier.glass(): Modifier = this
    .clip(CardShape)
    .background(Glass)
    .border(0.8.dp, GlassBorder, CardShape)

@Composable
fun SessionScreen(state: FocusState) {
    when (state) {
        is FocusState.Waiting -> WaitingView(state)
        is FocusState.Running -> RunningView(state)
        is FocusState.Finished -> FinishedView(state)
        FocusState.Idle -> Unit
    }
}

@Composable
private fun WaitingView(state: FocusState.Waiting) {
    val context = LocalContext.current
    Box(Modifier.fillMaxSize()) {
        MountainScene(Modifier.fillMaxSize(), dim = 0.45f)
        Column(
            Modifier.fillMaxSize().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                "Telefonu ters çevirip\nmasaya koy",
                color = Color.White,
                fontSize = 26.sp,
                lineHeight = 32.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(12.dp))
            Text(
                "${state.subjectName} · ${state.targetMs / 60_000} dk",
                color = Mist,
                fontSize = 14.sp
            )
            Spacer(Modifier.height(32.dp))
            GlassChip(text = "Vazgeç", selected = false, onClick = { FocusService.cancel(context) })
        }
    }
}

@Composable
private fun RunningView(state: FocusState.Running) {
    Box(Modifier.fillMaxSize()) {
        MountainScene(Modifier.fillMaxSize(), dim = 0.3f)
        RouteOverlay(state.progress, Modifier.fillMaxSize())
        if (state.liftWarning) {
            Box(Modifier.fillMaxSize().background(Mist.copy(alpha = 0.6f)))
        }

        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(top = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                Modifier
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.14f))
                    .border(0.8.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(8.dp).clip(CircleShape).background(Color(state.subjectColor)))
                Spacer(Modifier.width(8.dp))
                Text(state.subjectName, color = Color.White, fontSize = 13.sp)
            }

            Spacer(Modifier.height(20.dp))
            Text(
                TimeFormat.clock(state.remainingMs + 999),
                color = if (state.liftWarning) Ground else Color.White,
                fontSize = 72.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                if (state.liftWarning) "Sis yaklaşıyor! Telefonu geri koy" else "zirveye kalan",
                color = if (state.liftWarning) Ground else Mist,
                fontSize = 14.sp
            )

            Spacer(Modifier.weight(1f))

            Column(
                Modifier
                    .padding(14.dp)
                    .fillMaxWidth()
                    .glass()
                    .padding(20.dp)
            ) {
                Text("Rakım", color = Mist, fontSize = 12.sp)
                Spacer(Modifier.height(4.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text("${state.altitudeM} m", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Medium)
                    Text("/ ${state.targetMs / 6_000} m", color = Mist, fontSize = 14.sp)
                }
                Spacer(Modifier.height(10.dp))
                ThinBar(state.progress)
                Spacer(Modifier.height(10.dp))
                Text("Telefon ters kaldıkça tırmanış sürer", color = Mist, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun FinishedView(state: FocusState.Finished) {
    val success = state.success
    Box(Modifier.fillMaxSize()) {
        MountainScene(Modifier.fillMaxSize(), dim = if (success) 0.4f else 0f)
        if (success) {
            RouteOverlay(1f, Modifier.fillMaxSize())
        } else {
            Box(Modifier.fillMaxSize().background(Mist.copy(alpha = 0.7f)))
        }

        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(40.dp))
            Text(
                if (success) "Zirvedesin" else "Sis bastırdı",
                color = if (success) Color.White else Ground,
                fontSize = 36.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.height(8.dp))
            Text(
                if (success) "${state.subjectName} · ${state.durationMs / 60_000} dakika"
                else "Telefon kaldırıldı, kampa döndün",
                color = if (success) Mist else Ground.copy(alpha = 0.8f),
                fontSize = 15.sp,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.weight(1f))

            Column(
                Modifier
                    .fillMaxWidth()
                    .glass()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    if (success) "+${state.durationMs / 6_000} m" else "${state.durationMs / 6_000} m",
                    color = Color.White,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    if (success) "tırmandın" else "tırmandın, zirveye ulaşamadın",
                    color = Mist,
                    fontSize = 13.sp
                )
                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = { FocusService.dismissResult() },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Sand, contentColor = Ground),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text(
                        if (success) "Kampa dön" else "Tekrar dene",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun RouteOverlay(progress: Float, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val sx = size.width / SCENE_W
        val sy = size.height / SCENE_H
        val pts = ROUTE.map { (x, y) -> Offset(x * sx, y * sy) }

        val full = Path().apply {
            moveTo(pts[0].x, pts[0].y)
            pts.drop(1).forEach { lineTo(it.x, it.y) }
        }
        drawPath(
            full,
            Sand.copy(alpha = 0.7f),
            style = Stroke(
                width = 1.4.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 4.dp.toPx()))
            )
        )

        val segments = pts.zipWithNext { a, b -> (b - a).getDistance() }
        var remaining = segments.sum() * progress.coerceIn(0f, 1f)
        var head = pts[0]
        val done = Path().apply { moveTo(head.x, head.y) }
        for (i in segments.indices) {
            val len = segments[i]
            if (remaining >= len) {
                head = pts[i + 1]
                done.lineTo(head.x, head.y)
                remaining -= len
            } else {
                head = pts[i] + (pts[i + 1] - pts[i]) * (remaining / len)
                done.lineTo(head.x, head.y)
                break
            }
        }
        drawPath(
            done,
            Sand,
            style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        val peak = pts.last()
        drawLine(Color.White, peak, Offset(peak.x, peak.y - 18f * sy), strokeWidth = 1.2.dp.toPx())
        val flag = Path().apply {
            moveTo(peak.x, peak.y - 18f * sy)
            lineTo(peak.x + 12f * sx, peak.y - 14f * sy)
            lineTo(peak.x, peak.y - 10f * sy)
            close()
        }
        drawPath(flag, Sand)

        drawCircle(Sand.copy(alpha = 0.25f), radius = 11.dp.toPx(), center = head)
        drawCircle(Ground, radius = 6.5.dp.toPx(), center = head)
        drawCircle(Sand, radius = 5.dp.toPx(), center = head)
    }
}