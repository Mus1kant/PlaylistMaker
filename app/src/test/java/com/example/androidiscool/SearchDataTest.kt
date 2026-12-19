package com.example.androidiscool

import com.example.androidiscool.data.DatabaseMock
import com.example.androidiscool.data.NetworkClient
import com.example.androidiscool.data.dto.BaseResponse
import com.example.androidiscool.data.dto.TrackDto
import com.example.androidiscool.data.dto.TracksSearchResponse
import com.example.androidiscool.data.mapper.toTrack
import com.example.androidiscool.data.repository.TracksRepositoryImpl
import com.example.androidiscool.domain.api.SearchServerException
import com.example.androidiscool.domain.model.Track
import com.google.gson.Gson
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class SearchDataTest {
    private fun repository(response: BaseResponse) = TracksRepositoryImpl(
        object : NetworkClient {
            override fun doRequest(dto: Any) = response
        },
        DatabaseMock()
    )

    @Test
    fun missingFieldsHaveSafeDefaults() {
        val dto = Gson().fromJson("""{"trackId":123,"trackName":null,"trackTimeMillis":null}""", TrackDto::class.java)
        val track = dto.toTrack()
        assertEquals(123L, track.id)
        assertEquals("Без названия", track.trackName)
        assertEquals("Неизвестный исполнитель", track.artistName)
        assertEquals("00:00", track.trackTime)
        assertNull(track.artworkUrl100)
    }

    @Test
    fun durationUsesMinutesAndSeconds() {
        assertEquals("03:30", TrackDto(id = 1, trackTimeMillis = 210743).toTrack().trackTime)
        assertEquals("00:00", TrackDto(id = 1, trackTimeMillis = -100).toTrack().trackTime)
    }

    @Test(expected = SearchServerException::class)
    fun serverFailureDoesNotBecomeEmptyResults() {
        repository(BaseResponse().apply { resultCode = 503 }).searchTracks("Beatles")
    }

    @Test
    fun nullEntriesAndDuplicateIdsAreHandled() {
        val response = TracksSearchResponse(listOf(null, TrackDto(), TrackDto(id = 5), TrackDto(id = 5)))
            .apply { resultCode = 200 }
        assertEquals(1, repository(response).searchTracks("anything").size)
    }

    @Test
    fun missingResultsAreEmpty() {
        val response = Gson().fromJson("{}", TracksSearchResponse::class.java).apply { resultCode = 200 }
        assertTrue(repository(response).searchTracks("anything").isEmpty())
    }

    @Test
    fun remoteTrackIsAvailableInPlaylistWithoutDuplicates() = runBlocking {
        val database = DatabaseMock()
        val track = Track(123456L, "Song", "Artist", "03:30", artworkUrl100 = "https://example.com/art.jpg", durationMillis = 210000)
        database.addTrackToPlaylist(track, 1)
        database.addTrackToPlaylist(track, 1)
        database.toggleFavorite(track)
        val playlist = requireNotNull(database.getPlaylist(1).first())
        assertEquals(1, playlist.tracks.size)
        assertEquals(1L, playlist.tracks.single().playlistId)
        assertTrue(playlist.tracks.single().favorite)
        assertEquals(track.artworkUrl100, playlist.tracks.single().artworkUrl100)
        assertNull(database.getPlaylist(999).first())
    }
}
