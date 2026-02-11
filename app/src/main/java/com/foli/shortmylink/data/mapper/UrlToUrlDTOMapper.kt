package com.foli.shortmylink.data.mapper

import com.foli.shortmylink.data.remote.model.UrlDTO

class UrlToUrlDTOMapper {
    fun mapToUrlDTO(url: String): UrlDTO {
        return UrlDTO(url)
    }
}