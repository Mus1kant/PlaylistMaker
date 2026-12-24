package com.example.androidiscool.data.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.androidiscool.data.database.entity.TrackEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TracksDao {
    @Upsert suspend fun insertTrack(track: TrackEntity)
    @Query("SELECT * FROM tracks WHERE id = :id")
    fun observeTrack(id: Long): Flow<TrackEntity?>
    @Query("SELECT * FROM tracks WHERE id = :id")
    suspend fun getTrack(id: Long): TrackEntity?
    @Query("SELECT * FROM tracks WHERE trackName = :name AND artistName = :artist LIMIT 1")
    fun getTrackByNameAndArtist(name: String, artist: String): Flow<TrackEntity?>
    @Query("SELECT * FROM tracks WHERE favorite = 1 ORDER BY id DESC")
    fun getFavorites(): Flow<List<TrackEntity>>
    @Query("UPDATE tracks SET favorite = 0 WHERE id = :id")
    suspend fun removeFromFavorites(id: Long)
    @Query("SELECT * FROM tracks ORDER BY id")
    suspend fun getTracks(): List<TrackEntity>
}
