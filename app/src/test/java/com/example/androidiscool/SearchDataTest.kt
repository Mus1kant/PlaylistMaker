package com.example.androidiscool

import com.example.androidiscool.data.dto.TrackDto
import com.example.androidiscool.data.dto.TracksSearchResponse
import com.example.androidiscool.data.mapper.toTrack
import com.google.gson.Gson
import org.junit.Assert.*
import org.junit.Test

class SearchDataTest {

    @Test
    fun missingFieldsHaveSafeDefaults() {
        val dto = Gson().fromJson("""{"trackId":123,"trackName":null,"trackTimeMillis":null}""", TrackDto::class.java)
        val track = dto.toTrack()
        assertEquals(123L, track.id)
        assertEquals("Без названия", track.trackName)
        assertEquals("Неизвестный исполнитель", track.artistName)
        assertEquals("00:00", track.trackTime)
        assertNull(track.artworkUrl100)
    }

    @Test
    fun durationUsesMinutesAndSeconds() {
        assertEquals("03:30", TrackDto(id = 1, trackTimeMillis = 210743).toTrack().trackTime)
        assertEquals("00:00", TrackDto(id = 1, trackTimeMillis = -100).toTrack().trackTime)
    }

    @Test
    fun missingResultsAreEmpty() {
        val response = Gson().fromJson("{}", TracksSearchResponse::class.java).apply { resultCode = 200 }
        assertNull(response.results)
    }

}
