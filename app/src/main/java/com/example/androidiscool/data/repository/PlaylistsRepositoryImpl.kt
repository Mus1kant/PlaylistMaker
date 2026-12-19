package com.example.androidiscool.data.repository

import com.example.androidiscool.data.DatabaseMock
import com.example.androidiscool.domain.api.PlaylistsRepository

class PlaylistsRepositoryImpl(private val database: DatabaseMock) : PlaylistsRepository {
    override val playlists = database.playlists

    override fun getPlaylist(playlistId: Long) = database.getPlaylist(playlistId)

    override suspend fun addNewPlaylist(name: String, description: String) {
        database.addNewPlaylist(name, description)
    }
}
