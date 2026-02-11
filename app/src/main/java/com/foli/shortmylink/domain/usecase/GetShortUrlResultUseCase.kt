package com.foli.shortmylink.domain.usecase

import com.foli.shortmylink.domain.models.ShortenedUrl
import com.foli.shortmylink.domain.repository.ShortUrlRepository

class GetShortUrlResultUseCase(private val repository: ShortUrlRepository): BaseResultUseCase<String, ShortenedUrl> {
    override suspend fun execute(params: String): Result<ShortenedUrl> {
        return when{
            params.isBlank() ||
            params.lowercase() == "null" -> Result.failure(Exception("Invalid params"))
            else -> repository.shortUrl(params)
        }
    }
}