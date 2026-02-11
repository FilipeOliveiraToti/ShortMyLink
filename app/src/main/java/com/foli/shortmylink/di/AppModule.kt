package com.foli.shortmylink.di

import com.foli.shortmylink.data.ShortUrlRepositoryImpl
import com.foli.shortmylink.data.local.ShortUrlLocalDataSource
import com.foli.shortmylink.data.mapper.ShortenedUrlDtoToShortenedURLMapper
import com.foli.shortmylink.data.mapper.ShortenedUrlDtoToShortenedUrlLocalMapper
import com.foli.shortmylink.data.mapper.ShortenedUrlLocalToShortenedUrlMapper
import com.foli.shortmylink.data.mapper.UrlToUrlDTOMapper
import com.foli.shortmylink.data.remote.RetrofitManager
import com.foli.shortmylink.data.remote.ShortnerAPI
import com.foli.shortmylink.domain.repository.ShortUrlRepository
import com.foli.shortmylink.domain.usecase.GetShortUrlResultUseCase
import com.foli.shortmylink.domain.usecase.GetUrlHistoryResultUseCase
import com.foli.shortmylink.presentation.home.mapper.ShortenedUrlToUIModelMapper
import com.foli.shortmylink.presentation.home.viewmodel.HomeViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    //Data Layer
    single { ShortUrlLocalDataSource() }
    single { ShortenedUrlDtoToShortenedUrlLocalMapper() }
    single { ShortenedUrlDtoToShortenedURLMapper() }
    single { ShortenedUrlLocalToShortenedUrlMapper() }
    single { UrlToUrlDTOMapper() }
    single<ShortnerAPI> {
        RetrofitManager.getInstance().create(ShortnerAPI::class.java)
    }
    single<ShortUrlRepository> {
        ShortUrlRepositoryImpl(
            remoteDataSource = get(),
            localDataSource = get(),
            urlToUrlDTOMapper = get(),
            shortenedUrlDtoToShortenedUrlLocalMapper = get(),
            shortenedUrlDtoToShortenedURLMapper = get(),
            shortenedUrlLocalToShortenedUrlMapper = get()
        )
    }

    //Domain Layer
    single { GetShortUrlResultUseCase(get()) }
    single { GetUrlHistoryResultUseCase(get()) }

    //Presentation Layer
    single { ShortenedUrlToUIModelMapper() }
    viewModel {
        HomeViewModel(
            getShortUrlResultUseCase = get(),
            getUrlHistoryResultUseCase = get(),
            shortenedUrlToUIModelMapper = get()
        )
    }
}