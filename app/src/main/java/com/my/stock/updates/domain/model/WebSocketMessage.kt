package com.my.stock.updates.domain.model

data class WebSocketMessage(
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)