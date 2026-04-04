package com.my.stock.updates.domain.repository

import com.my.stock.updates.domain.model.Stock
import com.my.stock.updates.domain.model.WebSocketMessage
import kotlinx.coroutines.flow.Flow

interface WebSocketRepository {
    val stocks: Flow<List<Stock>>

    val connectionState: Flow<ConnectionState>
    suspend fun connect()
    suspend fun disconnect()
    suspend fun sendMessage(message: String)

}

enum class ConnectionState {
    IDLE, CONNECTING, CONNECTED, DISCONNECTED, ERROR
}