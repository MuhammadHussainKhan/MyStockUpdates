package com.my.stock.updates.domain.usecase

import com.my.stock.updates.domain.repository.WebSocketRepository
import javax.inject.Inject

class DisconnectWebSocketUseCase @Inject constructor(
    private val repository: WebSocketRepository
) {
    suspend operator fun invoke() = repository.disconnect()
}