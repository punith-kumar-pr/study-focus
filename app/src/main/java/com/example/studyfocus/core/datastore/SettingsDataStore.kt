package com.example.studyfocus.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "study_focus_prefs")

@Singleton
class SettingsDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val PREVIOUS_DND_FILTER = intPreferencesKey("previous_dnd_filter")
    private val ACTIVE_SESSION_ID = intPreferencesKey("active_session_id")

    suspend fun savePreviousDndFilter(filter: Int) {
        context.dataStore.edit { prefs ->
            prefs[PREVIOUS_DND_FILTER] = filter
        }
    }

    suspend fun getPreviousDndFilter(): Int? {
        return context.dataStore.data.map { prefs ->
            prefs[PREVIOUS_DND_FILTER]
        }.first()
    }

    suspend fun clearPreviousDndFilter() {
        context.dataStore.edit { prefs ->
            prefs.remove(PREVIOUS_DND_FILTER)
        }
    }
}
