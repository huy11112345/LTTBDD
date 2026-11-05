package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.MyApplicationTheme
import kotlinx.coroutines.launch

private val PrimaryBlue = Color(0xFF2F55D4)
private val SoftBg = Color(0xFFF6F8FC)
private val ErrorRed = Color(0xFFD32F2F)
private val SuccessGreen = Color(0xFF2E7D32)

data class DailyTodoItem(
    val id: Int,
    val title: String,
    val category: String,
    val time: String,
    val isDone: Boolean
)

sealed class AuthScreenRoute {
    data object Login : AuthScreenRoute()
    data object Home : AuthScreenRoute()
    data object Profile : AuthScreenRoute()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyApplicationTheme(darkTheme = false, dynamicColor = false) {
                UthFirebaseAuthApp()
            }
        }
    }
}

@Composable
fun UthFirebaseAuthApp() {
    val context = LocalContext.current
    val authController = remember { FirebaseAuthController(context) }
    val coroutineScope = rememberCoroutineScope()

    var currentRoute by remember { mutableStateOf<AuthScreenRoute>(AuthScreenRoute.Login) }
    var currentUser by remember { mutableStateOf<UserAuthProfile?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    // Trạng thái thông báo lỗi / thành công
    var authErrorBanner by remember { mutableStateOf<String?>(null) }
    var authSuccessBanner by remember { mutableStateOf<String?>(null) }

    // Dữ liệu công việc trên Trang chủ khớp giao diện mẫu
    val todoItems = remember {
        mutableStateListOf(
            DailyTodoItem(1, "Tập thể dục 30 phút", "Cuộc sống", "06:30", true),
            DailyTodoItem(2, "Nộp bài tập Lập trình di động", "Học tập", "09:00", true),
            DailyTodoItem(3, "Ôn chương 3 - Cấu trúc dữ liệu", "Học tập", "14:00", false),
            DailyTodoItem(4, "Đi chợ mua đồ cho tuần", "Cuộc sống", "17:30", false)
        )
    }

    val handleAuthAction: (suspend () -> AuthActionResult) -> Unit = { block ->
        coroutineScope.launch {
            isLoading = true
            authErrorBanner = null
            when (val result = block()) {
                is AuthActionResult.Success -> {
                    currentUser = result.profile
                    authSuccessBanner = result.message
                    currentRoute = AuthScreenRoute.Home
                }
                is AuthActionResult.Error -> {
                    authErrorBanner = "[${result.errorCode}] ${result.errorMessage}"
                }
            }
            isLoading = false
        }
    }

    BackHandler(enabled = currentRoute != AuthScreenRoute.Login) {
        currentRoute = when (currentRoute) {
            AuthScreenRoute.Profile -> AuthScreenRoute.Home
            AuthScreenRoute.Home -> AuthScreenRoute.Home
            AuthScreenRoute.Login -> AuthScreenRoute.Login
        }
    }

    when (currentRoute) {
        AuthScreenRoute.Login -> FirebaseLoginScreen(
            isLoading = isLoading,
            errorBanner = authErrorBanner,
            infoBanner = authSuccessBanner,
            onGoogleLogin = {
                handleAuthAction { authController.signInWithGoogle(simulateFailure = false) }
            },
            onSimulateError = {
                handleAuthAction { authController.signInWithGoogle(simulateFailure = true) }
            },
            onFacebookLogin = {
                handleAuthAction { authController.signInWithFacebook() }
            },
            onEmailLogin = { email, password ->
                handleAuthAction { authController.signInWithEmail(email, password) }
            },
            onPhoneLogin = { phone, otp ->
                handleAuthAction { authController.signInWithPhoneOtp(phone, otp) }
            },
            onAnonymousLogin = {
                handleAuthAction { authController.signInAnonymously() }
            }
        )

        AuthScreenRoute.Home -> {
            val profile = currentUser ?: UserAuthProfile(
                uid = "demo_uid",
                displayName = "Minh Anh",
                emailOrPhone = "minhanh@example.com",
                initials = "MA",
                provider = AuthProviderType.GOOGLE
            )
            HomeTodoDashboardScreen(
                profile = profile,
                successBanner = authSuccessBanner,
                onDismissSuccessBanner = { authSuccessBanner = null },
                tasks = todoItems,
                onToggleTask = { taskId ->
                    val index = todoItems.indexOfFirst { it.id == taskId }
                    if (index >= 0) {
                        val old = todoItems[index]
                        todoItems[index] = old.copy(isDone = !old.isDone)
                    }
                },
                onAddTask = { title, category, time ->
                    val nextId = (todoItems.maxOfOrNull { it.id } ?: 0) + 1
                    todoItems.add(DailyTodoItem(nextId, title, category, time, false))
                },
                onOpenProfile = {
                    currentRoute = AuthScreenRoute.Profile
                }
            )
        }

        AuthScreenRoute.Profile -> {
            val profile = currentUser ?: UserAuthProfile(
                uid = "demo_uid",
                displayName = "Minh Anh",
                emailOrPhone = "minhanh@example.com",
                initials = "MA",
                provider = AuthProviderType.GOOGLE
            )
            val doneCount = todoItems.count { it.isDone }
            val pendingCount = todoItems.count { !it.isDone }
            UserProfileScreen(
                profile = profile,
                doneCount = doneCount,
                pendingCount = pendingCount,
                onBackToHome = { currentRoute = AuthScreenRoute.Home },
                onSignOut = {
                    authController.signOut()
                    currentUser = null
                    authErrorBanner = null
                    authSuccessBanner = "Đã đăng xuất khỏi tài khoản Firebase."
                    currentRoute = AuthScreenRoute.Login
                }
            )
        }
    }
}

// =========================================================================
// MÀN HÌNH 1: ĐĂNG NHẬP FIREBASE AUTHENTICATION (GOOGLE, FB, EMAIL, PHONE, GUEST)
// =========================================================================
@Composable
private fun FirebaseLoginScreen(
    isLoading: Boolean,
    errorBanner: String?,
    infoBanner: String?,
    onGoogleLogin: () -> Unit,
    onSimulateError: () -> Unit,
    onFacebookLogin: () -> Unit,
    onEmailLogin: (String, String) -> Unit,
    onPhoneLogin: (String, String) -> Unit,
    onAnonymousLogin: () -> Unit
) {
    var showEmailDialog by remember { mutableStateOf(false) }
    var showPhoneDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        // Cụm thương hiệu UTH Todo
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(PrimaryBlue),
                contentAlignment = Alignment.Center
            ) {
                AuthChecklistIcon(modifier = Modifier.size(30.dp))
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "Chào mừng đến với\nUTH Todo",
                fontSize = 26.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Đăng nhập để lưu công việc và đồng bộ trên mọi thiết bị của bạn.",
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = Color(0xFF64748B)
            )

            // Hiển thị thông báo lỗi khi đăng nhập thất bại
            if (errorBanner != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFFFEBEE))
                        .border(1.dp, Color(0xFFEF9A9A), RoundedCornerShape(12.dp))
                        .padding(14.dp)
                ) {
                    Text(
                        text = "❌ $errorBanner",
                        fontSize = 13.sp,
                        color = ErrorRed,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            if (infoBanner != null && errorBanner == null) {
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFE8F5E9))
                        .padding(12.dp)
                ) {
                    Text(
                        text = "ℹ️ $infoBanner",
                        fontSize = 13.sp,
                        color = SuccessGreen,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Cụm các phương thức đăng nhập Firebase Auth
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Nút chính: Tiếp tục với Google (theo hình mẫu)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(12.dp))
                    .background(Color.White)
                    .clickable(enabled = !isLoading) { onGoogleLogin() },
                contentAlignment = Alignment.Center
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp, color = PrimaryBlue)
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "G",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFDB4437)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Tiếp tục với Google",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF1E293B)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Hàng phương thức mở rộng: Facebook · Email · Phone
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ProviderChipButton(
                    label = "Facebook",
                    accent = Color(0xFF1877F2),
                    modifier = Modifier.weight(1f),
                    onClick = onFacebookLogin
                )
                ProviderChipButton(
                    label = "Email",
                    accent = Color(0xFF0F766E),
                    modifier = Modifier.weight(1f),
                    onClick = { showEmailDialog = true }
                )
                ProviderChipButton(
                    label = "Phone OTP",
                    accent = Color(0xFF7C3AED),
                    modifier = Modifier.weight(1f),
                    onClick = { showPhoneDialog = true }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Nút kiểm thử tình huống "Nhấn đăng nhập lỗi -> Thông báo lỗi" theo yêu cầu đề bài
            OutlinedButton(
                onClick = onSimulateError,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = "Mô phỏng đăng nhập lỗi (Test thông báo lỗi)",
                    fontSize = 12.sp,
                    color = ErrorRed
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "hoặc",
                fontSize = 12.sp,
                color = Color(0xFF94A3B8)
            )

            TextButton(onClick = onAnonymousLogin) {
                Text(
                    text = "Dùng thử không cần tài khoản",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryBlue
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Khi tiếp tục, bạn đồng ý với Điều khoản sử dụng và Chính sách quyền riêng tư của UTH Todo.",
                fontSize = 11.sp,
                lineHeight = 16.sp,
                color = Color(0xFF94A3B8),
                textAlign = TextAlign.Center
            )
        }
    }

    if (showEmailDialog) {
        var email by remember { mutableStateOf("minhanh@example.com") }
        var password by remember { mutableStateOf("123456") }

        AlertDialog(
            onDismissRequest = { showEmailDialog = false },
            title = { Text("Đăng nhập bằng Email", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Mật khẩu (>= 6 ký tự)") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true
                    )
                    Text(
                        text = "Mẹo: Nhập mật khẩu dưới 6 ký tự để kiểm tra thông báo lỗi Firebase.",
                        fontSize = 11.sp,
                        color = Color(0xFF64748B)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showEmailDialog = false
                        onEmailLogin(email, password)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Text("Đăng nhập")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEmailDialog = false }) { Text("Hủy") }
            }
        )
    }

    if (showPhoneDialog) {
        var phone by remember { mutableStateOf("0901234567") }
        var otp by remember { mutableStateOf("123456") }

        AlertDialog(
            onDismissRequest = { showPhoneDialog = false },
            title = { Text("Xác thực Số điện thoại (OTP)", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Số điện thoại") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = otp,
                        onValueChange = { otp = it },
                        label = { Text("Mã OTP (Mặc định: 123456)") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showPhoneDialog = false
                        onPhoneLogin(phone, otp)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Text("Xác nhận OTP")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPhoneDialog = false }) { Text("Hủy") }
            }
        )
    }
}

@Composable
private fun ProviderChipButton(
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(10.dp))
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(10.dp))
            .background(Color(0xFFF8FAFC))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = accent
        )
    }
}

// =========================================================================
// MÀN HÌNH 2: TRANG CHỦ UTH TODO (SAU KHI ĐĂNG NHẬP THÀNH CÔNG)
// =========================================================================
@Composable
private fun HomeTodoDashboardScreen(
    profile: UserAuthProfile,
    successBanner: String?,
    onDismissSuccessBanner: () -> Unit,
    tasks: List<DailyTodoItem>,
    onToggleTask: (Int) -> Unit,
    onAddTask: (String, String, String) -> Unit,
    onOpenProfile: () -> Unit
) {
    var showAddTaskDialog by remember { mutableStateOf(false) }

    val completedCount = tasks.count { it.isDone }
    val totalCount = tasks.size.coerceAtLeast(1)
    val progressPercent = (completedCount * 100) / totalCount
    val studyRemaining = tasks.count { it.category == "Học tập" && !it.isDone }
    val lifeRemaining = tasks.count { it.category == "Cuộc sống" && !it.isDone }

    Scaffold(
        containerColor = SoftBg,
        bottomBar = {
            HomeBottomNavigationBar(
                onAddClick = { showAddTaskDialog = true },
                onOpenSettingsProfile = onOpenProfile
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            // Thông báo đăng nhập thành công
            if (successBanner != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFE8F5E9))
                        .border(1.dp, Color(0xFFA5D6A7), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "✓ $successBanner",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SuccessGreen,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "Đóng",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = SuccessGreen,
                        modifier = Modifier
                            .clickable { onDismissSuccessBanner() }
                            .padding(start = 8.dp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Thanh đầu trang: Avatar cá nhân (bấm vào mở màn hình Hồ sơ) + Lời chào
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onOpenProfile() }
                        .padding(vertical = 4.dp, horizontal = 2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFDCE7FF)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = profile.initials,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryBlue
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Text(
                            text = "Thứ Ba, 20 tháng 10",
                            fontSize = 11.sp,
                            color = Color(0xFF64748B)
                        )
                        Text(
                            text = "Chào ${profile.displayName}!",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                    }
                }

                // Nút chuông thông báo
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .clickable { onOpenProfile() },
                    contentAlignment = Alignment.Center
                ) {
                    Text("🔔", fontSize = 16.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Thẻ tiến độ hôm nay màu xanh đậm
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(PrimaryBlue)
                    .padding(18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Tiến độ hôm nay",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "$completedCount/${tasks.size} việc",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Đã hơn nửa chặng, cố lên!",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }

                Box(
                    modifier = Modifier.size(62.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                        drawArc(
                            color = Color.White.copy(alpha = 0.25f),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = stroke
                        )
                        drawArc(
                            color = Color.White,
                            startAngle = -90f,
                            sweepAngle = 360f * (progressPercent / 100f),
                            useCenter = false,
                            style = stroke
                        )
                    }
                    Text(
                        text = "$progressPercent%",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 2 thẻ phân loại Học tập & Cuộc sống
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CategorySummaryBox(
                    iconText = "🎓",
                    iconBg = Color(0xFFE3ECFF),
                    title = "Học tập",
                    subtitle = "$studyRemaining việc còn lại",
                    modifier = Modifier.weight(1f)
                )
                CategorySummaryBox(
                    iconText = "🏠",
                    iconBg = Color(0xFFFFF3DC),
                    title = "Cuộc sống",
                    subtitle = "$lifeRemaining việc còn lại",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Tiêu đề Việc hôm nay
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Việc hôm nay",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )
                Text(
                    text = "Hồ sơ cá nhân ›",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryBlue,
                    modifier = Modifier.clickable { onOpenProfile() }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Danh sách công việc hôm nay
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                for (item in tasks) {
                    val isStudy = item.category == "Học tập"
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White)
                            .clickable { onToggleTask(item.id) }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (item.isDone) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(PrimaryBlue),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("✓", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .border(1.5.dp, Color(0xFFCBD5E1), CircleShape)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (item.isDone) Color(0xFF94A3B8) else Color(0xFF1E293B),
                                textDecoration = if (item.isDone) TextDecoration.LineThrough else TextDecoration.None
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isStudy) Color(0xFFE3ECFF) else Color(0xFFFFF3DC))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = item.category,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isStudy) PrimaryBlue else Color(0xFFB86E00)
                                    )
                                }

                                Text(
                                    text = item.time,
                                    fontSize = 11.sp,
                                    color = Color(0xFF94A3B8)
                                )
                            }
                        }

                        Text("›", fontSize = 18.sp, color = Color(0xFFCBD5E1))
                    }
                }
            }
        }
    }

    if (showAddTaskDialog) {
        var title by remember { mutableStateOf("") }
        var time by remember { mutableStateOf("20:00") }
        var isStudy by remember { mutableStateOf(true) }

        AlertDialog(
            onDismissRequest = { showAddTaskDialog = false },
            title = { Text("Thêm việc hôm nay", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Nội dung") }, singleLine = true)
                    OutlinedTextField(value = time, onValueChange = { time = it }, label = { Text("Giờ (VD: 20:00)") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ProviderChipButton(
                            label = "Học tập",
                            accent = if (isStudy) PrimaryBlue else Color.Gray,
                            modifier = Modifier.weight(1f),
                            onClick = { isStudy = true }
                        )
                        ProviderChipButton(
                            label = "Cuộc sống",
                            accent = if (!isStudy) Color(0xFFB86E00) else Color.Gray,
                            modifier = Modifier.weight(1f),
                            onClick = { isStudy = false }
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            onAddTask(title.trim(), if (isStudy) "Học tập" else "Cuộc sống", time.trim())
                            showAddTaskDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Text("Thêm")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddTaskDialog = false }) { Text("Hủy") }
            }
        )
    }
}

@Composable
private fun CategorySummaryBox(
    iconText: String,
    iconBg: Color,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .padding(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Text(iconText, fontSize = 16.sp)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
        Spacer(modifier = Modifier.height(2.dp))
        Text(subtitle, fontSize = 11.sp, color = Color(0xFF64748B))
    }
}

@Composable
private fun HomeBottomNavigationBar(
    onAddClick: () -> Unit,
    onOpenSettingsProfile: () -> Unit
) {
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
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("🏠", fontSize = 16.sp)
                Text("Trang chủ", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("☰", fontSize = 16.sp, color = Color(0xFF94A3B8))
                Text("Danh sách", fontSize = 10.sp, color = Color(0xFF94A3B8))
            }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(PrimaryBlue)
                    .clickable { onAddClick() },
                contentAlignment = Alignment.Center
            ) {
                Text("+", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("🔔", fontSize = 16.sp)
                Text("Thông báo", fontSize = 10.sp, color = Color(0xFF94A3B8))
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onOpenSettingsProfile() }
                    .padding(horizontal = 6.dp)
            ) {
                Text("⚙️", fontSize = 16.sp)
                Text("Cài đặt", fontSize = 10.sp, color = Color(0xFF475569))
            }
        }
    }
}

// =========================================================================
// MÀN HÌNH 3: HỒ SƠ CÁ NHÂN (THÔNG TIN TÀI KHOẢN FIREBASE + ĐĂNG XUẤT)
// =========================================================================
@Composable
private fun UserProfileScreen(
    profile: UserAuthProfile,
    doneCount: Int,
    pendingCount: Int,
    onBackToHome: () -> Unit,
    onSignOut: () -> Unit
) {
    val total = (doneCount + pendingCount).coerceAtLeast(1)
    val rate = (doneCount * 100) / total
    val weeklyHeights = listOf(0.45f, 0.85f, 0.25f, 0.30f, 0.22f, 0.28f, 0.20f)
    val weekDays = listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftBg)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Thanh tiêu đề < Cài đặt | Hồ sơ
        Box(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "‹ Cài đặt",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = PrimaryBlue,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { onBackToHome() }
                    .padding(vertical = 4.dp, horizontal = 4.dp)
            )
            Text(
                text = "Hồ sơ",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A),
                modifier = Modifier.align(Alignment.Center)
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Avatar tròn lớn
        Box(
            modifier = Modifier
                .size(76.dp)
                .clip(CircleShape)
                .background(Color(0xFFDCE7FF)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = profile.initials,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryBlue
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = profile.displayName,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0F172A)
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = profile.emailOrPhone,
            fontSize = 13.sp,
            color = Color(0xFF64748B)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Nhãn trạng thái liên kết tài khoản Firebase
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFFE8F5E9))
                .padding(horizontal = 12.dp, vertical = 5.dp)
        ) {
            Text(
                text = "✓ ${profile.provider.badgeLabel}",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = SuccessGreen
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Firebase UID: ${profile.uid}",
            fontSize = 11.sp,
            color = Color(0xFF94A3B8)
        )

        Spacer(modifier = Modifier.height(20.dp))

        // 3 thẻ thống kê công việc
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ProfileStatCard("$doneCount", "Việc đã xong", Modifier.weight(1f))
            ProfileStatCard("$pendingCount", "Đang chờ", Modifier.weight(1f))
            ProfileStatCard("$rate%", "Hoàn thành", Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Biểu đồ Tuần này
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Tuần này", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                Text("Việc xong mỗi ngày", fontSize = 11.sp, color = Color(0xFF94A3B8))
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.Bottom
            ) {
                for (i in weekDays.indices) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .width(18.dp)
                                .height((64 * weeklyHeights[i]).dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(if (i == 1) PrimaryBlue else Color(0xFFDBE4F3))
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = weekDays[i],
                            fontSize = 11.sp,
                            fontWeight = if (i == 1) FontWeight.Bold else FontWeight.Normal,
                            color = if (i == 1) PrimaryBlue else Color(0xFF94A3B8)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Nút Đăng xuất màu đỏ ở dưới cùng
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White)
                .border(1.dp, Color(0xFFFECACA), RoundedCornerShape(12.dp))
                .clickable { onSignOut() },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "[→  Đăng xuất",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = ErrorRed
            )
        }
    }
}

@Composable
private fun ProfileStatCard(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
            .padding(vertical = 14.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
        Spacer(modifier = Modifier.height(4.dp))
        Text(label, fontSize = 11.sp, color = Color(0xFF64748B), textAlign = TextAlign.Center)
    }
}

@Composable
private fun AuthChecklistIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = w * 0.1f

        drawLine(Color.White, Offset(w * 0.12f, h * 0.30f), Offset(w * 0.24f, h * 0.42f), sw, StrokeCap.Round)
        drawLine(Color.White, Offset(w * 0.24f, h * 0.42f), Offset(w * 0.40f, h * 0.20f), sw, StrokeCap.Round)
        drawLine(Color.White, Offset(w * 0.52f, h * 0.31f), Offset(w * 0.88f, h * 0.31f), sw, StrokeCap.Round)

        drawCircle(
            color = Color.White.copy(alpha = 0.8f),
            radius = w * 0.11f,
            center = Offset(w * 0.25f, h * 0.72f),
            style = Stroke(width = sw * 0.85f)
        )
        drawLine(
            color = Color.White.copy(alpha = 0.8f),
            start = Offset(w * 0.52f, h * 0.72f),
            end = Offset(w * 0.88f, h * 0.72f),
            strokeWidth = sw,
            cap = StrokeCap.Round
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun UthFirebaseAuthAppPreview() {
    MyApplicationTheme(darkTheme = false, dynamicColor = false) {
        UthFirebaseAuthApp()
    }
}
