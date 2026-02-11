package com.foli.shortmylink.presentation.home.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.foli.shortmylink.domain.models.ShortenedUrl
import com.foli.shortmylink.domain.usecase.GetShortUrlResultUseCase
import com.foli.shortmylink.domain.usecase.GetUrlHistoryResultUseCase
import com.foli.shortmylink.presentation.home.action.HomeAction
import com.foli.shortmylink.presentation.home.effect.HomeEffect
import com.foli.shortmylink.presentation.home.effect.SnackBarType
import com.foli.shortmylink.presentation.home.mapper.ShortenedUrlToUIModelMapper
import com.foli.shortmylink.presentation.home.model.HomeUrlInfoUIModel
import com.foli.shortmylink.presentation.home.state.HomeState
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import kotlin.test.assertTrue

@ExperimentalCoroutinesApi
class HomeViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    private var getShortUrlResultUseCase: GetShortUrlResultUseCase = mockk()

    private var getUrlHistoryResultUseCase: GetUrlHistoryResultUseCase = mockk()

    private var shortenedUrlToUIModelMapper: ShortenedUrlToUIModelMapper= mockk()

    private lateinit var viewModel: HomeViewModel

    @Before
    fun setUp() {
        viewModel = HomeViewModel(
            getShortUrlResultUseCase,
            getUrlHistoryResultUseCase,
            shortenedUrlToUIModelMapper
        )
    }

    @Test
    fun `GIVEN FetchUrlHistory action WHEN sendAction is called THEN should update state with history`() =
        runTest {
            val urlInfoUiModel = HomeUrlInfoUIModel("alias", "full", "short")
            val modelList = listOf(ShortenedUrl("alias", "shortLink", "fullLink"))
            coEvery { getUrlHistoryResultUseCase.execute(Unit) } returns flowOf(modelList)
            coEvery { shortenedUrlToUIModelMapper.mapToUIModel(any()) } returns urlInfoUiModel

            viewModel.sendAction(HomeAction.Action.FetchUrlHistory)
            advanceUntilIdle()

            val state = viewModel.state.value
            assertTrue(state is HomeState.Success)
            assertEquals(state.ui.historyList.size, 1)
        }

    @Test
    fun `GIVEN TypeURL action WHEN sendAction is called THEN should update state with url`() {
        val url = "mock-url"

        viewModel.sendAction(HomeAction.Action.TypeURL(url))

        val state = viewModel.state.value as HomeState.Success
        assertEquals(url, state.ui.urlToShort)
    }

    @Test
    fun `GIVEN ClickShortUrl with success WHEN sendAction is called THEN should emit success info`() = runTest {
        val url = "mock-url"
        coEvery { getShortUrlResultUseCase.execute(url) } returns Result.success(ShortenedUrl("alias", "shortLink", "fullLink"))

        val effects = mutableListOf<HomeEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.effect.toList(effects)
        }

        viewModel.sendAction(HomeAction.Action.TypeURL(url))
        advanceUntilIdle()
        viewModel.sendAction(HomeAction.Action.ClickShortUrl)

        val state = viewModel.state.value
        assertTrue(state is HomeState.Success)
        assertEquals(HomeEffect.ShowSnackBar(SnackBarType.SHORT_LINK_SUCCESS), effects.first())
    }

    @Test
    fun `GIVEN ClickShortUrl with error WHEN sendAction is called THEN should emit error effect`() = runTest {
        val url = "mock-url"
        coEvery { getShortUrlResultUseCase.execute(url) } returns Result.failure(Exception())

        val effects = mutableListOf<HomeEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.effect.toList(effects)
        }

        viewModel.sendAction(HomeAction.Action.TypeURL(url))
        advanceUntilIdle()
        viewModel.sendAction(HomeAction.Action.ClickShortUrl)

        val state = viewModel.state.value
        assertTrue(state is HomeState.Success)
        assertEquals(HomeEffect.ShowSnackBar(SnackBarType.SHORT_LINK_ERROR), effects.first())
    }
}

@ExperimentalCoroutinesApi
class MainDispatcherRule(
    val testDispatcher: TestDispatcher = UnconfinedTestDispatcher()
) : TestWatcher() {
    override fun starting(description: Description) {
        Dispatchers.setMain(testDispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}