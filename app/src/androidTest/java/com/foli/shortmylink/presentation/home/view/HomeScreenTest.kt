package com.foli.shortmylink.presentation.home.view

import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.foli.shortmylink.presentation.home.action.HomeAction
import com.foli.shortmylink.presentation.home.model.HomeTestTags
import com.foli.shortmylink.presentation.home.model.HomeUIModel
import com.foli.shortmylink.presentation.home.model.HomeUrlInfoUIModel
import com.foli.shortmylink.presentation.home.state.HomeState
import junit.framework.TestCase.assertEquals
import org.junit.Rule
import org.junit.Test

class HomeScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun givenEmptyHistory_whenScreenLoads_thenShowEmptyStateMessage() {
        val emptyState = HomeState.Success(
            ui = HomeUIModel(historyList = emptyList(), urlToShort = "")
        )

        composeTestRule.setContent {
            HomeScreenContent(
                state = emptyState,
                snackBarHostState = SnackbarHostState(),
                sendAction = {}
            )
        }

        composeTestRule.onNodeWithTag(HomeTestTags.EMPTY_STATE_TEXT)
            .assertIsDisplayed()

        composeTestRule.onNodeWithTag(HomeTestTags.HISTORY_LIST)
            .assertDoesNotExist()
    }

    @Test
    fun givenHistoryList_whenScreenLoads_thenShowListItems() {
        val historyItem = HomeUrlInfoUIModel(
            alias = "teste",
            originalUrl = "mock-url",
            shortenedUrl = "mock-short"
        )
        val successState = HomeState.Success(
            ui = HomeUIModel(historyList = listOf(historyItem), urlToShort = "")
        )

        composeTestRule.setContent {
            HomeScreenContent(
                state = successState,
                snackBarHostState = SnackbarHostState(),
                sendAction = {}
            )
        }

        composeTestRule.onNodeWithTag(HomeTestTags.HISTORY_LIST).assertIsDisplayed()

        composeTestRule.onNodeWithText("mock-short").assertIsDisplayed()
    }

    @Test
    fun givenLoadingState_whenScreenLoads_thenShowProgressIndicatorAndDisableInputs() {
        val loadingState = HomeState.Loading(
            ui = HomeUIModel(urlToShort = "mock-url")
        )

        composeTestRule.setContent {
            HomeScreenContent(
                state = loadingState,
                snackBarHostState = SnackbarHostState(),
                sendAction = {}
            )
        }

        composeTestRule.onNodeWithTag(HomeTestTags.LOADING_INDICATOR).assertIsDisplayed()

        composeTestRule.onNodeWithTag(HomeTestTags.SEND_BUTTON).assertIsNotEnabled()
    }

    @Test
    fun whenUserTypesUrl_thenSendActionTypeUrlIsCalled() {
        var capturedAction: HomeAction.Action? = null
        val initialState = HomeState.Success(HomeUIModel())

        composeTestRule.setContent {
            HomeScreenContent(
                state = initialState,
                snackBarHostState = SnackbarHostState(),
                sendAction = { action -> capturedAction = action }
            )
        }

        val textToType = "www.teste.com"
        composeTestRule.onNodeWithTag(HomeTestTags.INPUT_FIELD).performTextInput(textToType)

        val action = capturedAction as HomeAction.Action.TypeURL
        assertEquals(textToType, action.url)
    }

    @Test
    fun whenUserClicksSend_thenSendActionClickShortUrlIsCalled() {
        var capturedAction: HomeAction.Action? = null
        val initialState = HomeState.Success(HomeUIModel(urlToShort = "algo"))

        composeTestRule.setContent {
            HomeScreenContent(
                state = initialState,
                snackBarHostState = SnackbarHostState(),
                sendAction = { action -> capturedAction = action }
            )
        }

        composeTestRule.onNodeWithTag(HomeTestTags.SEND_BUTTON).performClick()

        assertEquals(HomeAction.Action.ClickShortUrl, capturedAction)
    }
}