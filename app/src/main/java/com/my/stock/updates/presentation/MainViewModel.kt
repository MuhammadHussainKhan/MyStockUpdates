package com.my.stock.updates.presentation

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.my.stock.updates.domain.repository.ConnectionState
import com.my.stock.updates.domain.repository.WebSocketRepository
import com.my.stock.updates.domain.usecase.ConnectWebSocketUseCase
import com.my.stock.updates.domain.usecase.DisconnectWebSocketUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val connectWebSocketUseCase: ConnectWebSocketUseCase,
    private val disconnectWebSocketUseCase: DisconnectWebSocketUseCase,
    private val repository: WebSocketRepository
) : ViewModel() {
    private val TAG = "MainViewModel"
    private val _state = MutableStateFlow(MainState())
    val state: StateFlow<MainState> = _state.asStateFlow()

    private val _effect = Channel<MainEffect>(Channel.BUFFERED)
    val effect: Flow<MainEffect> = _effect.receiveAsFlow()

    init {
        observeMessages()
        observeConnectionState()
        onIntent(MainIntent.Connect)
    }

    fun onIntent(intent: MainIntent) {
        when (intent) {
            is MainIntent.Connect -> connect()
            is MainIntent.Disconnect -> disconnect()
        }
    }

    private fun connect() {
        Log.d(TAG, "connect: ")
        viewModelScope.launch {
            runCatching {
                Log.d(TAG, "connect: runCatching")
                connectWebSocketUseCase()
            }
                .onFailure { error ->
                    _state.update { it.copy(error = error.message) }
                    _effect.send(MainEffect.ShowToast("Connection failed: ${error.message}"))
                }
        }
    }

    private fun disconnect() {
        viewModelScope.launch {
            runCatching { disconnectWebSocketUseCase() }
                .onFailure { error ->
                    _state.update { it.copy(error = error.message) }
                }
        }
    }


    private fun observeMessages() {
        /*viewModelScope.launch {
            repository.messages.collect { message ->
                _state.update { it.copy(messages = it.messages + message) }
            }
        }*/
    }

    private fun observeConnectionState() {
        viewModelScope.launch {
            repository.connectionState.collect { connectionState ->
                _state.update { it.copy(connectionState = connectionState) }
                if (connectionState == ConnectionState.ERROR) {
                    _effect.send(MainEffect.ShowToast("Connection error!"))
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        viewModelScope.launch { disconnectWebSocketUseCase() }
    }
}