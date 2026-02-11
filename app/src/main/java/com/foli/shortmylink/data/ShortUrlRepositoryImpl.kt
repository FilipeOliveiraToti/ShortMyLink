package com.foli.shortmylink.data

import com.foli.shortmylink.data.local.ShortUrlLocalDataSource
import com.foli.shortmylink.data.mapper.ShortenedUrlDtoToShortenedUrlLocalMapper
import com.foli.shortmylink.data.mapper.ShortenedUrlDtoToShortenedURLMapper
import com.foli.shortmylink.data.mapper.ShortenedUrlLocalToShortenedUrlMapper
import com.foli.shortmylink.data.remote.ShortnerAPI
import com.foli.shortmylink.data.mapper.UrlToUrlDTOMapper
import com.foli.shortmylink.domain.models.ShortenedUrl
import com.foli.shortmylink.domain.repository.ShortUrlRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ShortUrlRepositoryImpl(
    private val remoteDataSource: ShortnerAPI,
    private val localDataSource: ShortUrlLocalDataSource,
    private val urlToUrlDTOMapper: UrlToUrlDTOMapper,
    private val shortenedUrlDtoToShortenedUrlLocalMapper: ShortenedUrlDtoToShortenedUrlLocalMapper,
    private val shortenedUrlDtoToShortenedURLMapper: ShortenedUrlDtoToShortenedURLMapper,
    private val shortenedUrlLocalToShortenedUrlMapper: ShortenedUrlLocalToShortenedUrlMapper
): ShortUrlRepository {

    override suspend fun shortUrl(url: String): Result<ShortenedUrl> {
        return try {
            val response = remoteDataSource.shortUrl(urlToUrlDTOMapper.mapToUrlDTO(url))
            if (response.isSuccessful){
                response.body()?.takeIf {
                    it.alias != null &&
                            it.links != null &&
                            it.links.short != null &&
                            it.links.full != null
                }?.let {
                    localDataSource.addShortenedUrl(shortenedUrlDtoToShortenedUrlLocalMapper.mapShortenedUrlLocal(it))
                    Result.success(shortenedUrlDtoToShortenedURLMapper.mapToShortenedURL(it))
                } ?: kotlin.run {
                    Result.failure(Exception("Invalid response body"))
                }
            } else {
                val errorMessage = response.message()
                Result.failure(Exception("Request failed: $errorMessage"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getShortenedUrls(): Flow<List<ShortenedUrl>> {
        val response = localDataSource.getShortenedUrls()
        return response.map { localList ->
            localList.map {
                shortenedUrlLocalToShortenedUrlMapper.mapToShortenedURL(it)
            }
        }
    }
}