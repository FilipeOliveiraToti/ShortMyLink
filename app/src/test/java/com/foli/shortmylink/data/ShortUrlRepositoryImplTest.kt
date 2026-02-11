package com.foli.shortmylink.data

import com.foli.shortmylink.data.local.ShortUrlLocalDataSource
import com.foli.shortmylink.data.local.model.ShortenedUrlLocal
import com.foli.shortmylink.data.mapper.ShortenedUrlDtoToShortenedUrlLocalMapper
import com.foli.shortmylink.data.mapper.ShortenedUrlDtoToShortenedURLMapper
import com.foli.shortmylink.data.mapper.ShortenedUrlLocalToShortenedUrlMapper
import com.foli.shortmylink.data.mapper.UrlToUrlDTOMapper
import com.foli.shortmylink.data.remote.ShortnerAPI
import com.foli.shortmylink.data.remote.model.LinksDTO
import com.foli.shortmylink.data.remote.model.ShortenedUrlDTO
import com.foli.shortmylink.data.remote.model.UrlDTO
import com.foli.shortmylink.domain.models.ShortenedUrl
import io.mockk.coEvery
import io.mockk.coJustRun
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType
import okhttp3.ResponseBody
import okhttp3.ResponseBody.Companion.toResponseBody
import okhttp3.internal.http.RealResponseBody
import okio.BufferedSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class ShortUrlRepositoryImplTest {

    private lateinit var repository: ShortUrlRepositoryImpl

    private var api: ShortnerAPI = mockk()
    private var localDataSource: ShortUrlLocalDataSource = mockk()
    private val urlToUrlDTOMapper: UrlToUrlDTOMapper = mockk()
    private val shortenedUrlDtoToShortenedUrlLocalMapper: ShortenedUrlDtoToShortenedUrlLocalMapper = mockk()
    private val shortenedUrlDtoToShortenedURLMapper: ShortenedUrlDtoToShortenedURLMapper = mockk()
    private val shortenedUrlLocalToShortenedUrlMapper: ShortenedUrlLocalToShortenedUrlMapper = mockk()

    @Before
    fun setup() {
        repository = ShortUrlRepositoryImpl(
            remoteDataSource = api,
            localDataSource = localDataSource,
            urlToUrlDTOMapper = urlToUrlDTOMapper,
            shortenedUrlDtoToShortenedUrlLocalMapper = shortenedUrlDtoToShortenedUrlLocalMapper,
            shortenedUrlDtoToShortenedURLMapper = shortenedUrlDtoToShortenedURLMapper,
            shortenedUrlLocalToShortenedUrlMapper = shortenedUrlLocalToShortenedUrlMapper
        )
    }

    @Test
    fun `GIVEN Successful Response WHEN Short Url then return Success And Save Local`() = runBlocking {
        val url = "mock-url"
        val dto = ShortenedUrlDTO("alias", LinksDTO("short", url))
        val urlDto = UrlDTO(url)
        val urlLocal = ShortenedUrlLocal("alias", url, "short")
        val shortenedUrl = ShortenedUrl("alias", url, "short")

        coEvery { urlToUrlDTOMapper.mapToUrlDTO(url) } returns urlDto
        coEvery { shortenedUrlDtoToShortenedUrlLocalMapper.mapShortenedUrlLocal(dto) } returns urlLocal
        coEvery { shortenedUrlDtoToShortenedURLMapper.mapToShortenedURL(dto) } returns shortenedUrl
        coEvery { api.shortUrl(urlDto) } returns Response.success(dto)
        coJustRun { localDataSource.addShortenedUrl(any()) }

        val result = repository.shortUrl(url)

        coVerify { localDataSource.addShortenedUrl(any()) }
        assertTrue(result.isSuccess)
        assertEquals("alias", result.getOrNull()?.alias)
        assertEquals(url, result.getOrNull()?.fullLink)
        assertEquals("short", result.getOrNull()?.shortLink)
    }

    @Test
    fun `GIVEN call to short url WHEN error response THEN return failure`() = runBlocking {
        val url = "mock-url"
        val urlDto = UrlDTO(url)

        coEvery { api.shortUrl(urlDto) } returns Response.error(404, mockk(relaxed = true))
        coEvery { urlToUrlDTOMapper.mapToUrlDTO(url) } returns urlDto

        val result = repository.shortUrl(url)

        assertTrue(result.isFailure)
    }

    @Test
    fun `GIVEN call to short url WHEN throw error THEN return failure`() = runBlocking {
        val url = "mock-url"
        val urlDto = UrlDTO(url)

        coEvery { api.shortUrl(urlDto) } throws Exception("Network error")
        coEvery { urlToUrlDTOMapper.mapToUrlDTO(url) } returns urlDto

        val result = repository.shortUrl(url)

        assertTrue(result.isFailure)
        assertEquals("Network error", result.exceptionOrNull()?.message)
    }

    @Test
    fun `GIVEN call to getShortenedUrls when local data source returns data THEN return flow with mapped data`() = runBlocking {
        val list = listOf(ShortenedUrlLocal("alias", "fullLink", "shortLink"))
        coEvery { localDataSource.getShortenedUrls() } returns MutableStateFlow(list) as StateFlow<List<ShortenedUrlLocal>>
        every { shortenedUrlLocalToShortenedUrlMapper.mapToShortenedURL(any()) } returns ShortenedUrl("alias", "fullLink", "shortLink")

        val response = repository.getShortenedUrls()

        val result = response.first()
        assertEquals(1, result.size)
    }
}
