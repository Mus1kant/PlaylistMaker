package com.example.androidiscool.domain.api

import kotlinx.coroutines.flow.Flow

interface SearchHistoryRepository {
    val history: Flow<List<String>>

    fun addToHistory(query: String)
}
