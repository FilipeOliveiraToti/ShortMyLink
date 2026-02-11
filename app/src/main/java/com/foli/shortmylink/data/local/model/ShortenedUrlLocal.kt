package com.foli.shortmylink.data.local.model

data class ShortenedUrlLocal(
    val alias: String,
    val originalUrl: String,
    val shortenedUrl: String
)