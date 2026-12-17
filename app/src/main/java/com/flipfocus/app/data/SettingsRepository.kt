package com.flipfocus.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

class SettingsRepository(private val context: Context) {
    private val targetKey = intPreferencesKey("target_minutes")
    private val goalKey = intPreferencesKey("daily_goal_minutes")

    val targetMinutes: Flow<Int> = context.dataStore.data.map { it[targetKey] ?: 25 }
    val dailyGoalMinutes: Flow<Int> = context.dataStore.data.map { it[goalKey] ?: 120 }

    suspend fun setTargetMinutes(value: Int) {
        context.dataStore.edit { it[targetKey] = value }
    }

    suspend fun setDailyGoalMinutes(value: Int) {
        context.dataStore.edit { it[goalKey] = value }
    }
}