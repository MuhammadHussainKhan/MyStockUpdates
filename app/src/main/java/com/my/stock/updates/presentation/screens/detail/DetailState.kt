package com.my.stock.updates.presentation.screens.detail

import com.my.stock.updates.domain.model.Stock
import com.my.stock.updates.domain.repository.ConnectionState
import com.my.stock.updates.presentation.screens.FlashType


data class DetailState(
    val stock: Stock? = null,
    val connectionState: ConnectionState = ConnectionState.IDLE,
    val flashType: FlashType? = null
)