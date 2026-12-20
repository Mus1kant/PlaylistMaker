package com.example.androidiscool

import com.example.androidiscool.data.dto.TracksSearchRequest
import com.example.androidiscool.data.dto.TracksSearchResponse
import com.example.androidiscool.data.network.ItunesApi
import com.example.androidiscool.data.network.ItunesNetworkClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit

class ItunesNetworkClientTest {
    private val server = MockWebServer()
    private lateinit var client: ItunesNetworkClient

    @Before
    fun setUp() {
        server.start()
        val api = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ItunesApi::class.java)
        client = ItunesNetworkClient(api)
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun searchEncodesQueryAndParsesTrackJson() {
        server.enqueue(MockResponse().setBody(
            """{"results":[{"trackId":123,"trackName":"Yesterday","artistName":"The Beatles","trackTimeMillis":125000,"artworkUrl100":"https://example.com/cover.jpg"}]}"""
        ))
        val query = "The Beatles & музыка + ?"
        val response = client.doRequest(TracksSearchRequest(query)) as TracksSearchResponse
        assertEquals(200, response.resultCode)
        val track = requireNotNull(response.results).single()!!
        assertEquals(123L, track.id)
        assertEquals("Yesterday", track.trackName)
        assertEquals(125000L, track.trackTimeMillis)
        assertEquals("https://example.com/cover.jpg", track.artworkUrl100)
        val url = requireNotNull(server.takeRequest(2, TimeUnit.SECONDS)?.requestUrl)
        assertEquals("/search", url.encodedPath)
        assertEquals(query, url.queryParameter("term"))
        assertEquals("music", url.queryParameter("media"))
        assertEquals("song", url.queryParameter("entity"))
        assertEquals("US", url.queryParameter("country"))
        assertEquals("50", url.queryParameter("limit"))
    }

    @Test
    fun serverErrorPreservesHttpCode() {
        server.enqueue(MockResponse().setResponseCode(503).setBody("Unavailable"))
        val response = client.doRequest(TracksSearchRequest("Beatles"))
        assertEquals(503, response.resultCode)
        assertFalse(response is TracksSearchResponse)
    }

    @Test(expected = IOException::class)
    fun successfulResponseWithoutBodyIsAnError() {
        server.enqueue(MockResponse().setResponseCode(204))
        client.doRequest(TracksSearchRequest("Beatles"))
    }
}
