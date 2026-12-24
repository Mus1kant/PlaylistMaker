package com.example.androidiscool.data.mapper

import com.example.androidiscool.data.database.entity.*
import com.example.androidiscool.domain.model.Playlist
import com.example.androidiscool.domain.model.Track

fun Track.toEntity() = TrackEntity(id, trackName, artistName, trackTime, favorite, artworkUrl100, durationMillis)
fun TrackEntity.toTrack() = Track(id, trackName, artistName, trackTime, favorite, artworkUrl100 = artworkUrl100, durationMillis = durationMillis)
fun PlaylistWithTracks.toPlaylist() = Playlist(
    playlist.id, playlist.name, playlist.description,
    tracks.sortedBy { it.id }.map { it.toTrack().copy(playlistId = playlist.id) },
    coverImageUri = playlist.coverImageUri
)
