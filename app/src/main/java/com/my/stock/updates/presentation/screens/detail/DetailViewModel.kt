package com.my.stock.updates.presentation.screens.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.my.stock.updates.domain.repository.WebSocketRepository
import com.my.stock.updates.domain.usecase.ObserveStocksUseCase
import com.my.stock.updates.presentation.screens.FlashType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class DetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val observeStocks: ObserveStocksUseCase,
    private val repository: WebSocketRepository
) : ViewModel() {

    // Retrieved from nav arg OR deep link
    private val symbol: String = checkNotNull(savedStateHandle["symbol"])

    private val _state = MutableStateFlow(DetailState())
    val state: StateFlow<DetailState> = _state.asStateFlow()

    private var previousPrice: Double? = null

    init {
        // Seed with current data immediately
        repository.getStock(symbol)?.let { stock ->
            _state.update { it.copy(stock = stock) }
            previousPrice = stock.price
        }
        collectUpdates()
        collectConnection()
    }

    private fun collectUpdates() {
        viewModelScope.launch {
            observeStocks().collect { stocks ->
                val stock = stocks.find { it.symbol == symbol } ?: return@collect
                val flash = when {
                    previousPrice == null -> null
                    stock.price > previousPrice!! -> FlashType.UP
                    stock.price < previousPrice!! -> FlashType.DOWN
                    else -> null
                }
                previousPrice = stock.price
                _state.update { it.copy(stock = stock, flashType = flash) }
                if (flash != null) {
                    delay(1000)
                    _state.update { it.copy(flashType = null) }
                }
            }
        }
    }

    private fun collectConnection() {
        viewModelScope.launch {
            repository.connectionState.collect { cs ->
                _state.update { it.copy(connectionState = cs) }
            }
        }
    }
}
