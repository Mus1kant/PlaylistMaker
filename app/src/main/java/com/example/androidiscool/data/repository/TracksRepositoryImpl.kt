package com.example.androidiscool.data.repository

import com.example.androidiscool.data.database.AppDatabase
import com.example.androidiscool.data.database.entity.PlaylistTrackEntity
import com.example.androidiscool.data.mapper.toEntity
import androidx.room.withTransaction
import kotlinx.coroutines.flow.map
import com.example.androidiscool.data.NetworkClient
import com.example.androidiscool.data.dto.TracksSearchRequest
import com.example.androidiscool.data.dto.TracksSearchResponse
import com.example.androidiscool.data.mapper.toTrack
import com.example.androidiscool.domain.api.TracksRepository
import com.example.androidiscool.domain.model.Track
import com.example.androidiscool.domain.api.SearchServerException

class TracksRepositoryImpl(
    private val networkClient: NetworkClient,
    private val database: AppDatabase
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
        return database.tracksDao().getTracks().map { it.toTrack() }
    }

    override fun observeTrack(track: Track) = database.tracksDao().observeTrack(track.id)
        .map { it?.toTrack() ?: track.copy(favorite = false) }

    override val favorites = database.tracksDao().getFavorites().map { tracks -> tracks.map { it.toTrack() } }

    override suspend fun toggleFavorite(track: Track) {
        database.withTransaction {
            val stored = database.tracksDao().getTrack(track.id) ?: track.toEntity().copy(favorite = false)
            database.tracksDao().insertTrack(stored.copy(favorite = !stored.favorite))
        }
    }

    override suspend fun removeFromFavorites(track: Track) {
        database.tracksDao().removeFromFavorites(track.id)
    }

    override suspend fun addTrackToPlaylist(track: Track, playlistId: Long) {
        database.withTransaction {
            if (!database.playlistDao().exists(playlistId)) return@withTransaction
            if (database.tracksDao().getTrack(track.id) == null) {
                database.tracksDao().insertTrack(track.toEntity().copy(favorite = false))
            }
            database.playlistTrackDao().insert(PlaylistTrackEntity(playlistId, track.id))
        }
    }
}
