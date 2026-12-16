package com.flipfocus.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [Subject::class, StudySession::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun subjectDao(): SubjectDao
    abstract fun sessionDao(): SessionDao

    companion object {
        private val DEFAULT_SUBJECTS = listOf(
            "Matematik" to 0xFF3949AB.toInt(),
            "Fizik" to 0xFF00897B.toInt(),
            "Kimya" to 0xFFF4511E.toInt(),
            "Biyoloji" to 0xFF43A047.toInt(),
            "Türkçe" to 0xFFD81B60.toInt(),
            "Tarih" to 0xFF8E24AA.toInt()
        )

        fun build(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "flipfocus.db")
                .addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        DEFAULT_SUBJECTS.forEach { (name, color) ->
                            db.execSQL(
                                "INSERT INTO subjects (name, colorArgb) VALUES (?, ?)",
                                arrayOf<Any>(name, color)
                            )
                        }
                    }
                })
                .build()
    }
}