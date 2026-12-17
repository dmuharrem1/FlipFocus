package com.flipfocus.app.ui.stats

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.flipfocus.app.FlipFocusApp
import com.flipfocus.app.stats.DayTotal
import com.flipfocus.app.stats.StatsCalculator
import com.flipfocus.app.stats.WeekTotal
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.ZoneId

data class SubjectShare(val name: String, val colorArgb: Int, val totalMs: Long)

data class RecentItem(
    val id: Long,
    val subjectName: String,
    val colorArgb: Int,
    val startTime: Long,
    val durationMs: Long,
    val success: Boolean
)

data class StatsUiState(
    val todayMs: Long = 0,
    val weekMs: Long = 0,
    val streak: Int = 0,
    val successCount: Int = 0,
    val failCount: Int = 0,
    val daily: List<DayTotal> = emptyList(),
    val weekly: List<WeekTotal> = emptyList(),
    val shares: List<SubjectShare> = emptyList(),
    val recent: List<RecentItem> = emptyList()
) {
    val successRate: Int
        get() = if (successCount + failCount == 0) 0 else successCount * 100 / (successCount + failCount)
}

class StatsViewModel(app: Application) : AndroidViewModel(app) {
    private val repository = (app as FlipFocusApp).repository

    val uiState: StateFlow<StatsUiState> =
        combine(repository.sessions, repository.subjects) { sessions, subjects ->
            val zone = ZoneId.systemDefault()
            val today = LocalDate.now(zone)
            val daily = StatsCalculator.dailyTotals(sessions, today, zone)
            val weekly = StatsCalculator.weeklyTotals(sessions, today, zone)
            val byId = subjects.associateBy { it.id }

            StatsUiState(
                todayMs = daily.last().totalMs,
                weekMs = weekly.last().totalMs,
                streak = StatsCalculator.streak(sessions, today, zone),
                successCount = sessions.count { it.success },
                failCount = sessions.count { !it.success },
                daily = daily,
                weekly = weekly,
                shares = subjects.map { s ->
                    SubjectShare(
                        s.name,
                        s.colorArgb,
                        sessions.filter { it.subjectId == s.id && it.success }.sumOf { it.durationMs }
                    )
                }.filter { it.totalMs > 0 }.sortedByDescending { it.totalMs },
                recent = sessions.take(10).mapNotNull { s ->
                    val subject = byId[s.subjectId] ?: return@mapNotNull null
                    RecentItem(s.id, subject.name, subject.colorArgb, s.startTime, s.durationMs, s.success)
                }
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StatsUiState())
}