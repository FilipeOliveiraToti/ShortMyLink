package com.foli.shortmylink.presentation.home.model

data class HomeUIModel(
    var urlToShort: String = "",
    var historyList: List<HomeUrlInfoUIModel> = emptyList()
)

data class HomeUrlInfoUIModel(
    val alias: String,
    val originalUrl: String,
    val shortenedUrl: String,
)