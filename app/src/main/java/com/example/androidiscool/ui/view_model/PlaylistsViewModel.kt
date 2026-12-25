package com.example.androidiscool.ui.view_model

import androidx.lifecycle.ViewModel
import com.example.androidiscool.domain.api.PlaylistsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOn

class PlaylistsViewModel(repository: PlaylistsRepository) : ViewModel() {
    val playlists = repository.playlists.flowOn(Dispatchers.IO)
}
