package com.my.stock.updates.presentation.screens.feed

sealed class FeedEffect {
    data class NavigateToDetail(val symbol: String) : FeedEffect()
    data class ShowError(val message: String) : FeedEffect()
}