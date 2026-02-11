package com.foli.shortmylink.data.remote

import com.foli.shortmylink.data.remote.model.ShortenedUrlDTO
import com.foli.shortmylink.data.remote.model.UrlDTO
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ShortnerAPI {
    @POST("/api/alias")
    suspend fun shortUrl(@Body body: UrlDTO): Response<ShortenedUrlDTO>

    @GET("/api/alias/{id}")
    suspend fun getOriginalUrl(@Path("id") id: String): Response<UrlDTO>
}
