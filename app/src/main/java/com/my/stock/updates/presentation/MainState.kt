package com.my.stock.updates.presentation

import com.my.stock.updates.domain.model.WebSocketMessage
import com.my.stock.updates.domain.repository.ConnectionState

data class MainState(
    val connectionState: ConnectionState = ConnectionState.IDLE,
    val messages: List<WebSocketMessage> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)