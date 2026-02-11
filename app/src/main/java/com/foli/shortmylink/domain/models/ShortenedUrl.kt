package com.foli.shortmylink.domain.models

data class ShortenedUrl(
    val alias: String,
    val fullLink: String,
    val shortLink: String
)