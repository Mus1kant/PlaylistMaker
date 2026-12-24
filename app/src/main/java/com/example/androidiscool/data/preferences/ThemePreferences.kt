package com.example.androidiscool.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import com.example.androidiscool.domain.api.ThemeRepository
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

class ThemePreferences(private val dataStore: DataStore<Preferences>) : ThemeRepository {
    private val key = booleanPreferencesKey("is_dark_theme")
    override val isDarkTheme = dataStore.data.catch { error ->
        if (error is IOException) emit(emptyPreferences()) else throw error
    }.map { it[key] ?: false }

    override suspend fun setDarkTheme(enabled: Boolean) {
        dataStore.edit { it[key] = enabled }
    }
}
