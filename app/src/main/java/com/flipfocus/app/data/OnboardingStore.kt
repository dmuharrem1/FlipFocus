package com.flipfocus.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.onboardingDataStore by preferencesDataStore(name = "onboarding")

class OnboardingStore(private val context: Context) {

    private val doneKey = booleanPreferencesKey("done")

    val done: Flow<Boolean> = context.onboardingDataStore.data.map { it[doneKey] ?: false }

    suspend fun markDone() {
        context.onboardingDataStore.edit { it[doneKey] = true }
    }
}