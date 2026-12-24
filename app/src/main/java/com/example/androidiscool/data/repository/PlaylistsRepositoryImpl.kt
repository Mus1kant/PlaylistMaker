package com.example.androidiscool.data.repository

import com.example.androidiscool.data.database.AppDatabase
import com.example.androidiscool.data.database.entity.PlaylistEntity
import com.example.androidiscool.data.mapper.toPlaylist
import kotlinx.coroutines.flow.map
import com.example.androidiscool.domain.api.PlaylistsRepository

class PlaylistsRepositoryImpl(private val database: AppDatabase) : PlaylistsRepository {
    override suspend fun deletePlaylist(playlistId: Long) {
        database.playlistDao().deletePlaylist(playlistId)
    }

    override val playlists = database.playlistDao().getPlaylists().map { list -> list.map { it.toPlaylist() } }

    override fun getPlaylist(playlistId: Long) = database.playlistDao().getPlaylist(playlistId).map { it?.toPlaylist() }

    override suspend fun addNewPlaylist(name: String, description: String, coverImageUri: String?) {
        database.playlistDao().insertPlaylist(PlaylistEntity(name = name.trim(), description = description.trim(), coverImageUri = coverImageUri))
    }
}
