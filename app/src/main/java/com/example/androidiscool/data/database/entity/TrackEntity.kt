package com.example.androidiscool.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tracks")
data class TrackEntity(
    @PrimaryKey val id: Long,
    val trackName: String,
    val artistName: String,
    val trackTime: String,
    val favorite: Boolean = false,
    val artworkUrl100: String? = null,
    val durationMillis: Long = 0
)
