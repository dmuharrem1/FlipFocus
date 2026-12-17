package com.flipfocus.app.ui.subjects

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.flipfocus.app.FlipFocusApp
import com.flipfocus.app.data.Subject
import com.flipfocus.app.util.Mountain
import com.flipfocus.app.util.Mountains
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SubjectRow(
    val subject: Subject,
    val mountain: Mountain,
    val climbedM: Int,
    val successCount: Int,
    val failCount: Int
) {
    val progress: Float get() = (climbedM.toFloat() / mountain.heightM).coerceIn(0f, 1f)
    val conquered: Boolean get() = climbedM >= mountain.heightM
}

data class SubjectsUiState(
    val rows: List<SubjectRow> = emptyList(),
    val dailyGoalMinutes: Int = 120
)

class SubjectsViewModel(app: Application) : AndroidViewModel(app) {
    private val flipApp = app as FlipFocusApp

    val uiState: StateFlow<SubjectsUiState> = combine(
        flipApp.repository.subjects,
        flipApp.repository.sessions,
        flipApp.settings.dailyGoalMinutes
    ) { subjects, sessions, goal ->
        val bySubject = sessions.groupBy { it.subjectId }
        val rows = subjects.map { subject ->
            val list = bySubject[subject.id].orEmpty()
            SubjectRow(
                subject = subject,
                mountain = Mountains.forSubject(subject.id),
                climbedM = (list.filter { it.success }.sumOf { it.durationMs } / 6_000).toInt(),
                successCount = list.count { it.success },
                failCount = list.count { !it.success }
            )
        }.sortedByDescending { it.climbedM }
        SubjectsUiState(rows, goal)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SubjectsUiState())

    fun addSubject(name: String, colorArgb: Int): Boolean {
        val clean = name.trim()
        if (clean.isEmpty()) return false
        if (uiState.value.rows.any { it.subject.name.equals(clean, ignoreCase = true) }) return false
        viewModelScope.launch { flipApp.repository.addSubject(clean, colorArgb) }
        return true
    }

    fun deleteSubject(subject: Subject) {
        viewModelScope.launch { flipApp.repository.deleteSubject(subject) }
    }

    fun setDailyGoal(minutes: Int) {
        viewModelScope.launch { flipApp.settings.setDailyGoalMinutes(minutes) }
    }
}