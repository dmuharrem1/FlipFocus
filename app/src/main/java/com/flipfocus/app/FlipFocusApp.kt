package com.flipfocus.app

import android.app.Application
import com.flipfocus.app.data.AppDatabase
import com.flipfocus.app.data.SettingsRepository
import com.flipfocus.app.data.StudyRepository

class FlipFocusApp : Application() {
    val database: AppDatabase by lazy { AppDatabase.build(this) }
    val repository: StudyRepository by lazy { StudyRepository(database) }
    val settings: SettingsRepository by lazy { SettingsRepository(this) }
}