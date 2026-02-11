package com.foli.shortmylink.data.mapper

import com.foli.shortmylink.data.local.model.ShortenedUrlLocal
import org.junit.Assert.assertEquals
import org.junit.Test

class ShortenedUrlLocalToShortenedUrlMapperTest {

    private val mapper = ShortenedUrlLocalToShortenedUrlMapper()

    @Test
    fun `GIVEN local model WHEN map THEN return domain model`() {
        val local = ShortenedUrlLocal(
            alias = "alias",
            originalUrl = "full url",
            shortenedUrl = "short url"
        )

        val result = mapper.mapToShortenedURL(local)

        assertEquals("alias", result.alias)
        assertEquals("full url", result.fullLink)
        assertEquals("short url", result.shortLink)
    }
}
