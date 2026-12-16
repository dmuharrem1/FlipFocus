package com.flipfocus.app.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow

class StudyRepository(private val db: AppDatabase) {
    private val subjectDao = db.subjectDao()
    private val sessionDao = db.sessionDao()

    val subjects: Flow<List<Subject>> = subjectDao.observeAll()
    val sessions: Flow<List<StudySession>> = sessionDao.observeAll()

    suspend fun addSubject(name: String, colorArgb: Int): Long =
        subjectDao.insert(Subject(name = name.trim(), colorArgb = colorArgb))

    suspend fun deleteSubject(subject: Subject) {
        db.withTransaction {
            sessionDao.deleteForSubject(subject.id)
            subjectDao.delete(subject)
        }
    }

    suspend fun saveSession(session: StudySession): Long = sessionDao.insert(session)
}