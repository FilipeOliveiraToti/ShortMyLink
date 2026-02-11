package com.foli.shortmylink.presentation.home.state

import com.foli.shortmylink.presentation.home.model.HomeUIModel

sealed class HomeState(
    open val ui: HomeUIModel = HomeUIModel()
) {
    data object Initial : HomeState()
    data class Loading(override val ui: HomeUIModel) : HomeState(ui)
    data class Success(override val ui: HomeUIModel) : HomeState(ui)
}