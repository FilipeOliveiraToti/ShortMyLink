package com.foli.shortmylink.data.mapper

import com.foli.shortmylink.data.local.model.ShortenedUrlLocal
import com.foli.shortmylink.data.remote.model.ShortenedUrlDTO

class ShortenedUrlDtoToShortenedUrlLocalMapper {
    fun mapShortenedUrlLocal(dto: ShortenedUrlDTO): ShortenedUrlLocal {
        return ShortenedUrlLocal(
            alias = dto.alias ?: "",
            originalUrl = dto.links?.full ?: "",
            shortenedUrl = dto.links?.short ?: ""
        )
    }
}