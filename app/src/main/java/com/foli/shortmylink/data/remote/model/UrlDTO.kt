package com.foli.shortmylink.data.remote.model

import com.google.gson.annotations.SerializedName

data class UrlDTO(
    @SerializedName("url") val url: String?
)