package com.example.androidiscool.data.database.entity

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation

data class PlaylistWithTracks(
    @Embedded val playlist: PlaylistEntity,
    @Relation(
        parentColumn = "id", entityColumn = "id",
        associateBy = Junction(PlaylistTrackEntity::class, parentColumn = "playlistId", entityColumn = "trackId")
    )
    val tracks: List<TrackEntity>
)
