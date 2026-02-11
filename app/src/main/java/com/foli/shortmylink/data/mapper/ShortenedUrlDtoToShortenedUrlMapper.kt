package com.foli.shortmylink.data.mapper

import com.foli.shortmylink.data.remote.model.ShortenedUrlDTO
import com.foli.shortmylink.domain.models.ShortenedUrl

class ShortenedUrlDtoToShortenedURLMapper {
    fun mapToShortenedURL(local: ShortenedUrlDTO): ShortenedUrl {
        return ShortenedUrl(
            alias = local.alias ?: "",
            fullLink = local.links?.full ?: "",
            shortLink = local.links?.short ?: ""
        )
    }
}