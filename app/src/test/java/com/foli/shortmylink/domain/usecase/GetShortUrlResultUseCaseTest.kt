package com.foli.shortmylink.domain.usecase

import com.foli.shortmylink.domain.models.ShortenedUrl
import com.foli.shortmylink.domain.repository.ShortUrlRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class GetShortUrlResultUseCaseTest {

    private var repository: ShortUrlRepository = mockk()

    private lateinit var getShortUrlResultUseCase: GetShortUrlResultUseCase

    @Before
    fun setUp() {
        getShortUrlResultUseCase = GetShortUrlResultUseCase(repository)
    }

    @Test
    fun `GIVEN a valid url WHEN execute is called THEN should return success result`() = runBlocking {
        val url = "mock-url"
        val shortenedUrl = ShortenedUrl("alias", "full", "short")
        coEvery { repository.shortUrl(url) } returns Result.success(shortenedUrl)

        val result = getShortUrlResultUseCase.execute(url)

        assertTrue(result.isSuccess)
        assertEquals(shortenedUrl, result.getOrNull())
    }

    @Test
    fun `GIVEN a blank url WHEN execute is called THEN should return failure result`() = runBlocking {
        val url = " "
        val result = getShortUrlResultUseCase.execute(url)

        assertTrue(result.isFailure)
    }

    @Test
    fun `GIVEN a null string url WHEN execute is called THEN should return failure result`() = runBlocking {
        val url = "null"
        val result = getShortUrlResultUseCase.execute(url)

        assertTrue(result.isFailure)
    }

    @Test
    fun `GIVEN repository throws an exception WHEN execute is called THEN should return failure result`() = runBlocking {
        val url = "mock-url"
        val exception = Exception("Network error")
        coEvery { repository.shortUrl(url) } returns Result.failure(exception)

        val result = getShortUrlResultUseCase.execute(url)

        assertTrue(result.isFailure)
        assertEquals(exception, result.exceptionOrNull())
    }
}