package com.my.stock.updates.presentation.screens.feed

import com.my.stock.updates.domain.model.Stock
import com.my.stock.updates.domain.repository.ConnectionState
import com.my.stock.updates.presentation.screens.FlashType

data class FeedState(
    val stocks: List<Stock> = emptyList(),
    val connectionState: ConnectionState = ConnectionState.IDLE,
    val isFeedRunning: Boolean = false,
    val flashMap: Map<String, FlashType> = emptyMap()   // symbol -> flash color
)