package com.example.androidiscool.ui.view_model

import com.example.androidiscool.domain.api.SearchServerException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidiscool.domain.api.SearchHistoryRepository
import com.example.androidiscool.domain.api.TrackSearchInteractor
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SearchViewModel(
    private val trackSearchInteractor: TrackSearchInteractor,
    private val searchHistoryRepository: SearchHistoryRepository
) : ViewModel() {

    private val _searchScreenState =
        MutableStateFlow<SearchState>(SearchState.Initial)

    val searchScreenState = _searchScreenState.asStateFlow()
    val history = searchHistoryRepository.history

    private var searchJob: Job? = null
    private var currentQuery = ""

    fun updateQuery(query: String) {
        val normalizedQuery = query.trim()
        if (normalizedQuery == currentQuery) return
        startSearch(normalizedQuery, SEARCH_DEBOUNCE_MS)
    }

    fun searchTracks(query: String) {
        val normalizedQuery = query.trim()
        if (normalizedQuery == currentQuery && _searchScreenState.value == SearchState.Searching) return
        startSearch(normalizedQuery, 0)
    }

    fun retrySearch() {
        if (_searchScreenState.value is SearchState.Fail) searchTracks(currentQuery)
    }

    private fun startSearch(query: String, delayMs: Long) {
        searchJob?.cancel()
        currentQuery = query

        if (query.isEmpty()) {
            searchJob = null
            _searchScreenState.update { SearchState.Initial }
            return
        }

        if (delayMs > 0) _searchScreenState.update { SearchState.Initial }

        searchJob = viewModelScope.launch {
            delay(delayMs)
            _searchScreenState.update { SearchState.Searching }
            searchHistoryRepository.addToHistory(query)

            try {
                val tracks = withContext(Dispatchers.IO) {
                    trackSearchInteractor.searchTracksContains(query)
                }
                _searchScreenState.update {
                    if (tracks.isEmpty()) SearchState.Empty
                    else SearchState.Success(tracks)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: SearchServerException) {
                _searchScreenState.update { SearchState.Fail(SearchError.SERVER) }
            } catch (e: IOException) {
                _searchScreenState.update { SearchState.Fail(SearchError.NETWORK) }
            } catch (e: Exception) {
                _searchScreenState.update { SearchState.Fail(SearchError.UNKNOWN) }
            }
        }
    }

    private companion object {
        const val SEARCH_DEBOUNCE_MS = 1_000L
    }
}
