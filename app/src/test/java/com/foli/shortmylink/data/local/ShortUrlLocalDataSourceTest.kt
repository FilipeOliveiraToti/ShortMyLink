
package com.foli.shortmylink.data.local

import com.foli.shortmylink.data.local.model.ShortenedUrlLocal
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class ShortUrlLocalDataSourceTest {

    private lateinit var dataSource: ShortUrlLocalDataSource

    @Before
    fun setUp() {
        dataSource = ShortUrlLocalDataSource()
    }

    @Test
    fun `GIVEN data source is empty WHEN AddShortenedUrl is executed THEN data source contains the new item`() = runBlocking {
        val shortenedUrl = ShortenedUrlLocal("alias", "mock-url", "mock-short")

        dataSource.addShortenedUrl(shortenedUrl)

        val urls = dataSource.getShortenedUrls().first()
        assertEquals(1, urls.size)
        assertEquals(shortenedUrl, urls.first())
    }

    @Test
    fun `GIVEN data source has items WHEN getShortenedUrls is executed THEN should return the items`() = runBlocking {
        val url1 = ShortenedUrlLocal("alias", "mock-url1", "mock-short1")
        val url2 = ShortenedUrlLocal("alias", "mock-url2", "mock-short2")
        dataSource.addShortenedUrl(url1)
        dataSource.addShortenedUrl(url2)

        val urls = dataSource.getShortenedUrls().first()

        assertEquals(2, urls.size)
        assertEquals(listOf(url1, url2), urls)
    }
}
