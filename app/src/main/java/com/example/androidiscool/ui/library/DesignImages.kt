package com.example.androidiscool.ui.library

import com.example.androidiscool.R
import com.example.androidiscool.domain.model.Playlist
import com.example.androidiscool.domain.model.Track

internal fun trackCover(track: Track): Int? = when (track.id) {
    1L -> R.drawable.album_red
    2L -> R.drawable.album_blue
    in 4L..8L -> R.drawable.album_beatles
    else -> null
}

internal fun playlistCover(playlist: Playlist): Int = when (playlist.id) {
    1L -> R.drawable.playlist_best
    2L -> R.drawable.playlist_summer
    else -> R.drawable.playlist_placeholder
}
