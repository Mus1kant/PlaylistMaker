package com.example.androidiscool.ui.view_model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidiscool.domain.api.PlaylistsRepository
import com.example.androidiscool.domain.api.TracksRepository
import com.example.androidiscool.domain.model.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch

class TrackDetailsViewModel(
    private val selectedTrack: Track,
    private val tracksRepository: TracksRepository,
    playlistsRepository: PlaylistsRepository
) : ViewModel() {
    val track = tracksRepository.observeTrack(selectedTrack)
    val playlists = playlistsRepository.playlists.flowOn(Dispatchers.IO)

    fun toggleFavorite() {
        viewModelScope.launch {
            tracksRepository.toggleFavorite(selectedTrack)
        }
    }

    fun addToPlaylist(playlistId: Long) {
        viewModelScope.launch {
            tracksRepository.addTrackToPlaylist(selectedTrack, playlistId)
        }
    }
}
