package com.foli.shortmylink.presentation.home.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.foli.shortmylink.R
import com.foli.shortmylink.presentation.home.action.HomeAction
import com.foli.shortmylink.presentation.home.effect.HomeEffect
import com.foli.shortmylink.presentation.home.model.HomeUIModel
import com.foli.shortmylink.presentation.home.model.HomeUrlInfoUIModel
import com.foli.shortmylink.presentation.home.state.HomeState
import com.foli.shortmylink.presentation.home.viewmodel.HomeViewModel
import kotlinx.coroutines.flow.collectLatest
import org.koin.compose.viewmodel.koinViewModel
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.foli.shortmylink.presentation.home.model.HomeTestTags

@Composable
fun HomeScreen(
    homeViewModel: HomeViewModel = koinViewModel()
) {
    LaunchedEffect(Unit) {
        homeViewModel.sendAction(HomeAction.Action.FetchUrlHistory)
    }

    val state = homeViewModel.state.collectAsStateWithLifecycle()
    val snackBarHostState = remember { SnackbarHostState() }

    val resources = LocalResources.current

    LaunchedEffect(Unit) {
        homeViewModel.effect.collectLatest {
            when(it){
                is HomeEffect.ShowSnackBar -> {
                    snackBarHostState.showSnackbar(
                        message = resources.getString(it.snackBarType.message)
                    )
                }
            }
        }
    }

    HomeScreenContent(
        state.value,
        snackBarHostState,
        homeViewModel::sendAction)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreenContent(
    state: HomeState,
    snackBarHostState: SnackbarHostState,
    sendAction: (action: HomeAction.Action) -> Unit,
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackBarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Short my Link",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        bottomBar = {
            InputUrlBottomBar(state, sendAction)
        }
    ) { paddingValues ->
        if (state.ui.historyList.isEmpty()){
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(16.dp)
                        .testTag(HomeTestTags.EMPTY_STATE_TEXT),
                    textAlign = TextAlign.Center,
                    text = stringResource(R.string.no_history_hint),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .padding(paddingValues)
                    .testTag(HomeTestTags.HISTORY_LIST)
            ) {
                items(state.ui.historyList){
                    ShortenedLinkItemCard(it)
                }
            }
        }
    }
}

@Composable
private fun InputUrlBottomBar(
    state: HomeState,
    sendAction: (HomeAction.Action) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .background(MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Spacer(Modifier.height(8.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(Modifier.height(16.dp))
            TextField(
                modifier = Modifier
                    .weight(1F)
                    .testTag(HomeTestTags.INPUT_FIELD),
                value = state.ui.urlToShort,
                enabled = state !is HomeState.Loading,
                onValueChange = {
                    sendAction(HomeAction.Action.TypeURL(it))
                }
            )
            Spacer(Modifier.width(8.dp))
            FilledIconButton(
                modifier = Modifier.testTag(HomeTestTags.SEND_BUTTON),
                enabled = state !is HomeState.Loading,
                onClick = {
                    sendAction(HomeAction.Action.ClickShortUrl)
                }
            ) {
                if (state is HomeState.Loading) {
                    CircularProgressIndicator(modifier = Modifier.testTag(HomeTestTags.LOADING_INDICATOR))
                } else {
                    Icon(
                        painter = painterResource(R.drawable.ic_send),
                        contentDescription = null
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun ShortenedLinkItemCard(
    model: HomeUrlInfoUIModel,
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Column(
            Modifier.padding(
                horizontal = 16.dp,
                vertical = 8.dp
            )
        ) {
            Text(
                text = model.shortenedUrl,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 3,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = model.originalUrl,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2
            )
        }
    }
}

@Preview
@Composable
fun HomeScreenContentPreview() {
    HomeScreenContent(
        HomeState.Success(
            ui = HomeUIModel(
                urlToShort = "https://www.google.com",
                historyList = listOf(
                    HomeUrlInfoUIModel(
                        alias = "google",
                        originalUrl = "https://www.google.com",
                        shortenedUrl = "https://short.link",
                    )
                )
            )
        ),
        SnackbarHostState()
    ) {}
}