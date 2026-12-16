package com.example.androidiscool.domain.model

data class Track(
    val id: Long,
    val trackName: String,
    val artistName: String,
    val trackTime: String,
    val favorite: Boolean = false,
    val playlistId: Long? = null,
    val artworkUrl100: String? = null,
    val durationMillis: Long = 0
)
