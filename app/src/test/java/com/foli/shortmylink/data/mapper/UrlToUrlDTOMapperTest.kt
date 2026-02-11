package com.foli.shortmylink.data.mapper

import com.foli.shortmylink.data.remote.model.UrlDTO
import org.junit.Assert.assertEquals
import org.junit.Test

class UrlToUrlDTOMapperTest {

    private val mapper = UrlToUrlDTOMapper()

    @Test
    fun `GIVEN url string WHEN map THEN return url dto`() {
        val url = "mock-url"

        val result = mapper.mapToUrlDTO(url)

        val expected = UrlDTO(url)
        assertEquals(expected, result)
    }
}
