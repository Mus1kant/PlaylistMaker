package com.example.androidiscool.data.network

import com.example.androidiscool.data.NetworkClient
import com.example.androidiscool.data.dto.BaseResponse
import com.example.androidiscool.data.dto.TracksSearchRequest
import com.example.androidiscool.data.dto.TracksSearchResponse
import com.google.gson.Gson
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import java.net.URLEncoder

class ItunesNetworkClient : NetworkClient {
    private val gson = Gson()

    override fun doRequest(dto: Any): BaseResponse {
        require(dto is TracksSearchRequest)
        val term = URLEncoder.encode(dto.expression, "UTF-8")
        val url = URI("https://itunes.apple.com/search?term=$term&media=music&entity=song&country=US&limit=50").toURL()
        val connection = url.openConnection() as HttpURLConnection
        connection.connectTimeout = 15_000
        connection.readTimeout = 15_000
        try {
            val code = connection.responseCode
            if (code !in 200..299) return BaseResponse().apply { resultCode = code }
            val response = connection.inputStream.bufferedReader(Charsets.UTF_8).use {
                gson.fromJson(it, TracksSearchResponse::class.java)
            } ?: throw IOException("Empty response")
            response.resultCode = code
            return response
        } finally {
            connection.disconnect()
        }
    }
}
