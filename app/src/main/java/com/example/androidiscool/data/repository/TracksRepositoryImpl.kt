package com.example.androidiscool.data.repository

import com.example.androidiscool.data.DatabaseMock
import com.example.androidiscool.data.NetworkClient
import com.example.androidiscool.data.dto.TracksSearchRequest
import com.example.androidiscool.data.dto.TracksSearchResponse
import com.example.androidiscool.data.mapper.toTrack
import com.example.androidiscool.domain.api.TracksRepository
import com.example.androidiscool.domain.model.Track
import kotlinx.coroutines.delay
import com.example.androidiscool.domain.api.SearchServerException

class TracksRepositoryImpl(
    private val networkClient: NetworkClient,
    private val database: DatabaseMock
) : TracksRepository {

    override suspend fun searchTracksContains(
        expression: String
    ): List<Track> {

        return searchTracks(expression)
    }

    override fun searchTracks(expression: String): List<Track> {
        val response = networkClient.doRequest(TracksSearchRequest(expression))
        if (response.resultCode !in 200..299 || response !is TracksSearchResponse) {
            throw SearchServerException()
        }
        return response.results.orEmpty()
            .filterNotNull()
            .filter { (it.id ?: 0L) > 0L }
            .map { it.toTrack() }
            .distinctBy { it.id }
    }

    override suspend fun loadSomeData(): List<Track> {
        delay(5000L)
        return emptyList()
    }

    override fun observeTrack(track: Track) = database.observeTrack(track)

    override suspend fun toggleFavorite(track: Track) {
        database.toggleFavorite(track)
    }

    override suspend fun addTrackToPlaylist(track: Track, playlistId: Long) {
        database.addTrackToPlaylist(track, playlistId)
    }
}
