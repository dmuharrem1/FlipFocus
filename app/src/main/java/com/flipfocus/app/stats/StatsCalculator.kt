package com.flipfocus.app.stats

import com.flipfocus.app.data.StudySession
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.Locale

data class DayTotal(val date: LocalDate, val label: String, val totalMs: Long)
data class WeekTotal(val weekStart: LocalDate, val label: String, val totalMs: Long)

object StatsCalculator {
    private val TR = Locale.forLanguageTag("tr-TR")
    private val weekLabel = DateTimeFormatter.ofPattern("dd.MM")

    fun dayOf(epochMs: Long, zone: ZoneId): LocalDate =
        Instant.ofEpochMilli(epochMs).atZone(zone).toLocalDate()

    private fun mondayOf(date: LocalDate): LocalDate =
        date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

    fun dailyTotals(sessions: List<StudySession>, today: LocalDate, zone: ZoneId, days: Int = 7): List<DayTotal> {
        val totals = sessions.filter { it.success }
            .groupBy { dayOf(it.startTime, zone) }
            .mapValues { (_, list) -> list.sumOf { it.durationMs } }
        val start = today.minusDays(days - 1L)
        return (0 until days).map { i ->
            val d = start.plusDays(i.toLong())
            DayTotal(d, d.dayOfWeek.getDisplayName(TextStyle.SHORT, TR), totals[d] ?: 0L)
        }
    }

    fun weeklyTotals(sessions: List<StudySession>, today: LocalDate, zone: ZoneId, weeks: Int = 8): List<WeekTotal> {
        val totals = sessions.filter { it.success }
            .groupBy { mondayOf(dayOf(it.startTime, zone)) }
            .mapValues { (_, list) -> list.sumOf { it.durationMs } }
        val thisMonday = mondayOf(today)
        return (0 until weeks).map { i ->
            val ws = thisMonday.minusWeeks((weeks - 1 - i).toLong())
            WeekTotal(ws, ws.format(weekLabel), totals[ws] ?: 0L)
        }
    }

    fun streak(sessions: List<StudySession>, today: LocalDate, zone: ZoneId): Int {
        val days = sessions.filter { it.success }.map { dayOf(it.startTime, zone) }.toSet()
        var d = if (today in days) today else today.minusDays(1)
        var count = 0
        while (d in days) {
            count++
            d = d.minusDays(1)
        }
        return count
    }
}