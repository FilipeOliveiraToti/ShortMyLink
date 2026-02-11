package com.foli.shortmylink.domain.repository

import com.foli.shortmylink.domain.models.ShortenedUrl
import kotlinx.coroutines.flow.Flow

interface ShortUrlRepository {
    suspend fun shortUrl(url: String): Result<ShortenedUrl>
    suspend fun getShortenedUrls(): Flow<List<ShortenedUrl>>
}