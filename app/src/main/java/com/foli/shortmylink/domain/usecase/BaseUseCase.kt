package com.foli.shortmylink.domain.usecase

interface BaseUseCase<in P, out R> {
    suspend fun execute(params: P): R
}