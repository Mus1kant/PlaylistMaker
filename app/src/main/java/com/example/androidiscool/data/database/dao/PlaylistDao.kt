package com.example.androidiscool.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.example.androidiscool.data.database.entity.PlaylistEntity
import com.example.androidiscool.data.database.entity.PlaylistWithTracks
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaylistDao {
    @Query("DELETE FROM playlists WHERE id = :id")
    suspend fun deletePlaylist(id: Long)

    @Insert suspend fun insertPlaylist(playlist: PlaylistEntity): Long
    @Transaction
    @Query("SELECT * FROM playlists ORDER BY id")
    fun getPlaylists(): Flow<List<PlaylistWithTracks>>
    @Transaction
    @Query("SELECT * FROM playlists WHERE id = :id")
    fun getPlaylist(id: Long): Flow<PlaylistWithTracks?>
    @Query("SELECT EXISTS(SELECT 1 FROM playlists WHERE id = :id)")
    suspend fun exists(id: Long): Boolean
}
