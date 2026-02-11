package com.foli.shortmylink.data.mapper

import com.foli.shortmylink.data.remote.model.LinksDTO
import com.foli.shortmylink.data.remote.model.ShortenedUrlDTO
import org.junit.Assert.assertEquals
import org.junit.Test

class ShortenedUrlDtoToShortenedURLMapperTest {

    private val mapper = ShortenedUrlDtoToShortenedURLMapper()

    @Test
    fun `GIVEN dto WHEN map THEN return mapped domain model`() {
        val dto = ShortenedUrlDTO(
            alias = "alias",
            links = LinksDTO(
                short = "short url",
                full = "full url"
            )
        )

        val result = mapper.mapToShortenedURL(dto)

        assertEquals("alias", result.alias)
        assertEquals("full url", result.fullLink)
        assertEquals("short url", result.shortLink)
    }

    @Test
    fun `GIVEN dto with nulls WHEN map THEN return mapped domain model with empty strings`() {
        val dto = ShortenedUrlDTO(
            alias = null,
            links = null
        )

        val result = mapper.mapToShortenedURL(dto)

        assertEquals("", result.alias)
        assertEquals("", result.fullLink)
        assertEquals("", result.shortLink)
    }

    @Test
    fun `GIVEN dto with null links WHEN map THEN return mapped domain model with empty strings`() {
        val dto = ShortenedUrlDTO(
            alias = "alias",
            links = LinksDTO(
                short = null,
                full = null
            )
        )

        val result = mapper.mapToShortenedURL(dto)

        assertEquals("alias", result.alias)
        assertEquals("", result.fullLink)
        assertEquals("", result.shortLink)
    }
}
