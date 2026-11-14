package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.ui.theme.MyApplicationTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.abs

private val DarkBg = Color(0xFF151724)
private val CardSurface = Color(0xFF222638)
private val GainGreen = Color(0xFF34D399)
private val LossRed = Color(0xFFEF4444)
private val NeonBlue = Color(0xFF4F8EF7)

class CryptoMarketViewModel(
    private val repository: CryptoMarketRepository = CryptoMarketRepository()
) : ViewModel() {

    val coins = mutableStateListOf<CryptoQuote>()
    val headlines = mutableStateListOf<CryptoNewsHeadline>()

    var isRefreshing by mutableStateOf(true)
        private set
    var autoLivePolling by mutableStateOf(true)
        private set
    var parallelMs by mutableLongStateOf(0L)
        private set
    var sequentialMs by mutableLongStateOf(0L)
        private set
    var activeProvider by mutableStateOf("Đang khởi tạo...")
        private set
    var refreshCounter by mutableIntStateOf(0)
        private set

    init {
        refreshNow()
        // Coroutine chạy ngầm tự động cập nhật dữ liệu mỗi 12 giây khi bật chế độ LIVE
        viewModelScope.launch {
            while (isActive) {
                delay(12_000)
                if (autoLivePolling) {
                    refreshNow()
                }
            }
        }
    }

    fun toggleLivePolling() {
        autoLivePolling = !autoLivePolling
    }

    fun refreshNow() {
        viewModelScope.launch {
            isRefreshing = true
            val snapshot = repository.fetchMarketSnapshotConcurrently()
            coins.clear()
            coins.addAll(snapshot.coins)
            headlines.clear()
            headlines.addAll(snapshot.news)
            parallelMs = snapshot.parallelElapsedMs
            sequentialMs = snapshot.estimatedSequentialMs
            activeProvider = snapshot.activeApiName
            refreshCounter++
            isRefreshing = false
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyApplicationTheme(darkTheme = true, dynamicColor = false) {
                CryptoDashboardScreen()
            }
        }
    }
}

@Composable
fun CryptoDashboardScreen(vm: CryptoMarketViewModel = viewModel()) {
    var selectedCoin by remember { mutableStateOf<CryptoQuote?>(null) }
    var showApiDocsDialog by remember { mutableStateOf(false) }
    var newsIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(vm.headlines.size) {
        if (vm.headlines.isNotEmpty()) {
            while (isActive) {
                delay(5_000)
                newsIndex = (newsIndex + 1) % vm.headlines.size
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        // Thanh tiêu đề Home + nút mở danh sách Real-time Crypto APIs
        Box(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Home",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.align(Alignment.Center)
            )

            Text(
                text = "APIs ⓘ",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = NeonBlue,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .clip(RoundedCornerShape(8.dp))
                    .background(CardSurface)
                    .clickable { showApiDocsDialog = true }
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Thanh thông số Concurrency | Asynchronous thực tế
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(CardSurface)
                .border(1.dp, Color(0xFF2E344D), RoundedCornerShape(12.dp))
                .clickable { vm.refreshNow() }
                .padding(horizontal = 12.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "⚡ async/awaitAll: ${vm.parallelMs}ms (tuần tự ~${vm.sequentialMs}ms)",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = GainGreen
                )
                Text(
                    text = "${vm.activeProvider} · Lần tải #${vm.refreshCounter}",
                    fontSize = 10.sp,
                    color = Color(0xFF94A3B8)
                )
            }

            if (vm.isRefreshing) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = NeonBlue)
            } else {
                Text(
                    text = if (vm.autoLivePolling) "● LIVE" else "⏸ PAUSED",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (vm.autoLivePolling) GainGreen else Color(0xFFFBBF24),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { vm.toggleLivePolling() }
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Section 1: New — LIVE BREAKING NEWS Banner (khớp thiết kế mẫu)
        Text(
            text = "New",
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White
        )

        Spacer(modifier = Modifier.height(10.dp))

        val currentHeadline = vm.headlines.getOrNull(newsIndex % vm.headlines.size.coerceAtLeast(1))
        BreakingNewsBannerCard(
            headline = currentHeadline,
            onClick = { showApiDocsDialog = true }
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Section 2: Favorites (ETH & BTC với biểu đồ Sparkline)
        Text(
            text = "Favorites",
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White
        )

        Spacer(modifier = Modifier.height(10.dp))

        val favoriteCoins = vm.coins.take(2)
        if (favoriteCoins.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                for (coin in favoriteCoins) {
                    FavoriteSparklineCard(
                        coin = coin,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedCoin = coin }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Section 3: All Fluctuations (ETH, BTC, LTC, XMR kèm Open Price & % thay đổi)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "All Fluctuations",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
            Text(
                text = "Chạm vào coin xem Open Price",
                fontSize = 11.sp,
                color = Color(0xFF94A3B8)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            for (coin in vm.coins) {
                FluctuationCoinRow(
                    coin = coin,
                    onClick = { selectedCoin = coin }
                )
            }
        }
    }

    // Hộp thoại chi tiết Open Price / High / Low của một đồng coin
    selectedCoin?.let { coin ->
        AlertDialog(
            onDismissRequest = { selectedCoin = null },
            title = {
                Text("${coin.fullName} (${coin.symbol}/USD)", fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Nguồn dữ liệu: ${coin.providerSource}", fontSize = 12.sp, color = NeonBlue)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Text("Giá mở cửa 24h (Open Price): $${formatUsd(coin.openPrice)}")
                    Text("Giá hiện tại (Last Price): $${formatUsd(coin.currentPrice)}", fontWeight = FontWeight.Bold)
                    Text("Cao nhất 24h (High): $${formatUsd(coin.high24h)}")
                    Text("Thấp nhất 24h (Low): $${formatUsd(coin.low24h)}")
                    Text(
                        text = "Biến động 24h: ${formatSignedUsd(coin.priceChange)} (${String.format(Locale.US, "%+.2f%%", coin.changePercent)})",
                        color = if (coin.changePercent >= 0) GainGreen else LossRed,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { selectedCoin = null },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonBlue)
                ) {
                    Text("Đóng")
                }
            }
        )
    }

    // Hộp thoại tổng hợp 4 Real-time Crypto APIs + Sample HTTP GET
    if (showApiDocsDialog) {
        AlertDialog(
            onDismissRequest = { showApiDocsDialog = false },
            title = {
                Text("Real-Time Crypto APIs (HTTP GET)", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (ref in RealTimeCryptoApisCatalog.endpoints) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF1E293B))
                                .padding(10.dp)
                        ) {
                            Text(ref.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF38BDF8))
                            Spacer(modifier = Modifier.height(3.dp))
                            Text("GET ${ref.sampleGetUrl}", fontSize = 10.sp, color = Color(0xFFFDE047))
                            Spacer(modifier = Modifier.height(3.dp))
                            Text("Trường dữ liệu: ${ref.fieldsProvided}", fontSize = 11.sp, color = Color(0xFFCBD5E1))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showApiDocsDialog = false }) {
                    Text("Đóng")
                }
            }
        )
    }
}

@Composable
private fun BreakingNewsBannerCard(
    headline: CryptoNewsHeadline?,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(128.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFF0B1536), Color(0xFF16285A), Color(0xFF0E1B3D))
                )
            )
            .clickable { onClick() }
    ) {
        // Hiệu ứng bokeh ánh sáng nền giống hình mẫu
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(Color(0x334F8EF7), radius = size.height * 0.35f, center = Offset(size.width * 0.18f, size.height * 0.25f))
            drawCircle(Color(0x33FBBF24), radius = size.height * 0.28f, center = Offset(size.width * 0.80f, size.height * 0.22f))
            drawCircle(Color(0x2638BDF8), radius = size.height * 0.40f, center = Offset(size.width * 0.55f, size.height * 0.85f))
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Nhãn LIVE màu đỏ góc phải
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = headline?.source ?: "CRYPTO NEWS",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF93C5FD)
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFFDC2626))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text("LIVE", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                }
            }

            // Dải băng vàng BREAKING NEWS
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFFFACC15), Color(0xFFFDE047), Color(0xFFF59E0B))
                        )
                    )
                    .padding(vertical = 5.dp, horizontal = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "BREAKING NEWS",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF111827),
                    letterSpacing = 1.sp
                )
            }

            // Dòng tin tức thực tế từ API
            Text(
                text = headline?.title ?: "Loading real-time crypto market news...",
                fontSize = 11.sp,
                color = Color.White.copy(alpha = 0.92f),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun FavoriteSparklineCard(
    coin: CryptoQuote,
    modifier: Modifier = Modifier
) {
    val isPositive = coin.changePercent >= 0.0
    val trendColor = if (isPositive) GainGreen else LossRed

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(CardSurface)
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CoinBadgeIcon(symbol = coin.symbol, sizeDp = 28)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = coin.symbol,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column {
                Text(
                    text = "$${formatCompactUsd(coin.currentPrice)}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Open $${formatCompactUsd(coin.openPrice)}",
                    fontSize = 9.sp,
                    color = Color(0xFF94A3B8)
                )
            }

            Text(
                text = String.format(Locale.US, "%+.2f%%", coin.changePercent),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = trendColor
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Biểu đồ đường Sparkline
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp)
        ) {
            val pts = coin.sparklinePoints
            if (pts.size < 2) return@Canvas
            val stepX = size.width / (pts.size - 1)
            val linePath = Path()
            val fillPath = Path()

            pts.forEachIndexed { idx, norm ->
                val x = idx * stepX
                val y = size.height * (1f - norm)
                if (idx == 0) {
                    linePath.moveTo(x, y)
                    fillPath.moveTo(x, size.height)
                    fillPath.lineTo(x, y)
                } else {
                    linePath.lineTo(x, y)
                    fillPath.lineTo(x, y)
                }
            }
            fillPath.lineTo(size.width, size.height)
            fillPath.close()

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    listOf(NeonBlue.copy(alpha = 0.35f), Color.Transparent)
                )
            )
            drawPath(
                path = linePath,
                color = NeonBlue,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
private fun FluctuationCoinRow(
    coin: CryptoQuote,
    onClick: () -> Unit
) {
    val isUp = coin.changePercent >= 0.0
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CardSurface)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 13.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CoinBadgeIcon(symbol = coin.symbol, sizeDp = 36)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = coin.symbol,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "${coin.fullName} · Open $${formatCompactUsd(coin.openPrice)}",
                    fontSize = 11.sp,
                    color = Color(0xFF94A3B8)
                )
            }
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "$${formatUsd(coin.currentPrice)}",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = String.format(Locale.US, "%%%s%.2f", if (isUp) "+" else "", coin.changePercent),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isUp) GainGreen else LossRed
            )
        }
    }
}

@Composable
private fun CoinBadgeIcon(symbol: String, sizeDp: Int) {
    val accent = when (symbol) {
        "ETH" -> Color(0xFF627EEA)
        "BTC" -> Color(0xFFF7931A)
        "LTC" -> Color(0xFF38BDF8)
        "XMR" -> Color(0xFFFF6600)
        else -> NeonBlue
    }
    val glyph = when (symbol) {
        "ETH" -> "◆"
        "BTC" -> "₿"
        "LTC" -> "Ł"
        "XMR" -> "ɱ"
        else -> "●"
    }

    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(accent.copy(alpha = 0.18f))
            .border(1.dp, accent, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = glyph,
            color = accent,
            fontWeight = FontWeight.Bold,
            fontSize = (sizeDp * 0.46f).sp
        )
    }
}

private fun formatUsd(value: Double): String {
    return if (abs(value) >= 100.0) {
        String.format(Locale.US, "%,.2f", value)
    } else {
        String.format(Locale.US, "%.3f", value)
    }
}

private fun formatCompactUsd(value: Double): String {
    return if (value >= 1000.0) {
        String.format(Locale.US, "%,.0f", value)
    } else {
        String.format(Locale.US, "%.2f", value)
    }
}

private fun formatSignedUsd(value: Double): String {
    val sign = if (value >= 0) "+" else "-"
    return "$sign$${String.format(Locale.US, "%,.2f", abs(value))}"
}
