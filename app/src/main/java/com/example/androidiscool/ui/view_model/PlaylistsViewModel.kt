package com.example.androidiscool.ui.view_model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidiscool.domain.api.PlaylistsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch

class PlaylistsViewModel(private val repository: PlaylistsRepository) : ViewModel() {
    val playlists = repository.playlists.flowOn(Dispatchers.IO)

    fun createPlaylist(name: String, description: String, onSaved: () -> Unit) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.addNewPlaylist(name.trim(), description.trim())
            onSaved()
        }
    }
}
