package com.my.stock.updates.presentation

sealed class MainEffect {
    data class ShowToast(val message: String) : MainEffect()
    object NavigateToError : MainEffect()
}