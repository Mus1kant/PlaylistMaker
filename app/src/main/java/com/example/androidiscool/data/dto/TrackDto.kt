package com.example.androidiscool.data.dto

import com.google.gson.annotations.SerializedName

data class TrackDto(
    @SerializedName(value = "trackId", alternate = ["id"])
    val id: Long? = null,
    val trackName: String? = null,
    val artistName: String? = null,
    val trackTimeMillis: Long? = null,
    val artworkUrl100: String? = null
)
