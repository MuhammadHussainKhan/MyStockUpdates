package com.my.stock.updates.presentation.screens.feed

sealed class FeedIntent {
    object ToggleFeed : FeedIntent()
    data class SelectStock(val symbol: String) : FeedIntent()
}