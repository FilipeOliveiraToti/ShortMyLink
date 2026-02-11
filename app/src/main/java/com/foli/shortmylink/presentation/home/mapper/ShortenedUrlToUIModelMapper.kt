package com.foli.shortmylink.presentation.home.mapper

import com.foli.shortmylink.domain.models.ShortenedUrl
import com.foli.shortmylink.presentation.home.model.HomeUrlInfoUIModel

class ShortenedUrlToUIModelMapper {

    fun mapToUIModel(shortenedUrl: ShortenedUrl): HomeUrlInfoUIModel {
        return HomeUrlInfoUIModel(
            alias = shortenedUrl.alias,
            originalUrl = shortenedUrl.fullLink,
            shortenedUrl = shortenedUrl.shortLink
        )
    }
}