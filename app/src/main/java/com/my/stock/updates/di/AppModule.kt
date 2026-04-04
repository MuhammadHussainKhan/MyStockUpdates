package com.my.stock.updates.di


import com.my.stock.updates.data.repository.WebSocketRepositoryImpl
import com.my.stock.updates.data.websocket.WebSocketClient
import com.my.stock.updates.domain.repository.WebSocketRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    @Provides
    @Singleton
    fun provideWebSocketClient(okHttpClient: OkHttpClient): WebSocketClient =
        WebSocketClient(okHttpClient)

    @Provides
    @Singleton
    fun provideWebSocketRepository(client: WebSocketClient): WebSocketRepository =
        WebSocketRepositoryImpl(client)
}
