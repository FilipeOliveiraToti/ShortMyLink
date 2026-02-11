package com.foli.shortmylink.data.remote.model

import com.google.gson.annotations.SerializedName

data class ShortenedUrlDTO(
    @SerializedName("alias") val alias: String?,
    @SerializedName("_links") val links: LinksDTO?
)

data class LinksDTO(
    @SerializedName("short") val short: String?,
    @SerializedName("self") val full: String?
)
