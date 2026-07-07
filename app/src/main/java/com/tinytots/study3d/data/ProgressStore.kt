package com.tinytots.study3d.data

import android.content.Context
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "tinytots_progress")

/**
 * Everything this app ever stores locally: a star count per lesson module. No
 * personal data, no accounts, no network calls - all progress lives on-device.
 */
class ProgressStore(private val context: Context) {

    private fun keyFor(module: LessonModule): Preferences.Key<Int> =
        intPreferencesKey("stars_${module.name}")

    fun starsFor(module: LessonModule): Flow<Int> =
        context.dataStore.data.map { prefs -> prefs[keyFor(module)] ?: 0 }

    fun totalStars(): Flow<Int> =
        context.dataStore.data.map { prefs ->
            LessonModule.values().sumOf { prefs[keyFor(it)] ?: 0 }
        }

    suspend fun addStar(module: LessonModule) {
        context.dataStore.edit { prefs: MutablePreferences ->
            val key = keyFor(module)
            prefs[key] = (prefs[key] ?: 0) + 1
        }
    }

    suspend fun resetAll() {
        context.dataStore.edit { prefs ->
            LessonModule.values().forEach { prefs.remove(keyFor(it)) }
        }
    }
}
