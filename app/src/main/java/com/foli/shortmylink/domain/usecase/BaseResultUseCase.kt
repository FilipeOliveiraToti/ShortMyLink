package com.foli.shortmylink.domain.usecase

interface BaseResultUseCase<in P, out R> {
    suspend fun execute(params: P): Result<R>
}