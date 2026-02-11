package com.foli.shortmylink.domain.usecase

import com.foli.shortmylink.domain.models.ShortenedUrl
import com.foli.shortmylink.domain.repository.ShortUrlRepository
import kotlinx.coroutines.flow.Flow

class GetUrlHistoryResultUseCase(private val repository: ShortUrlRepository): BaseUseCase<Unit, Flow<List<ShortenedUrl>>> {
    override suspend fun execute(params: Unit): Flow<List<ShortenedUrl>> {
        return repository.getShortenedUrls()
    }
}