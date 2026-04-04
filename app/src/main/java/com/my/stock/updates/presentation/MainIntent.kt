package com.my.stock.updates.presentation

import com.my.stock.updates.domain.model.WebSocketMessage
import com.my.stock.updates.domain.repository.ConnectionState

sealed class MainIntent {
    object  Connect : MainIntent()
    object Disconnect : MainIntent()
}