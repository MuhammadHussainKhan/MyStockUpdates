package com.my.stock.updates.presentation.screens.detail

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.my.stock.updates.domain.model.Stock
import com.my.stock.updates.domain.repository.ConnectionState
import com.my.stock.updates.presentation.screens.FlashType
import com.my.stock.updates.presentation.screens.feed.FeedScreen
import com.my.stock.updates.presentation.screens.feed.PriceChangeBadge
import com.my.stock.updates.ui.theme.MyStockupdatesTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    onNavigateBack: () -> Unit,
    state: DetailState = DetailState()
) {


    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = state.stock?.symbol ?: "",
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp,
                        color = Color.White,
                        letterSpacing = 1.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0D0D0F)
                )
            )
        },
        containerColor = Color(0xFF0D0D0F)
    ) { padding ->
        val stock = state.stock
        if (stock == null) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF00D68F))
            }
        } else {
            DetailContent(
                stock = stock,
                flashType = state.flashType?: FlashType.DOWN,
                connectionState = state.connectionState,

                modifier = Modifier.fillMaxSize().padding(padding)
            )
        }
    }
}

@Composable
private fun DetailContent(
    stock: Stock,
    flashType: FlashType,
    connectionState: ConnectionState,
    modifier: Modifier = Modifier
) {
    val accentColor = if (stock.isUp) Color(0xFF00D68F) else Color(0xFFFF4757)

    val flashBg = when (flashType) {
        FlashType.UP -> Color(0xFF00D68F).copy(alpha = 0.08f)
        FlashType.DOWN -> Color(0xFFFF4757).copy(alpha = 0.08f)
        null -> Color.Transparent
    }
    val animatedFlash by animateColorAsState(
        targetValue = flashBg,
        animationSpec = tween(300),
        label = "detail_flash"
    )

    Column(
        modifier = modifier.verticalScroll(rememberScrollState())
            .background(animatedFlash)
            .padding(20.dp),
        horizontalAlignment = Alignment.Start,

    ) {

        // Hero price card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF16161C), Color(0xFF1A1A24))
                    )
                )
                .padding(24.dp)
        ) {
            Column {
                Text(
                    text = stock.symbol,
                    color = Color(0xFF5A5A6E),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "$${String.format("%.2f", stock.price)}",
                    color = Color.White,
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = (-1).sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PriceChangeBadge(stock = stock)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "${if (stock.isUp) "+" else ""}${String.format("%.2f", stock.change)}",
                        color = accentColor,
                        fontSize = 14.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Stats row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatCard(
                label = "PREV CLOSE",
                value = "$${String.format("%.2f", stock.previousPrice)}",
                modifier = Modifier.weight(1f)
            )
            StatCard(
                label = "CHANGE %",
                value = "${String.format("%.2f", stock.changePercent)}%",
                valueColor = accentColor,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Description card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF16161C))
                .padding(20.dp)
        ) {
            Column {
                Text(
                    text = "ABOUT",
                    color = Color(0xFF5A5A6E),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stock.description,
                    color = Color(0xFFCCCCDD),
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    textAlign = TextAlign.Start
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Feed status chip
        val (dotColor, statusText) = when (connectionState) {
            ConnectionState.CONNECTED ->
                Color(0xFF00D68F) to "Live feed active"
            ConnectionState.CONNECTING ->
                Color(0xFFFFC107) to "Connecting…"
            else -> Color(0xFF5A5A6E) to "Feed stopped"
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF16161C))
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .background(dotColor)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = statusText, color = dotColor, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = Color.White
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF16161C))
            .padding(14.dp)
    ) {
        Column {
            Text(
                text = label,
                color = Color(0xFF5A5A6E),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                color = valueColor,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun FeedDetailScreenPreview() {
    MyStockupdatesTheme {
        DetailScreen(onNavigateBack = {})

    }
}
@Preview(showBackground = true)
@Composable
fun DetailStatCardPreview() {
    MyStockupdatesTheme {
        StatCard(label = "PREV CLOSE", value = "$12.00")

    }
}
@Preview(showBackground = true)
@Composable
fun DetailContentCardPreview() {
    MyStockupdatesTheme {
        val stock = Stock(
            symbol = "AAPL",
            description = "Apple Inc.",
            price = 12.2,
            previousPrice = 11.0,
        )
        DetailContent(stock, flashType = FlashType.DOWN, connectionState = ConnectionState.CONNECTED)

    }
}