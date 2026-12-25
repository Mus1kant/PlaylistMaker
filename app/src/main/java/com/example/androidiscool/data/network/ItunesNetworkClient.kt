package com.example.androidiscool.data.network

import com.example.androidiscool.data.NetworkClient
import com.example.androidiscool.data.dto.BaseResponse
import com.example.androidiscool.data.dto.TracksSearchRequest
import java.io.IOException

class ItunesNetworkClient(private val api: ItunesApi) : NetworkClient {
    override fun doRequest(dto: Any): BaseResponse {
        require(dto is TracksSearchRequest)

        val response = api.search(dto.expression).execute()
        if (!response.isSuccessful) {
            response.errorBody()?.close()
            return BaseResponse().apply { resultCode = response.code() }
        }
        val body = response.body() ?: throw IOException("Empty response")
        body.resultCode = response.code()
        return body
    }
}
