package com.example.androidiscool.domain.api

import com.example.androidiscool.domain.model.Track
import kotlinx.coroutines.flow.Flow

interface TracksRepository {
    val favorites: Flow<List<Track>>

    fun searchTracks(expression: String): List<Track>

    suspend fun loadSomeData(): List<Track>

    suspend fun searchTracksContains(expression: String): List<Track>

    fun observeTrack(track: Track): Flow<Track>

    suspend fun toggleFavorite(track: Track)
    suspend fun removeFromFavorites(track: Track)

    suspend fun addTrackToPlaylist(track: Track, playlistId: Long)
}
