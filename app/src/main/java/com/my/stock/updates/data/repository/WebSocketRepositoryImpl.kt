package com.my.stock.updates.data.repository

import android.util.Log
import com.my.stock.updates.data.websocket.WebSocketClient
import com.my.stock.updates.domain.model.INITIAL_PRICES
import com.my.stock.updates.domain.model.STOCK_DESCRIPTIONS
import com.my.stock.updates.domain.model.Stock
import com.my.stock.updates.domain.model.WebSocketMessage
import com.my.stock.updates.domain.repository.ConnectionState
import com.my.stock.updates.domain.repository.WebSocketRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import javax.inject.Inject
import kotlin.random.Random

class WebSocketRepositoryImpl @Inject constructor(
    private val client: WebSocketClient
) : WebSocketRepository {
    companion object {
        private const val WS_URL = "wss://ws.postman-echo.com/raw"
    }

    private val TAG = "WebSocketRepositoryImpl"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var tickerJob: Job? = null
    private var echoJob: Job? = null

    // Map of symbol -> Stock (mutable internal state)
    private val _stockMap = MutableStateFlow<Map<String, Stock>>(buildInitialStocks())

    override val stocks: Flow<List<Stock>> = _stockMap.map { map ->
        map.values.sortedByDescending { it.price }
    }

    override val connectionState: Flow<ConnectionState> = client.connectionState

    override suspend fun connect() = withContext(Dispatchers.IO) {
        client.connect(WS_URL)
        startEchoCollector()
        startPriceTicker()
    }

    override suspend fun disconnect() = withContext(Dispatchers.IO) {
        tickerJob?.cancel()
        echoJob?.cancel()
        client.disconnect()
    }

    override suspend fun sendMessage(message: String) {
        withContext(Dispatchers.IO) { client.send(message) }
    }

    // Every 2 seconds, send a price update for each symbol
    private fun startPriceTicker() {
        tickerJob?.cancel()
        tickerJob = scope.launch {
            // Wait for connection
            delay(500)
            while (true) {
                val currentMap = _stockMap.value
                currentMap.keys.forEach { symbol ->
                    val current = currentMap[symbol] ?: return@forEach
                    val delta = (Random.nextDouble() - 0.48) * current.price * 0.01
                    val newPrice = maxOf(0.01, current.price + delta)
                    val payload = JSONObject().apply {
                        put("symbol", symbol)
                        put("price", String.format("%.2f", newPrice))
                    }.toString()
                    client.send(payload)
                    Log.d(TAG, "startPriceTicker: sent: $payload")
                }
                delay(2000)
            }
        }
    }

    // Collect echoed messages and update stock map
    private fun startEchoCollector() {
        Log.d(TAG, "startEchoCollector: ")
        echoJob?.cancel()
        echoJob = scope.launch {
            client.messages.collect { raw ->
                Log.d(TAG, "startEchoCollector: Received: ${raw}")
                try {
                    val json = JSONObject(raw)
                    val symbol = json.getString("symbol")
                    val price = json.getDouble("price")
                    _stockMap.update { map ->
                        val existing = map[symbol] ?: return@update map
                        map + (symbol to existing.copy(
                            previousPrice = existing.price,
                            price = price
                        ))
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "startEchoCollector: Error.", )
                    e.printStackTrace()
                }
            }
        }
    }

    private fun buildInitialStocks(): Map<String, Stock> =
        INITIAL_PRICES.mapValues { (symbol, price) ->
            Stock(
                symbol = symbol,
                price = price,
                previousPrice = price,
                description = STOCK_DESCRIPTIONS[symbol] ?: "No description available."
            )
        }

}