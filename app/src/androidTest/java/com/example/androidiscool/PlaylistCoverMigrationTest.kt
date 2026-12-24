package com.example.androidiscool

import androidx.room.testing.MigrationTestHelper
import androidx.test.platform.app.InstrumentationRegistry
import com.example.androidiscool.data.database.AppDatabase
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class PlaylistCoverMigrationTest {
    @get:Rule val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(), AppDatabase::class.java
    )

    @Test fun migrationAddsNullableCoverWithoutLosingPlaylistsTracksOrFavorites() {
        val name = "cover-migration-test.db"
        helper.createDatabase(name, 1).apply {
            execSQL("INSERT INTO playlists(id,name,description) VALUES(7,'Keep playlist','Keep description')")
            execSQL("INSERT INTO tracks(id,trackName,artistName,trackTime,favorite,artworkUrl100,durationMillis) VALUES(123,'Keep song','Artist','03:30',1,NULL,210000)")
            execSQL("INSERT INTO playlist_tracks(playlistId,trackId) VALUES(7,123)")
            close()
        }
        helper.runMigrationsAndValidate(name, 2, true, AppDatabase.MIGRATION_1_2).apply {
            query("SELECT name,description,coverImageUri FROM playlists WHERE id=7").use {
                assertTrue(it.moveToFirst())
                assertEquals("Keep playlist", it.getString(0))
                assertEquals("Keep description", it.getString(1))
                assertTrue(it.isNull(2))
            }
            query("SELECT favorite FROM tracks WHERE id=123").use {
                assertTrue(it.moveToFirst()); assertEquals(1, it.getInt(0))
            }
            query("SELECT COUNT(*) FROM playlist_tracks WHERE playlistId=7 AND trackId=123").use {
                assertTrue(it.moveToFirst()); assertEquals(1, it.getInt(0))
            }
            close()
        }
    }
}
