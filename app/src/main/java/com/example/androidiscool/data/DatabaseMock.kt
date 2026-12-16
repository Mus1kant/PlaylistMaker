package com.example.androidiscool.data

import com.example.androidiscool.data.dto.TrackDto
import com.example.androidiscool.data.mapper.toTrack
import com.example.androidiscool.domain.model.Playlist
import com.example.androidiscool.domain.model.Track
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class DatabaseMock {
    private data class Library(
        val playlists: List<Playlist>,
        val tracks: Map<Long, Track>,
        val playlistTrackIds: Map<Long, List<Long>> = emptyMap()
    )

    private val library = MutableStateFlow(
        Library(
            playlists = listOf(
                Playlist(1, "Best songs 2021", "My favorite tracks"),
                Playlist(2, "Summer Party", "Beach vibes")
            ),
            tracks = listOf(
                TrackDto(1, "Yesterday (Remastered 2009)", "The Beatles", 125000L),
                TrackDto(2, "Here Comes The Sun (Remastered...)", "The Beatles", 187000L),
                TrackDto(3, "No Reply", "The Beatles", 152000L),
                TrackDto(4, "Let It Be", "The Beatles", 243000L),
                TrackDto(5, "Girl", "The Beatles", 138000L),
                TrackDto(6, "Michelle", "The Beatles", 167000L),
                TrackDto(7, "Eleanor Rigby", "The Beatles", 198000L),
                TrackDto(8, "Come Together", "The Beatles", 259000L)
            ).associate { requireNotNull(it.id) to it.toTrack() }
        )
    )
    private val searchHistory = MutableStateFlow(listOf("Rammstein", "Queen", "Bruno Mars"))

    val history = searchHistory.asStateFlow()
    val playlists = library.map { state ->
        state.playlists.map { playlist ->
            val tracks = state.playlistTrackIds[playlist.id].orEmpty().map { trackId ->
                state.tracks.getValue(trackId).copy(playlistId = playlist.id)
            }
            playlist.copy(tracks = tracks)
        }
    }.distinctUntilChanged()

    fun getPlaylist(id: Long) = playlists.map { list ->
        list.find { it.id == id }
    }.distinctUntilChanged()

    fun searchTracks(query: String): List<Track> = library.value.tracks.values.filter { track ->
        track.trackName.contains(query, ignoreCase = true) ||
            track.artistName.contains(query, ignoreCase = true)
    }

    fun addToHistory(query: String) {
        searchHistory.update { history ->
            listOf(query) + history.filterNot { it.equals(query, ignoreCase = true) }
        }
    }

    fun addNewPlaylist(name: String, description: String) {
        library.update { state ->
            val id = state.playlists.last().id + 1
            state.copy(playlists = state.playlists + Playlist(id, name, description))
        }
    }

    fun observeTrack(track: Track) = library.map { state ->
        state.tracks[track.id] ?: track
    }.distinctUntilChanged()

    fun toggleFavorite(track: Track) {
        library.update { state ->
            val currentTrack = state.tracks[track.id] ?: track
            val updatedTrack = currentTrack.copy(favorite = !currentTrack.favorite)
            state.copy(tracks = state.tracks + (track.id to updatedTrack))
        }
    }

    fun addTrackToPlaylist(track: Track, playlistId: Long) {
        library.update { state ->
            if (state.playlists.none { it.id == playlistId }) return@update state

            val trackIds = state.playlistTrackIds[playlistId].orEmpty()
            val updatedTrackIds = if (track.id in trackIds) trackIds else trackIds + track.id
            val storedTrack = state.tracks[track.id] ?: track
            val updatedTrack = storedTrack.copy(playlistId = playlistId)
            state.copy(
                tracks = state.tracks + (track.id to updatedTrack),
                playlistTrackIds = state.playlistTrackIds + (playlistId to updatedTrackIds)
            )
        }
    }
}
