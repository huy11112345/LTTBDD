package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.ui.theme.MyApplicationTheme

private val UthBlue = Color(0xFF2F55D4)
private val ScreenBg = Color(0xFFF5F7FB)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyApplicationTheme(darkTheme = false, dynamicColor = false) {
                NotificationMvvmScreen()
            }
        }
    }
}

// =========================================================================
// TẦNG VIEW (MVVM): Chỉ quan sát StateFlow từ NotificationViewModel và hiển thị UI
// =========================================================================
@Composable
fun NotificationMvvmScreen(vm: NotificationViewModel = viewModel()) {
    val state by vm.uiState.collectAsState()

    Scaffold(
        containerColor = ScreenBg,
        bottomBar = {
            NotificationBottomBar(
                onPlusClick = { vm.resetSampleNotificationsAndStartCountdown() }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            // Thanh tiêu đề: Thông báo + Đánh dấu đã đọc (khi danh sách khác rỗng)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Thông báo",
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )

                if (state.notifications.isNotEmpty()) {
                    Text(
                        text = "Đánh dấu đã đọc",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = UthBlue,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { vm.markAllAsRead() }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }
            }

            if (state.notifications.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))

                // Chỉ báo đếm ngược 10 giây của ViewModel
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "⏱ Tự chuyển sang EmptyView sau: ${state.secondsUntilClear}s",
                        fontSize = 11.sp,
                        color = Color(0xFF64748B)
                    )
                    Text(
                        text = "Làm rỗng ngay",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFD32F2F),
                        modifier = Modifier.clickable { vm.clearImmediately() }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Khung danh sách thông báo theo đúng thiết kế Slide 51
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                ) {
                    state.notifications.forEachIndexed { index, item ->
                        NotificationRowView(item = item)
                        if (index < state.notifications.lastIndex) {
                            HorizontalDivider(color = Color(0xFFF1F5F9))
                        }
                    }
                }
            } else {
                // Giao diện EmptyView khi danh sách thông báo về rỗng sau 10 giây
                EmptyNotificationView(
                    onAddTaskClick = { vm.resetSampleNotificationsAndStartCountdown() },
                    onReminderSettingsClick = { vm.resetSampleNotificationsAndStartCountdown() }
                )
            }
        }
    }
}

@Composable
private fun NotificationRowView(item: NotificationItem) {
    val (iconEmoji, iconBg, rowBg) = when (item.kind) {
        NotificationKind.DUE_SOON -> Triple("⏰", Color(0xFFE3ECFF), Color(0xFFF3F7FF))
        NotificationKind.OVERDUE -> Triple("⚠️", Color(0xFFFFEBEE), Color(0xFFFFFAFA))
        NotificationKind.WELL_DONE -> Triple("✓", Color(0xFFE8F5E9), Color.White)
        NotificationKind.REMINDER -> Triple("⏰", Color(0xFFEFF4FF), Color.White)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (item.isUnread) rowBg else Color.White)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = iconEmoji,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = when (item.kind) {
                    NotificationKind.WELL_DONE -> Color(0xFF2E7D32)
                    NotificationKind.OVERDUE -> Color(0xFFD32F2F)
                    else -> UthBlue
                }
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.timeText,
                        fontSize = 11.sp,
                        color = Color(0xFF94A3B8)
                    )
                    if (item.isUnread) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(UthBlue)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = item.message,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = Color(0xFF64748B)
            )
        }
    }
}

@Composable
private fun EmptyNotificationView(
    onAddTaskClick: () -> Unit,
    onReminderSettingsClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Vòng tròn chuông thông báo + huy hiệu tích xanh giống hệt ảnh mẫu bên phải Slide 51
        Box(
            modifier = Modifier.size(104.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFECEFFD)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    BellOutlineGraphic(color = UthBlue, modifier = Modifier.size(30.dp))
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = (-6).dp, y = (-6).dp)
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF22C55E)),
                contentAlignment = Alignment.Center
            ) {
                Text("✓", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = "Chưa có thông báo nào",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0F172A)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Khi có việc sắp đến hạn, quá hạn hoặc lời nhắc, bạn sẽ thấy chúng ở đây.",
            fontSize = 13.sp,
            lineHeight = 19.sp,
            color = Color(0xFF64748B),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(22.dp))

        Button(
            onClick = onAddTaskClick,
            shape = RoundedCornerShape(22.dp),
            colors = ButtonDefaults.buttonColors(containerColor = UthBlue),
            modifier = Modifier.height(44.dp)
        ) {
            Text(
                text = "+  Thêm việc cần làm",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 10.dp)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        TextButton(onClick = onReminderSettingsClick) {
            Text(
                text = "Cài đặt nhắc việc",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = UthBlue
            )
        }
    }
}

@Composable
private fun BellOutlineGraphic(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.08f, cap = StrokeCap.Round)

        drawArc(
            color = color,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.2f, h * 0.14f),
            size = Size(w * 0.6f, h * 0.56f),
            style = stroke
        )
        drawLine(color, Offset(w * 0.2f, h * 0.42f), Offset(w * 0.2f, h * 0.72f), w * 0.08f, StrokeCap.Round)
        drawLine(color, Offset(w * 0.8f, h * 0.42f), Offset(w * 0.8f, h * 0.72f), w * 0.08f, StrokeCap.Round)
        drawLine(color, Offset(w * 0.12f, h * 0.72f), Offset(w * 0.88f, h * 0.72f), w * 0.08f, StrokeCap.Round)
        drawArc(
            color = color,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.38f, h * 0.70f),
            size = Size(w * 0.24f, h * 0.18f),
            style = stroke
        )
    }
}

@Composable
private fun NotificationBottomBar(onPlusClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .navigationBarsPadding()
    ) {
        HorizontalDivider(color = Color(0xFFE2E8F0))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavIconLabel("🏠", "Trang chủ", false)
            NavIconLabel("☰", "Danh sách", false)

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(UthBlue)
                    .clickable { onPlusClick() },
                contentAlignment = Alignment.Center
            ) {
                Text("+", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }

            NavIconLabel("🔔", "Thông báo", true)
            NavIconLabel("⚙️", "Cài đặt", false)
        }
    }
}

@Composable
private fun NavIconLabel(icon: String, label: String, selected: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(icon, fontSize = 15.sp)
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) UthBlue else Color(0xFF94A3B8)
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun NotificationMvvmScreenPreview() {
    MyApplicationTheme(darkTheme = false, dynamicColor = false) {
        NotificationMvvmScreen()
    }
}
