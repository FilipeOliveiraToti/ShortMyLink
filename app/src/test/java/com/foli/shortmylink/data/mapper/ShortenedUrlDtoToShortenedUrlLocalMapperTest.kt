package com.foli.shortmylink.data.mapper

import com.foli.shortmylink.data.local.model.ShortenedUrlLocal
import com.foli.shortmylink.data.remote.model.LinksDTO
import com.foli.shortmylink.data.remote.model.ShortenedUrlDTO
import org.junit.Assert.assertEquals
import org.junit.Test

class ShortenedUrlDtoToShortenedUrlLocalMapperTest {

    private val mapper = ShortenedUrlDtoToShortenedUrlLocalMapper()

    @Test
    fun `GIVEN a dto WHEN map THEN return mapped local model`() {
        val dto = ShortenedUrlDTO(
            alias = "alias",
            links = LinksDTO(
                short = "short url",
                full = "full url"
            )
        )

        val result = mapper.mapShortenedUrlLocal(dto)

        val expected = ShortenedUrlLocal(
            alias = "alias",
            originalUrl = "full url",
            shortenedUrl = "short url"
        )
        assertEquals(expected.alias, result.alias)
        assertEquals(expected.originalUrl, result.originalUrl)
        assertEquals(expected.shortenedUrl, result.shortenedUrl)
    }

    @Test
    fun `GIVEN dto with nulls WHEN map THEN return mapped local model with empty strings`() {
        val dto = ShortenedUrlDTO(
            alias = null,
            links = null
        )

        val result = mapper.mapShortenedUrlLocal(dto)

        val expected = ShortenedUrlLocal(
            alias = "",
            originalUrl = "",
            shortenedUrl = ""
        )
        assertEquals(expected.alias, result.alias)
        assertEquals(expected.originalUrl, result.originalUrl)
        assertEquals(expected.shortenedUrl, result.shortenedUrl)
    }
}
