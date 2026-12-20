package com.example.androidiscool.data.network

import com.example.androidiscool.data.dto.TracksSearchResponse
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Query

interface ItunesApi {
    @GET("search?media=music&entity=song&country=US&limit=50")
    fun search(@Query("term") expression: String): Call<TracksSearchResponse>
}
