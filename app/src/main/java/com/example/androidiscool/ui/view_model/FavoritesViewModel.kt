package com.example.androidiscool.ui.view_model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidiscool.domain.api.TracksRepository
import com.example.androidiscool.domain.model.Track
import kotlinx.coroutines.launch

class FavoritesViewModel(private val repository: TracksRepository) : ViewModel() {
    val tracks = repository.favorites

    fun removeFromFavorites(track: Track) {
        viewModelScope.launch { repository.removeFromFavorites(track) }
    }
}
