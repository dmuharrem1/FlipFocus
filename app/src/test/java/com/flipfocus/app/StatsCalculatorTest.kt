package com.flipfocus.app

import com.flipfocus.app.data.StudySession
import com.flipfocus.app.stats.StatsCalculator
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class StatsCalculatorTest {

    private val zone: ZoneId = ZoneId.of("Europe/Istanbul")
    private val today: LocalDate = LocalDate.of(2026, 12, 16)
    private val min = 60_000L

    private fun session(day: LocalDate, minutes: Long, success: Boolean = true): StudySession {
        val start = day.atTime(10, 0).atZone(zone).toInstant().toEpochMilli()
        return StudySession(
            subjectId = 1,
            startTime = start,
            endTime = start + minutes * min,
            durationMs = minutes * min,
            targetMs = minutes * min,
            success = success
        )
    }

    @Test
    fun gunlukToplam_sadeceBasarililarSayilir() {
        val sessions = listOf(
            session(today, 25),
            session(today, 45),
            session(today, 10, success = false),
            session(today.minusDays(2), 60)
        )
        val daily = StatsCalculator.dailyTotals(sessions, today, zone)

        assertEquals(7, daily.size)
        assertEquals(today, daily.last().date)
        assertEquals(70 * min, daily.last().totalMs)
        assertEquals(60 * min, daily[4].totalMs)
        assertEquals(0L, daily[5].totalMs)
    }

    @Test
    fun haftalikToplam_pazartesiBaslar() {
        val monday = LocalDate.of(2026, 12, 14)
        val sessions = listOf(
            session(monday, 30),
            session(today, 30),
            session(monday.minusDays(1), 50)
        )
        val weekly = StatsCalculator.weeklyTotals(sessions, today, zone)

        assertEquals(8, weekly.size)
        assertEquals(monday, weekly.last().weekStart)
        assertEquals(60 * min, weekly.last().totalMs)
        assertEquals(50 * min, weekly[6].totalMs)
    }

    @Test
    fun seri_bugunCalisilmadiysaDundenSayilir() {
        val sessions = listOf(
            session(today.minusDays(1), 25),
            session(today.minusDays(2), 25),
            session(today.minusDays(4), 25)
        )
        assertEquals(2, StatsCalculator.streak(sessions, today, zone))
        assertEquals(3, StatsCalculator.streak(sessions + session(today, 25), today, zone))
    }

    @Test
    fun seri_basarisizOturumSayilmaz() {
        val sessions = listOf(session(today, 25, success = false))
        assertEquals(0, StatsCalculator.streak(sessions, today, zone))
    }
}