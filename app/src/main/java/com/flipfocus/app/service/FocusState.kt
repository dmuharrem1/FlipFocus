package com.flipfocus.app.service

import com.flipfocus.app.util.Mountains

sealed interface FocusState {
    data object Idle : FocusState

    data class Waiting(
        val subjectName: String,
        val targetMs: Long
    ) : FocusState

    data class Running(
        val subjectId: Long,
        val subjectName: String,
        val subjectColor: Int,
        val elapsedMs: Long,
        val targetMs: Long,
        val liftWarning: Boolean
    ) : FocusState {
        val progress: Float
            get() = if (targetMs == 0L) 0f else (elapsedMs.toFloat() / targetMs).coerceIn(0f, 1f)
        val remainingMs: Long
            get() = (targetMs - elapsedMs).coerceAtLeast(0)
        val altitudeM: Int
            get() = Mountains.metersFor(elapsedMs)
        val targetM: Int
            get() = Mountains.metersFor(targetMs)
    }

    data class Finished(
        val success: Boolean,
        val subjectName: String,
        val durationMs: Long,
        val targetMs: Long
    ) : FocusState {
        val meters: Int
            get() = Mountains.metersFor(durationMs)
    }
}