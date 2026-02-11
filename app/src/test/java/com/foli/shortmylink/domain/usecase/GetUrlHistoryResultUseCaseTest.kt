package com.foli.shortmylink.domain.usecase

import com.foli.shortmylink.domain.models.ShortenedUrl
import com.foli.shortmylink.domain.repository.ShortUrlRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class GetUrlHistoryResultUseCaseTest {

    private var repository: ShortUrlRepository = mockk()

    private lateinit var useCase: GetUrlHistoryResultUseCase

    @Before
    fun setUp() {
        useCase = GetUrlHistoryResultUseCase(repository)
    }

    @Test
    fun `GIVEN repository returns url list WHEN execute is called THEN return flow with url list`() = runBlocking {
        val urlList = listOf(
            ShortenedUrl(alias = "alias1", fullLink = "fullLink1", shortLink = "shortLink1"),
            ShortenedUrl(alias = "alias2", fullLink = "fullLink2", shortLink = "shortLink2"),
        )
        coEvery { repository.getShortenedUrls() } returns flowOf(urlList)

        val result = useCase.execute(Unit)

        assertEquals(urlList, result.first())
    }

    @Test
    fun `GIVEN repository returns empty list WHEN execute is called THEN return flow with empty list`() = runBlocking {
        coEvery { repository.getShortenedUrls() } returns flowOf(emptyList())

        val result = useCase.execute(Unit)

        assertEquals(0, result.first().size)
    }
}