package com.flipfocus.app.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.flipfocus.app.FlipFocusApp
import com.flipfocus.app.data.Subject
import com.flipfocus.app.service.FocusService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

data class HomeUiState(
    val subjects: List<Subject> = emptyList(),
    val selected: Subject? = null,
    val targetMinutes: Int = 25,
    val todayMs: Long = 0,
    val dailyGoalMinutes: Int = 120
)

class HomeViewModel(app: Application) : AndroidViewModel(app) {
    private val flipApp = app as FlipFocusApp
    private val selectedId = MutableStateFlow<Long?>(null)

    val uiState: StateFlow<HomeUiState> = combine(
        flipApp.repository.subjects,
        flipApp.repository.sessions,
        selectedId,
        flipApp.settings.targetMinutes,
        flipApp.settings.dailyGoalMinutes
    ) { subjects, sessions, id, target, goal ->
        val startOfDay = LocalDate.now()
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
        HomeUiState(
            subjects = subjects,
            selected = subjects.firstOrNull { it.id == id } ?: subjects.firstOrNull(),
            targetMinutes = target,
            todayMs = sessions.filter { it.success && it.startTime >= startOfDay }.sumOf { it.durationMs },
            dailyGoalMinutes = goal
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    fun selectSubject(id: Long) {
        selectedId.value = id
    }

    fun setTarget(minutes: Int) {
        viewModelScope.launch { flipApp.settings.setTargetMinutes(minutes) }
    }

    fun start() {
        val state = uiState.value
        val subject = state.selected ?: return
        FocusService.start(
            flipApp,
            subject.id,
            subject.name,
            subject.colorArgb,
            state.targetMinutes * 60_000L
        )
    }
}