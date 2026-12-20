package com.example.androidiscool.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.io.IOException

class SearchHistoryPreferences(
    private val dataStore: DataStore<Preferences>,
    private val coroutineScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
) {
    private val gson = Gson()
    private val key = stringPreferencesKey("search_history")
    val history = dataStore.data.catch { error ->
        if (error is IOException) emit(emptyPreferences()) else throw error
    }.map { decode(it[key]) }

    fun addEntry(word: String): Job? {
        val query = word.trim()
        if (query.isEmpty()) return null
        return coroutineScope.launch {
            dataStore.edit { preferences ->
                val entries = listOf(query) + decode(preferences[key]).filterNot { it.equals(query, ignoreCase = true) }
                preferences[key] = gson.toJson(entries.take(10))
            }
        }
    }

    suspend fun getEntries(): List<String> = history.first()

    private fun decode(json: String?): List<String> =
        if (json.isNullOrBlank()) emptyList()
        else runCatching { gson.fromJson(json, Array<String>::class.java)?.toList().orEmpty() }.getOrDefault(emptyList())
}
