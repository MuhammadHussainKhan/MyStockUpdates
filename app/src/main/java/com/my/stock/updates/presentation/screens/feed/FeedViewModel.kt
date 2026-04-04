package com.my.stock.updates.presentation.screens.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.my.stock.updates.domain.model.Stock
import com.my.stock.updates.domain.repository.ConnectionState
import com.my.stock.updates.domain.repository.WebSocketRepository
import com.my.stock.updates.domain.usecase.ConnectFeedUseCase
import com.my.stock.updates.domain.usecase.DisconnectFeedUseCase
import com.my.stock.updates.domain.usecase.ObserveStocksUseCase
import com.my.stock.updates.presentation.screens.FlashType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.collections.isNotEmpty


@HiltViewModel
class FeedViewModel @Inject constructor(
    private val observeStocks: ObserveStocksUseCase,
    private val connectFeed: ConnectFeedUseCase,
    private val disconnectFeed: DisconnectFeedUseCase,
    private val repository: WebSocketRepository
) : ViewModel() {

    private val _state = MutableStateFlow(FeedState())
    val state: StateFlow<FeedState> = _state.asStateFlow()

    private val _effect = Channel<FeedEffect>(Channel.BUFFERED)
    val effect: Flow<FeedEffect> = _effect.receiveAsFlow()

    // Track previous prices for flash detection
    private var previousPrices = mapOf<String, Double>()

    init {
        collectStocks()
        collectConnectionState()
    }

    fun onIntent(intent: FeedIntent) {
        when (intent) {
            is FeedIntent.ToggleFeed -> toggleFeed()
            is FeedIntent.SelectStock -> viewModelScope.launch {
                _effect.send(FeedEffect.NavigateToDetail(intent.symbol))
            }
        }
    }

    private fun toggleFeed() {
        viewModelScope.launch {
            if (_state.value.isFeedRunning) {
                runCatching { disconnectFeed() }
                _state.update { it.copy(isFeedRunning = false) }
            } else {
                _state.update { it.copy(isFeedRunning = true) }
                runCatching { connectFeed() }
                    .onFailure { e ->
                        _state.update { it.copy(isFeedRunning = false) }
                        _effect.send(FeedEffect.ShowError(e.message ?: "Connection failed"))
                    }
            }
        }
    }

    private fun collectStocks() {
        viewModelScope.launch {
            observeStocks().collect { stocks ->
                val flashMap = buildFlashMap(stocks)
                _state.update { it.copy(stocks = stocks, flashMap = flashMap) }
                previousPrices = stocks.associate { it.symbol to it.price }
                // Clear flashes after 1 second
                if (flashMap.isNotEmpty()) {
                    delay(1000)
                    _state.update { it.copy(flashMap = emptyMap()) }
                }
            }
        }
    }

    private fun collectConnectionState() {
        viewModelScope.launch {
            repository.connectionState.collect { state ->
                _state.update { it.copy(connectionState = state) }
                if (state == ConnectionState.ERROR) {
                    _effect.send(FeedEffect.ShowError("WebSocket connection error"))
                    _state.update { it.copy(isFeedRunning = false) }
                }
            }
        }
    }

    private fun buildFlashMap(stocks: List<Stock>): Map<String, FlashType> {
        if (previousPrices.isEmpty()) return emptyMap()
        return stocks.mapNotNull { stock ->
            val prev = previousPrices[stock.symbol] ?: return@mapNotNull null
            when {
                stock.price > prev -> stock.symbol to FlashType.UP
                stock.price < prev -> stock.symbol to FlashType.DOWN
                else -> null
            }
        }.toMap()
    }

    override fun onCleared() {
        super.onCleared()
        viewModelScope.launch { disconnectFeed() }
    }
}
