package com.example.androidiscool.domain.model

data class Playlist(
    val id: Long,
    val name: String,
    val description: String,
    val tracks: List<Track> = emptyList(),
    val coverImageUri: String? = null
)
