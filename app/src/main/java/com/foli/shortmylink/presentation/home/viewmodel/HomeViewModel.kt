package com.foli.shortmylink.presentation.home.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.foli.shortmylink.domain.usecase.GetShortUrlResultUseCase
import com.foli.shortmylink.domain.usecase.GetUrlHistoryResultUseCase
import com.foli.shortmylink.presentation.home.action.HomeAction
import com.foli.shortmylink.presentation.home.effect.HomeEffect
import com.foli.shortmylink.presentation.home.effect.SnackBarType
import com.foli.shortmylink.presentation.home.mapper.ShortenedUrlToUIModelMapper
import com.foli.shortmylink.presentation.home.state.HomeState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class HomeViewModel(
    private val getShortUrlResultUseCase: GetShortUrlResultUseCase,
    private val getUrlHistoryResultUseCase: GetUrlHistoryResultUseCase,
    private val shortenedUrlToUIModelMapper: ShortenedUrlToUIModelMapper
) : ViewModel(), HomeAction {

    private val _state = MutableStateFlow<HomeState>(HomeState.Initial)
    val state = _state.asStateFlow()

    private val _effect = MutableSharedFlow<HomeEffect>()
    val effect = _effect.asSharedFlow()

    private fun getCurrentUiModel() = _state.value.ui

    override fun sendAction(action: HomeAction.Action) {
        viewModelScope.launch {
            when (action) {
                is HomeAction.Action.FetchUrlHistory -> {
                    handleFetchUrlHistory()
                }
                is HomeAction.Action.TypeURL -> {
                    handleTypeUrl(action)
                }
                is HomeAction.Action.ClickShortUrl -> {
                    handleClickShortUrl()
                }
            }
        }
    }

    private suspend fun handleFetchUrlHistory() {
        getUrlHistoryResultUseCase.execute(Unit).collectLatest { history ->
            _state.value =
                HomeState.Success(getCurrentUiModel().copy(historyList = history.map {
                    shortenedUrlToUIModelMapper.mapToUIModel(it)
                }))
        }
    }

    private fun handleTypeUrl(action: HomeAction.Action.TypeURL) {
        _state.value = HomeState.Success(getCurrentUiModel().copy(urlToShort = action.url))
    }

    private suspend fun handleClickShortUrl() {
        _state.value = HomeState.Loading(getCurrentUiModel())
        val shortenedUrl = getShortUrlResultUseCase.execute(getCurrentUiModel().urlToShort)

        shortenedUrl.getOrNull()?.let {
            _state.value = HomeState.Success(getCurrentUiModel().copy(urlToShort = ""))
            _effect.emit(HomeEffect.ShowSnackBar(SnackBarType.SHORT_LINK_SUCCESS))
        } ?: run {
            _state.value = HomeState.Success(getCurrentUiModel().copy(urlToShort = ""))
            _effect.emit(HomeEffect.ShowSnackBar(SnackBarType.SHORT_LINK_ERROR))
        }
    }
}