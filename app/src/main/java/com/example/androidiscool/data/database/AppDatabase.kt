package com.example.androidiscool.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.androidiscool.data.database.dao.*
import com.example.androidiscool.data.database.entity.*

@Database(entities = [TrackEntity::class, PlaylistEntity::class, PlaylistTrackEntity::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun tracksDao(): TracksDao
    abstract fun playlistDao(): PlaylistDao
    abstract fun playlistTrackDao(): PlaylistTrackDao
}
