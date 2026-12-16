package com.example.androidiscool.data.repository

import com.example.androidiscool.data.DatabaseMock
import com.example.androidiscool.domain.api.SearchHistoryRepository

class SearchHistoryRepositoryImpl(private val database: DatabaseMock) : SearchHistoryRepository {
    override val history = database.history

    override fun addToHistory(query: String) {
        database.addToHistory(query)
    }
}
