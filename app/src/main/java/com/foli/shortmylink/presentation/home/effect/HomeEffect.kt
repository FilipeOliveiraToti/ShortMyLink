package com.foli.shortmylink.presentation.home.effect

import androidx.annotation.StringRes
import com.foli.shortmylink.R

sealed class HomeEffect {
    data class ShowSnackBar(val snackBarType: SnackBarType) : HomeEffect()
}

enum class SnackBarType(@param:StringRes val message: Int){
    SHORT_LINK_SUCCESS(R.string.short_link_success),
    SHORT_LINK_ERROR(R.string.short_link_error)
}