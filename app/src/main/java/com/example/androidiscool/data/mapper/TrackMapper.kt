package com.example.androidiscool.data.mapper

import com.example.androidiscool.data.dto.TrackDto
import com.example.androidiscool.domain.model.Track

fun TrackDto.toTrack(): Track {
    val duration = (trackTimeMillis ?: 0L).coerceAtLeast(0L)
    val seconds = duration / 1000
    return Track(
        id = requireNotNull(id),
        trackName = trackName?.trim().takeUnless { it.isNullOrEmpty() } ?: "Без названия",
        artistName = artistName?.trim().takeUnless { it.isNullOrEmpty() } ?: "Неизвестный исполнитель",
        trackTime = "${(seconds / 60).toString().padStart(2, '0')}:${(seconds % 60).toString().padStart(2, '0')}",
        artworkUrl100 = artworkUrl100?.trim()?.replaceFirst("http://", "https://")
            ?.takeIf { it.startsWith("https://") },
        durationMillis = duration
    )
}
