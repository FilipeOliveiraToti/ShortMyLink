package com.foli.shortmylink.data.local

import com.foli.shortmylink.data.local.model.ShortenedUrlLocal
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class ShortUrlLocalDataSource {

    private val shortenedUrls = MutableStateFlow<List<ShortenedUrlLocal>>(emptyList())

    fun getShortenedUrls() = shortenedUrls.asStateFlow()

    fun addShortenedUrl(shortenedUrl: ShortenedUrlLocal) {
        shortenedUrls.update {
            it + shortenedUrl
        }
    }
}