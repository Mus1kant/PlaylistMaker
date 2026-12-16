package com.example.androidiscool.ui.view_model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidiscool.domain.api.PlaylistsRepository
import com.example.androidiscool.domain.model.Playlist
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class PlaylistState(val loading: Boolean = true, val playlist: Playlist? = null)

class PlaylistViewModel(repository: PlaylistsRepository, playlistId: Long) : ViewModel() {
    val playlist = repository.getPlaylist(playlistId)
        .map { PlaylistState(loading = false, playlist = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PlaylistState())
}
