package com.my.stock.updates.presentation.screens.feed

import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.my.stock.updates.Greeting
import com.my.stock.updates.domain.model.Stock
import com.my.stock.updates.domain.repository.ConnectionState
import com.my.stock.updates.presentation.screens.FlashType
import com.my.stock.updates.ui.theme.MyStockupdatesTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(
    state: FeedState = FeedState(),
    onIntent: (FeedIntent) -> Unit= {},
    effect: Flow<FeedEffect> = emptyFlow(),
) {

    // Handle one-time effects
    LaunchedEffect(Unit) {
        effect.collect { effect ->
            when (effect) {
                is FeedEffect.NavigateToDetail -> {
                    // Navigation handled inside NavGraph via onIntent
                   onIntent.invoke(FeedIntent.SelectStock(effect.symbol))
                }
                is FeedEffect.ShowError -> {
                  /*  Toast.makeText(
                        Locale.current,
                        effect.message,
                        Toast.LENGTH_SHORT
                    ).show()*/
                }
            }
        }
    }
    Scaffold(
        topBar = {
            FeedTopBar(
                connectionState = state.connectionState,
                isFeedRunning = state.isFeedRunning,
                onToggle = { onIntent(FeedIntent.ToggleFeed) }
            )
        },
        containerColor = Color(0xFF0D0D0F)
    ) { padding ->
        if (state.stocks.isEmpty()) {
            EmptyFeedPlaceholder(
                isFeedRunning = state.isFeedRunning,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                item {
                    Text(
                        text = "MARKETS",
                        color = Color(0xFF5A5A6E),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
                this.items(
                    items = state.stocks,
                    key = { it.symbol }
                ) { stock ->
                    StockRow(
                        stock = stock,
                        flashType = state.flashMap[stock.symbol],
                        onClick = { onIntent(FeedIntent.SelectStock(stock.symbol)) }
                    )
                }
                item { Spacer(modifier = Modifier.height(8.dp)) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FeedTopBar(
    connectionState: ConnectionState,
    isFeedRunning: Boolean,
    onToggle: () -> Unit
) {
    TopAppBar(
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Connection dot
                val dotColor = when (connectionState) {
                    ConnectionState.CONNECTED -> Color(0xFF00D68F)
                    ConnectionState.CONNECTING -> Color(0xFFFFC107)
                    ConnectionState.ERROR -> Color(0xFFFF4757)
                    else -> Color(0xFFFF4757)
                }
                val connectionText = when (connectionState) {
                    ConnectionState.CONNECTED -> "Connected"
                    ConnectionState.CONNECTING -> "Connecting…"
                    else -> "Disconnected"
                }
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = connectionText,
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp,
                    color = Color.White,
                    letterSpacing = (-0.5).sp
                )
            }
        },
        actions = {
            val btnColor = if (isFeedRunning) Color(0xFF2A2A35) else Color(0xFF00D68F)
            val btnText = if (isFeedRunning) "Stop" else "Start"
            val btnTextColor = if (isFeedRunning) Color(0xFFFF4757) else Color(0xFF0D0D0F)

            Box(
                modifier = Modifier
                    .padding(end = 16.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(btnColor)
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 18.dp, vertical = 8.dp)
            ) {
                Text(
                    text = btnText,
                    color = btnTextColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color(0xFF0D0D0F)
        )
    )
}

@Composable
private fun StockRow(
    stock: Stock,
    flashType: FlashType?,
    onClick: () -> Unit
) {
    val flashColor = when (flashType) {
        FlashType.UP -> Color(0xFF00D68F).copy(alpha = 0.15f)
        FlashType.DOWN -> Color(0xFFFF4757).copy(alpha = 0.15f)
        null -> Color.Transparent
    }

    val animatedBg by animateColorAsState(
        targetValue = flashColor,
        animationSpec = tween(durationMillis = 300),
        label = "flash"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF16161C))
            .background(animatedBg)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Symbol badge
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF1E1E28))
        ) {
            Text(
                text = stock.symbol.take(2),
                color = Color(0xFF8B8B9E),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        // Symbol + description stub
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stock.symbol,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                letterSpacing = 0.5.sp
            )
            Text(
                text = stock.description.take(28) + "…",
                color = Color(0xFF5A5A6E),
                fontSize = 11.sp,
                maxLines = 1
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Price + change
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "$${String.format("%.2f", stock.price)}",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                fontFamily = FontFamily.Monospace
            )
            Spacer(modifier = Modifier.height(2.dp))
            PriceChangeBadge(stock = stock)
        }
    }
}

@Composable
fun PriceChangeBadge(stock: Stock) {
    val isUp = stock.isUp
    val color = if (isUp) Color(0xFF00D68F) else Color(0xFFFF4757)
    val arrow = if (isUp) "↑" else "↓"

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = arrow,
            color = color,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.width(2.dp))
        Text(
            text = "${String.format("%.2f", Math.abs(stock.changePercent))}%",
            color = color,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
private fun EmptyFeedPlaceholder(
    isFeedRunning: Boolean,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "📈", fontSize = 48.sp)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = if (isFeedRunning) "Connecting to markets…" else "Tap Start to begin",
                color = Color(0xFF5A5A6E),
                fontSize = 16.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun FeedScreenPreview() {
    MyStockupdatesTheme {
        FeedScreen()
    }
}

@Preview(showBackground = true)
@Composable
fun FeedStockItemPreview() {
    MyStockupdatesTheme {
        val stock = Stock(
            symbol = "AAPL",
            description = "Apple Inc.",
            price = 12.2,
            previousPrice = 11.0,
        )
        StockRow(stock, FlashType.DOWN, onClick = {})
    }
}
