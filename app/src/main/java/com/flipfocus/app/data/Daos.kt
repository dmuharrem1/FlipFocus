package com.flipfocus.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SubjectDao {
    @Query("SELECT * FROM subjects ORDER BY name COLLATE NOCASE")
    fun observeAll(): Flow<List<Subject>>

    @Insert
    suspend fun insert(subject: Subject): Long

    @Delete
    suspend fun delete(subject: Subject)
}

@Dao
interface SessionDao {
    @Query("SELECT * FROM sessions ORDER BY startTime DESC")
    fun observeAll(): Flow<List<StudySession>>

    @Insert
    suspend fun insert(session: StudySession): Long

    @Query("DELETE FROM sessions WHERE subjectId = :subjectId")
    suspend fun deleteForSubject(subjectId: Long)
}