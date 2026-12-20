package com.example.androidiscool.data.repository

import com.example.androidiscool.data.preferences.SearchHistoryPreferences
import com.example.androidiscool.domain.api.SearchHistoryRepository

class SearchHistoryRepositoryImpl(private val preferences: SearchHistoryPreferences) : SearchHistoryRepository {
    override val history = preferences.history

    override fun addToHistory(query: String) {
        preferences.addEntry(query)
    }
}
