package com.my.stock.updates.data.repository

import android.util.Log
import com.my.stock.updates.data.websocket.WebSocketClient
import com.my.stock.updates.domain.model.WebSocketMessage
import com.my.stock.updates.domain.repository.ConnectionState
import com.my.stock.updates.domain.repository.WebSocketRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject

class WebSocketRepositoryImpl @Inject constructor(
    private val client: WebSocketClient
) : WebSocketRepository {
    companion object {
        private const val WS_URL = "wss://ws.postman-echo.com/raw"
    }
    override val messages: Flow<WebSocketMessage> = client.messages
    override val connectionState: Flow<ConnectionState> = client.connectionState
    private val TAG = "WebSocketRepositoryImpl"
    override suspend fun connect() {
        Log.d(TAG, "connect: function ")
        withContext(Dispatchers.IO) { client.connect(WS_URL) }
    }

    override suspend fun disconnect() {
        withContext(Dispatchers.IO) { client.disconnect() }
    }

    override suspend fun sendMessage(message: String) {
        withContext(Dispatchers.IO) { client.sendMessage(message) }
    }

}