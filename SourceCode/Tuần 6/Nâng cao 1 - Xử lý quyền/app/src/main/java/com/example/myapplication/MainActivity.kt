package com.example.myapplication

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.myapplication.ui.theme.MyApplicationTheme

private val AccentOrange = Color(0xFFEB733B)
private val SoftMintBlob = Color(0xFFEAF7F0)

enum class PermissionKind(
    val title: String,
    val description: String,
    val primaryButtonLabel: String
) {
    LOCATION(
        title = "Location",
        description = "Allow maps to access your location while you use the app?",
        primaryButtonLabel = "Allow"
    ),
    NOTIFICATION(
        title = "Notification",
        description = "Please enable notifications to receive updates and reminders",
        primaryButtonLabel = "Turn on"
    ),
    CAMERA(
        title = "Camera",
        description = "We need access to your camera to scan QR codes",
        primaryButtonLabel = "Turn on"
    )
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyApplicationTheme(darkTheme = false, dynamicColor = false) {
                RuntimePermissionFlowApp()
            }
        }
    }
}

private fun checkLocationGranted(context: Context): Boolean {
    val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    return fine || coarse
}

private fun checkNotificationGranted(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    } else {
        NotificationManagerCompat.from(context).areNotificationsEnabled()
    }
}

private fun checkCameraGranted(context: Context): Boolean {
    return ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
}

@Composable
fun RuntimePermissionFlowApp() {
    val context = LocalContext.current
    val steps = PermissionKind.entries

    // 0: Location -> 1: Notification -> 2: Camera -> 3: Màn hình tổng kết quyền
    var stepIndex by remember { mutableIntStateOf(0) }

    var locationGranted by remember { mutableStateOf(checkLocationGranted(context)) }
    var notificationGranted by remember { mutableStateOf(checkNotificationGranted(context)) }
    var cameraGranted by remember { mutableStateOf(checkCameraGranted(context)) }

    val refreshAllStatuses = {
        locationGranted = checkLocationGranted(context)
        notificationGranted = checkNotificationGranted(context)
        cameraGranted = checkCameraGranted(context)
    }

    // Launcher xin quyền Location (Fine + Coarse)
    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        locationGranted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (stepIndex == 0) stepIndex = 1
    }

    // Launcher xin quyền Notification (Android 13+)
    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        notificationGranted = granted
        if (stepIndex == 1) stepIndex = 2
    }

    // Launcher xin quyền Camera
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        cameraGranted = granted
        if (stepIndex == 2) stepIndex = 3
    }

    val requestPermissionFor: (PermissionKind) -> Unit = { kind ->
        when (kind) {
            PermissionKind.LOCATION -> {
                locationLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
            PermissionKind.NOTIFICATION -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    notificationGranted = NotificationManagerCompat.from(context).areNotificationsEnabled()
                    if (stepIndex == 1) stepIndex = 2
                }
            }
            PermissionKind.CAMERA -> {
                cameraLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    // Nền tối phía dưới giống thiết kế mẫu Slide 90
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF232528), Color(0xFF3A3D42), Color(0xFF56595E))
                )
            )
    ) {
        // Nút chuyển ngôn ngữ góc phải trên giống ảnh mẫu
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 12.dp, end = 18.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White.copy(alpha = 0.25f))
                .padding(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "VN",
                fontSize = 10.sp,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(AccentOrange.copy(alpha = 0.85f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text("ENG", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }

        // Hai nút Login / Continue without account làm nền phía dưới như Slide 90
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF7B3E23))
                    .clickable {
                        refreshAllStatuses()
                        stepIndex = 3
                    },
                contentAlignment = Alignment.Center
            ) {
                Text("Login", color = Color.White.copy(alpha = 0.75f), fontWeight = FontWeight.SemiBold)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .border(1.dp, Color(0xFF7B3E23), RoundedCornerShape(8.dp))
                    .clickable {
                        refreshAllStatuses()
                        stepIndex = 3
                    },
                contentAlignment = Alignment.Center
            ) {
                Text("Continue without account", color = Color.White.copy(alpha = 0.65f), fontSize = 14.sp)
            }
        }

        // Phủ lớp mờ khi hiển thị hộp thoại xin quyền
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.32f)),
            contentAlignment = Alignment.Center
        ) {
            if (stepIndex in steps.indices) {
                val currentKind = steps[stepIndex]
                PermissionModalCard(
                    kind = currentKind,
                    stepIndex = stepIndex,
                    totalSteps = steps.size,
                    onAllowClick = { requestPermissionFor(currentKind) },
                    onSkipClick = { stepIndex++ }
                )
            } else {
                PermissionSummaryCard(
                    locationGranted = locationGranted,
                    notificationGranted = notificationGranted,
                    cameraGranted = cameraGranted,
                    onRequestSingle = { kind -> requestPermissionFor(kind) },
                    onReplayWizard = {
                        refreshAllStatuses()
                        stepIndex = 0
                    },
                    onOpenSystemSettings = {
                        val intent = Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.fromParts("package", context.packageName, null)
                        )
                        context.startActivity(intent)
                    }
                )
            }
        }
    }
}

@Composable
private fun PermissionModalCard(
    kind: PermissionKind,
    stepIndex: Int,
    totalSteps: Int,
    onAllowClick: () -> Unit,
    onSkipClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 26.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(Color.White)
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Minh họa biểu tượng trên nền blob xanh mint giống hệt Slide 90
        Box(
            modifier = Modifier
                .size(116.dp)
                .clip(CircleShape)
                .background(SoftMintBlob),
            contentAlignment = Alignment.Center
        ) {
            when (kind) {
                PermissionKind.LOCATION -> LocationPinIllustration(modifier = Modifier.size(68.dp))
                PermissionKind.NOTIFICATION -> BellRingIllustration(modifier = Modifier.size(68.dp))
                PermissionKind.CAMERA -> CameraBadgeIllustration(modifier = Modifier.size(64.dp))
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = kind.title,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A1A1A)
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = kind.description,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            color = Color(0xFF6B7280),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(26.dp))

        // Nút cam chính (Allow / Turn on)
        Button(
            onClick = onAllowClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp),
            shape = RoundedCornerShape(23.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AccentOrange)
        ) {
            Text(
                text = kind.primaryButtonLabel,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Nút viền cam phụ (Skip for now)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .clip(RoundedCornerShape(23.dp))
                .border(1.dp, AccentOrange.copy(alpha = 0.65f), RoundedCornerShape(23.dp))
                .clickable { onSkipClick() },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Skip for now",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = AccentOrange
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Chấm tiến trình 3 bước
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (i in 0 until totalSteps) {
                Box(
                    modifier = Modifier
                        .width(if (i == stepIndex) 16.dp else 6.dp)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(if (i == stepIndex) AccentOrange else Color(0xFFE5E7EB))
                )
            }
        }
    }
}

@Composable
private fun PermissionSummaryCard(
    locationGranted: Boolean,
    notificationGranted: Boolean,
    cameraGranted: Boolean,
    onRequestSingle: (PermissionKind) -> Unit,
    onReplayWizard: () -> Unit,
    onOpenSystemSettings: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White)
            .padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Trạng thái Quyền truy cập",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF111827)
        )
        Text(
            text = "Kết quả cấp quyền Runtime trực tiếp từ hệ điều hành Android:",
            fontSize = 12.sp,
            color = Color(0xFF6B7280)
        )

        PermissionStatusRow("📍 Location", locationGranted) {
            onRequestSingle(PermissionKind.LOCATION)
        }
        PermissionStatusRow("🔔 Notification", notificationGranted) {
            onRequestSingle(PermissionKind.NOTIFICATION)
        }
        PermissionStatusRow("📷 Camera", cameraGranted) {
            onRequestSingle(PermissionKind.CAMERA)
        }

        Spacer(modifier = Modifier.height(4.dp))

        Button(
            onClick = onReplayWizard,
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp),
            shape = RoundedCornerShape(23.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AccentOrange)
        ) {
            Text("Xem lại 3 bước xin quyền", fontWeight = FontWeight.SemiBold)
        }

        OutlinedButton(
            onClick = onOpenSystemSettings,
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp),
            shape = RoundedCornerShape(22.dp)
        ) {
            Text("Mở Cài đặt quyền ứng dụng (App Settings)", fontSize = 12.sp, color = Color(0xFF374151))
        }
    }
}

@Composable
private fun PermissionStatusRow(
    label: String,
    granted: Boolean,
    onRequest: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF9FAFB))
            .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(label, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(
                text = if (granted) "Đã cấp quyền (Granted)" else "Chưa cấp quyền (Skipped / Denied)",
                fontSize = 11.sp,
                color = if (granted) Color(0xFF15803D) else Color(0xFFB45309)
            )
        }
        if (granted) {
            Text("✓", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = Color(0xFF15803D))
        } else {
            Text(
                text = "Cấp quyền",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = AccentOrange,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onRequest() }
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun LocationPinIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Đế cỏ xanh dưới chân pin
        drawOval(
            color = Color(0xFF4ADE80),
            topLeft = Offset(w * 0.22f, h * 0.78f),
            size = Size(w * 0.56f, h * 0.14f)
        )

        // Thân ghim bản đồ màu cam
        val pinPath = Path().apply {
            moveTo(w * 0.5f, h * 0.84f)
            cubicTo(w * 0.18f, h * 0.55f, w * 0.18f, h * 0.14f, w * 0.5f, h * 0.14f)
            cubicTo(w * 0.82f, h * 0.14f, w * 0.82f, h * 0.55f, w * 0.5f, h * 0.84f)
            close()
        }
        drawPath(pinPath, color = AccentOrange)

        // Tâm trắng giữa pin
        drawCircle(
            color = Color.White,
            radius = w * 0.14f,
            center = Offset(w * 0.5f, h * 0.40f)
        )
    }
}

@Composable
private fun BellRingIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val gold = Color(0xFFFBBF24)

        // Sóng rung hai bên chuông
        val waveStroke = Stroke(width = w * 0.05f, cap = StrokeCap.Round)
        drawArc(
            color = AccentOrange,
            startAngle = 200f,
            sweepAngle = 55f,
            useCenter = false,
            topLeft = Offset(w * 0.12f, h * 0.16f),
            size = Size(w * 0.35f, h * 0.35f),
            style = waveStroke
        )
        drawArc(
            color = AccentOrange,
            startAngle = 290f,
            sweepAngle = 55f,
            useCenter = false,
            topLeft = Offset(w * 0.53f, h * 0.16f),
            size = Size(w * 0.35f, h * 0.35f),
            style = waveStroke
        )

        // Quả chuông vàng
        drawArc(
            color = gold,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(w * 0.24f, h * 0.24f),
            size = Size(w * 0.52f, h * 0.56f)
        )
        drawRoundRect(
            color = gold,
            topLeft = Offset(w * 0.20f, h * 0.52f),
            size = Size(w * 0.60f, h * 0.20f),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
        )
        drawCircle(
            color = AccentOrange,
            radius = w * 0.09f,
            center = Offset(w * 0.5f, h * 0.78f)
        )
    }
}

@Composable
private fun CameraBadgeIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawRoundRect(
            color = AccentOrange,
            topLeft = Offset(w * 0.15f, h * 0.24f),
            size = Size(w * 0.70f, h * 0.54f),
            cornerRadius = CornerRadius(w * 0.18f, w * 0.18f)
        )
        drawCircle(
            color = Color.White,
            radius = w * 0.15f,
            center = Offset(w * 0.5f, h * 0.51f)
        )
        drawCircle(
            color = Color.White,
            radius = w * 0.04f,
            center = Offset(w * 0.70f, h * 0.36f)
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun RuntimePermissionFlowAppPreview() {
    MyApplicationTheme(darkTheme = false, dynamicColor = false) {
        RuntimePermissionFlowApp()
    }
}
