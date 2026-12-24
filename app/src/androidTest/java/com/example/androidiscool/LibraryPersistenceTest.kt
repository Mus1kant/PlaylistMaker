package com.example.androidiscool

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.example.androidiscool.data.NetworkClient
import com.example.androidiscool.data.database.AppDatabase
import com.example.androidiscool.data.dto.BaseResponse
import com.example.androidiscool.data.dto.TrackDto
import com.example.androidiscool.data.dto.TracksSearchResponse
import com.example.androidiscool.data.repository.PlaylistsRepositoryImpl
import com.example.androidiscool.data.repository.TracksRepositoryImpl
import com.example.androidiscool.domain.api.SearchServerException
import com.example.androidiscool.domain.model.Track
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class LibraryPersistenceTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val databaseName = "persistence-test.db"
    private lateinit var db: AppDatabase
    private val track = Track(123456L, "Song", "Artist", "03:30", artworkUrl100 = "https://example.com/art.jpg", durationMillis = 210000)
    private fun openDatabase() = Room.databaseBuilder(context, AppDatabase::class.java, databaseName).build()
    private fun repository(response: BaseResponse = TracksSearchResponse(emptyList()).apply { resultCode = 200 }) =
        TracksRepositoryImpl(object : NetworkClient {
            override fun doRequest(dto: Any) = response
        }, db)

    @Before fun setUp() {
        context.deleteDatabase(databaseName)
        db = openDatabase()
    }
    @After fun tearDown() {
        db.close()
        context.deleteDatabase(databaseName)
    }

    @Test fun playlistsFavoritesAndArtworkSurviveReopeningDatabase() = runBlocking {
        val playlists = PlaylistsRepositoryImpl(db)
        playlists.addNewPlaylist("My playlist", "Description")
        val id = playlists.playlists.first().single().id
        repository().toggleFavorite(track)
        repository().addTrackToPlaylist(track, id)
        db.close()
        db = openDatabase()
        val playlist = PlaylistsRepositoryImpl(db).getPlaylist(id).first()!!
        assertEquals("My playlist", playlist.name)
        assertEquals("Description", playlist.description)
        assertEquals(track.artworkUrl100, playlist.tracks.single().artworkUrl100)
        assertEquals(210000L, playlist.tracks.single().durationMillis)
        assertTrue(repository().observeTrack(track.copy(favorite = false)).first().favorite)
        assertEquals(1, repository().favorites.first().size)
    }

    @Test fun sameTrackCanBelongToTwoPlaylistsWithoutDuplicatesOrLosingFavorite() = runBlocking {
        val playlists = PlaylistsRepositoryImpl(db)
        playlists.addNewPlaylist("One", "")
        playlists.addNewPlaylist("Two", "")
        val ids = playlists.playlists.first().map { it.id }
        val tracks = repository()
        tracks.toggleFavorite(track)
        for (id in ids) {
            tracks.addTrackToPlaylist(track, id)
            tracks.addTrackToPlaylist(track, id)
        }
        for (id in ids) {
            val saved = playlists.getPlaylist(id).first()!!.tracks.single()
            assertEquals(track.id, saved.id)
            assertEquals(id, saved.playlistId)
            assertTrue(saved.favorite)
        }
        tracks.toggleFavorite(track)
        assertTrue(tracks.favorites.first().isEmpty())
        assertEquals(1, playlists.getPlaylist(ids[0]).first()!!.tracks.size)
        db.playlistTrackDao().remove(ids[0], track.id)
        assertTrue(playlists.getPlaylist(ids[0]).first()!!.tracks.isEmpty())
        assertEquals(1, playlists.getPlaylist(ids[1]).first()!!.tracks.size)
    }

    @Test fun nonexistentPlaylistDoesNotInsertTrack() = runBlocking {
        repository().addTrackToPlaylist(track, 999)
        assertNull(db.tracksDao().getTrack(track.id))
    }

    @Test fun removingFavoriteIsIdempotentAndPreservesPlaylistAndTrack() = runBlocking {
        val playlists = PlaylistsRepositoryImpl(db)
        playlists.addNewPlaylist("Keep tracks", "")
        val id = playlists.playlists.first().single().id
        val tracks = repository()
        tracks.toggleFavorite(track)
        tracks.addTrackToPlaylist(track, id)
        tracks.removeFromFavorites(track)
        tracks.removeFromFavorites(track)
        assertTrue(tracks.favorites.first().isEmpty())
        assertFalse(tracks.observeTrack(track).first().favorite)
        assertEquals(track.id, playlists.getPlaylist(id).first()!!.tracks.single().id)
        db.close()
        db = openDatabase()
        assertTrue(repository().favorites.first().isEmpty())
        assertNotNull(db.tracksDao().getTrack(track.id))
    }

    @Test fun deletingPlaylistRemovesLinksButPreservesSharedTracksAndFavorites() = runBlocking {
        val playlists = PlaylistsRepositoryImpl(db)
        playlists.addNewPlaylist("Delete", "")
        playlists.addNewPlaylist("Keep", "")
        val ids = playlists.playlists.first().map { it.id }
        val tracks = repository()
        tracks.toggleFavorite(track)
        ids.forEach { tracks.addTrackToPlaylist(track, it) }
        playlists.deletePlaylist(ids[0])
        playlists.deletePlaylist(ids[0]) // Repeating deletion is harmless.
        assertNull(playlists.getPlaylist(ids[0]).first())
        assertTrue(db.playlistTrackDao().getTracks(ids[0]).first().isEmpty())
        assertEquals(track.id, playlists.getPlaylist(ids[1]).first()!!.tracks.single().id)
        assertEquals(track.id, tracks.favorites.first().single().id)
        db.close()
        db = openDatabase()
        assertEquals(listOf(ids[1]), PlaylistsRepositoryImpl(db).playlists.first().map { it.id })
        assertNotNull(db.tracksDao().getTrack(track.id))
    }

    @Test fun deletingEmptyPlaylistRemovesItFromDatabase() = runBlocking {
        val playlists = PlaylistsRepositoryImpl(db)
        playlists.addNewPlaylist("Empty", "")
        playlists.deletePlaylist(playlists.playlists.first().single().id)
        assertTrue(playlists.playlists.first().isEmpty())
    }

    @Test(expected = SearchServerException::class)
    fun serverFailureDoesNotBecomeEmptyResults() {
        repository(BaseResponse().apply { resultCode = 503 }).searchTracks("Beatles")
    }

    @Test fun searchHandlesNullEntriesAndDuplicateIds() {
        val response = TracksSearchResponse(listOf(null, TrackDto(), TrackDto(id = 5), TrackDto(id = 5)))
            .apply { resultCode = 200 }
        assertEquals(1, repository(response).searchTracks("anything").size)
    }
}
