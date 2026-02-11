package com.foli.shortmylink.data.mapper

import com.foli.shortmylink.data.local.model.ShortenedUrlLocal
import com.foli.shortmylink.domain.models.ShortenedUrl

class ShortenedUrlLocalToShortenedUrlMapper {
    fun mapToShortenedURL(local: ShortenedUrlLocal): ShortenedUrl {
        return ShortenedUrl(
            alias = local.alias,
            fullLink = local.originalUrl,
            shortLink = local.shortenedUrl
        )
    }
}