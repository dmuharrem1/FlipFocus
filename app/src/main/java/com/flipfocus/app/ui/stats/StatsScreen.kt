package com.flipfocus.app.ui.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.flipfocus.app.ui.components.MountainScene
import com.flipfocus.app.ui.theme.*
import com.flipfocus.app.util.Mountains
import com.flipfocus.app.util.TimeFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val CardShape = RoundedCornerShape(22.dp)
private val dateFormat = DateTimeFormatter.ofPattern("d MMM, HH:mm", Locale.forLanguageTag("tr-TR"))

private fun Modifier.glass(): Modifier = this
    .clip(CardShape)
    .background(Glass)
    .border(0.8.dp, GlassBorder, CardShape)

@Composable
fun StatsScreen(vm: StatsViewModel = viewModel()) {
    val ui by vm.uiState.collectAsStateWithLifecycle()

    Box(Modifier.fillMaxSize()) {
        MountainScene(Modifier.fillMaxSize(), dim = 0.6f)

        LazyColumn(
            Modifier.fillMaxSize().statusBarsPadding(),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 24.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Column(Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                    Text("Tırmanışlarım", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Medium)
                    Text(
                        "Bu hafta ${Mountains.metersFor(ui.weekMs)} m tırmandın",
                        color = Mist,
                        fontSize = 13.sp
                    )
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SummaryCard("Bugün", TimeFormat.minutes(ui.todayMs), Modifier.weight(1f))
                    SummaryCard("Seri", "${ui.streak} gün", Modifier.weight(1f))
                    SummaryCard("Zirve oranı", "%${ui.successRate}", Modifier.weight(1f))
                }
            }

            item {
                ChartCard("Son 7 gün") {
                    RidgeChart(ui.daily.map { Mountains.metersFor(it.totalMs).toFloat() })
                    Spacer(Modifier.height(6.dp))
                    AxisLabels(ui.daily.map { it.label })
                }
            }

            item {
                ChartCard("Son 8 hafta") {
                    WeekBars(ui.weekly.map { Mountains.metersFor(it.totalMs).toFloat() })
                    Spacer(Modifier.height(6.dp))
                    AxisLabels(ui.weekly.map { it.label })
                }
            }

            if (ui.shares.isNotEmpty()) {
                item {
                    ChartCard("Ders dağılımı") {
                        val max = ui.shares.maxOf { it.totalMs }.coerceAtLeast(1L)
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            ui.shares.forEach { share ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.size(8.dp).clip(CircleShape).background(Color(share.colorArgb)))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        share.name,
                                        color = Color.White,
                                        fontSize = 13.sp,
                                        modifier = Modifier.width(84.dp),
                                        maxLines = 1
                                    )
                                    Box(
                                        Modifier
                                            .weight(1f)
                                            .height(6.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.12f))
                                    ) {
                                        Box(
                                            Modifier
                                                .fillMaxHeight()
                                                .fillMaxWidth(share.totalMs.toFloat() / max)
                                                .clip(CircleShape)
                                                .background(Color(share.colorArgb))
                                        )
                                    }
                                    Text(
                                        TimeFormat.minutes(share.totalMs),
                                        color = Mist,
                                        fontSize = 12.sp,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.width(72.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                ChartCard("Son tırmanışlar") {
                    if (ui.recent.isEmpty()) {
                        Text("Henüz tırmanış yok. İlk zirveni bekliyoruz.", color = Mist, fontSize = 13.sp)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        ui.recent.forEach { item ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(8.dp).clip(CircleShape).background(Color(item.colorArgb)))
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(item.subjectName, color = Color.White, fontSize = 14.sp)
                                    Text(
                                        Instant.ofEpochMilli(item.startTime)
                                            .atZone(ZoneId.systemDefault())
                                            .format(dateFormat),
                                        color = Mist,
                                        fontSize = 11.sp
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        "${Mountains.metersFor(item.durationMs)} m",
                                        color = Color.White,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        if (item.success) "Zirve" else "Sis",
                                        color = if (item.success) Sand else Mist,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryCard(title: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier.glass().padding(14.dp)) {
        Text(title, color = Mist, fontSize = 11.sp)
        Spacer(Modifier.height(4.dp))
        Text(value, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Medium, maxLines = 1)
    }
}

@Composable
private fun ChartCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().glass().padding(18.dp)) {
        Text(title, color = Mist, fontSize = 12.sp)
        Spacer(Modifier.height(12.dp))
        content()
    }
}

@Composable
private fun AxisLabels(labels: List<String>) {
    Row(Modifier.fillMaxWidth()) {
        labels.forEach {
            Text(
                it,
                color = Mist,
                fontSize = 10.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun RidgeChart(values: List<Float>) {
    Canvas(Modifier.fillMaxWidth().height(140.dp)) {
        if (values.isEmpty()) return@Canvas
        val w = size.width
        val h = size.height
        val max = values.max().coerceAtLeast(1f)
        val n = values.size
        val peaks = values.mapIndexed { i, v ->
            Offset(w * (i + 0.5f) / n, h - h * 0.06f - (v / max) * h * 0.82f)
        }

        fun ridge(scale: Float): Path = Path().apply {
            moveTo(0f, h)
            lineTo(0f, h - (h - peaks.first().y) * scale * 0.6f)
            peaks.forEachIndexed { i, p ->
                val y = h - (h - p.y) * scale
                lineTo(p.x, y)
                if (i < peaks.lastIndex) {
                    val next = peaks[i + 1]
                    val lower = maxOf(p.y, next.y)
                    val valley = (h - (h - lower) * scale) + h * 0.12f
                    lineTo((p.x + next.x) / 2f, valley.coerceAtMost(h))
                }
            }
            lineTo(w, h - (h - peaks.last().y) * scale * 0.6f)
            lineTo(w, h)
            close()
        }

        drawPath(ridge(1f), RidgeMid)
        drawPath(ridge(0.62f), RidgeMain)

        val maxIndex = values.indices.maxByOrNull { values[it] } ?: return@Canvas
        if (values[maxIndex] > 0f) {
            val top = peaks[maxIndex]
            val cap = Path().apply {
                moveTo(top.x, top.y)
                lineTo(top.x - 9.dp.toPx(), top.y + 12.dp.toPx())
                lineTo(top.x + 9.dp.toPx(), top.y + 12.dp.toPx())
                close()
            }
            drawPath(cap, SnowCap)
            drawLine(Color.White, top, Offset(top.x, top.y - 16.dp.toPx()), strokeWidth = 1.5.dp.toPx())
            val flag = Path().apply {
                moveTo(top.x, top.y - 16.dp.toPx())
                lineTo(top.x + 11.dp.toPx(), top.y - 12.dp.toPx())
                lineTo(top.x, top.y - 8.dp.toPx())
                close()
            }
            drawPath(flag, Sand)
        }
    }
}

@Composable
private fun WeekBars(values: List<Float>) {
    Canvas(Modifier.fillMaxWidth().height(100.dp)) {
        if (values.isEmpty()) return@Canvas
        val max = values.max().coerceAtLeast(1f)
        val slot = size.width / values.size
        val barW = slot * 0.5f
        values.forEachIndexed { i, v ->
            val left = slot * i + (slot - barW) / 2f
            drawRoundRect(
                Color.White.copy(alpha = 0.08f),
                topLeft = Offset(left, 0f),
                size = Size(barW, size.height),
                cornerRadius = CornerRadius(6.dp.toPx())
            )
            val bh = size.height * (v / max)
            if (v > 0f) {
                drawRoundRect(
                    if (i == values.lastIndex) Sand else Sand.copy(alpha = 0.5f),
                    topLeft = Offset(left, size.height - bh),
                    size = Size(barW, bh),
                    cornerRadius = CornerRadius(6.dp.toPx())
                )
            }
        }
    }
}