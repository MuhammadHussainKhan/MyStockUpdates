package com.my.stock.updates.domain.usecase

import com.my.stock.updates.domain.model.Stock
import com.my.stock.updates.domain.repository.WebSocketRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveStocksUseCase @Inject constructor(
    private val repository: WebSocketRepository
) {
    operator fun invoke(): Flow<List<Stock>> = repository.stocks
}

class ConnectFeedUseCase @Inject constructor(
    private val repository: WebSocketRepository
) {
    suspend operator fun invoke() = repository.connect()
}

class DisconnectFeedUseCase @Inject constructor(
    private val repository: WebSocketRepository
) {
    suspend operator fun invoke() = repository.disconnect()
}

class GetStockUseCase @Inject constructor(
    private val repository: WebSocketRepository
) {
    operator fun invoke(symbol: String): Stock? = repository.getStock(symbol)
}