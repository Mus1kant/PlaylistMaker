package com.example.androidiscool.domain.api

import kotlinx.coroutines.flow.StateFlow

interface SearchHistoryRepository {
    val history: StateFlow<List<String>>

    fun addToHistory(query: String)
}
