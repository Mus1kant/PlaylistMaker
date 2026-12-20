package com.example.androidiscool.ui.view_model

import androidx.lifecycle.ViewModel
import com.example.androidiscool.domain.api.TracksRepository

class FavoritesViewModel(repository: TracksRepository) : ViewModel() {
    val tracks = repository.favorites
}
