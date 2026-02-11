package com.foli.shortmylink.presentation.home.action

fun interface HomeAction {
    fun sendAction(action: Action)

    sealed class Action {
        data object FetchUrlHistory : Action()
        data class TypeURL(val url: String) : Action()
        data object ClickShortUrl : Action()
    }
}