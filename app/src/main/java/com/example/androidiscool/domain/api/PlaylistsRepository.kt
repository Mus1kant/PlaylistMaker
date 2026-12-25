package com.example.androidiscool.domain.api

import com.example.androidiscool.domain.model.Playlist
import kotlinx.coroutines.flow.Flow

interface PlaylistsRepository {
    suspend fun deletePlaylist(playlistId: Long)

    val playlists: Flow<List<Playlist>>

    fun getPlaylist(playlistId: Long): Flow<Playlist?>

    suspend fun addNewPlaylist(name: String, description: String, coverImageUri: String? = null)
}
