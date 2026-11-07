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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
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

private val BrandBlue = Color(0xFF2F55D4)
private val BgSoft = Color(0xFFF5F7FC)
private val FirebaseAmber = Color(0xFFF57C00)
private val DangerRed = Color(0xFFD32F2F)
private val OkGreen = Color(0xFF2E7D32)

sealed class SuiteScreen {
    data object Login : SuiteScreen()
    data object MainWorkspace : SuiteScreen()
    data object Profile : SuiteScreen()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyApplicationTheme(darkTheme = false, dynamicColor = false) {
                UthFullFirebaseApp()
            }
        }
    }
}

@Composable
fun UthFullFirebaseApp() {
    val context = LocalContext.current
    val ecosystem = remember { FirebaseEcosystemManager(context) }
    val scope = rememberCoroutineScope()

    var currentScreen by remember { mutableStateOf<SuiteScreen>(SuiteScreen.Login) }
    var activeTab by remember { mutableIntStateOf(0) } // 0: Trang chủ, 1: Storage & DS, 2: FCM Thông báo, 3: Firebase Hub
    var userProfile by remember { mutableStateOf<FirebaseUserProfile?>(null) }
    var isBusy by remember { mutableStateOf(false) }
    var errorNotice by remember { mutableStateOf<String?>(null) }
    var successNotice by remember { mutableStateOf<String?>(null) }
    var showAddTaskDialog by remember { mutableStateOf(false) }

    val executeLogin: (suspend () -> SuiteAuthOutcome) -> Unit = { action ->
        scope.launch {
            isBusy = true
            errorNotice = null
            when (val res = action()) {
                is SuiteAuthOutcome.Success -> {
                    userProfile = res.profile
                    successNotice = res.message
                    activeTab = 0
                    currentScreen = SuiteScreen.MainWorkspace
                }
                is SuiteAuthOutcome.Failure -> {
                    errorNotice = "[${res.code}] ${res.reason}"
                }
            }
            isBusy = false
        }
    }

    BackHandler(enabled = currentScreen != SuiteScreen.Login) {
        if (currentScreen == SuiteScreen.Profile) {
            currentScreen = SuiteScreen.MainWorkspace
        } else if (activeTab != 0) {
            activeTab = 0
        }
    }

    when (currentScreen) {
        SuiteScreen.Login -> SuiteLoginScreen(
            isBusy = isBusy,
            errorNotice = errorNotice,
            onGoogle = { executeLogin { ecosystem.signInGoogle(false) } },
            onTestError = { executeLogin { ecosystem.signInGoogle(true) } },
            onFacebook = { executeLogin { ecosystem.signInFacebook() } },
            onEmail = { email, pass -> executeLogin { ecosystem.signInEmail(email, pass) } },
            onPhone = { phone, otp -> executeLogin { ecosystem.signInPhoneOtp(phone, otp) } },
            onGuest = { executeLogin { ecosystem.signInGuest() } }
        )

        SuiteScreen.MainWorkspace -> {
            val user = userProfile ?: FirebaseUserProfile(
                uid = "uth_uid_default",
                displayName = "Minh Anh",
                contact = "minhanh@example.com",
                initials = "MA",
                provider = AuthProviderKind.GOOGLE
            )

            Scaffold(
                containerColor = BgSoft,
                bottomBar = {
                    SuiteBottomBar(
                        selectedTab = activeTab,
                        onSelectTab = { activeTab = it },
                        onQuickAddTask = { showAddTaskDialog = true }
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (activeTab) {
                        0 -> SuiteHomeTab(
                            user = user,
                            ecosystem = ecosystem,
                            successNotice = successNotice,
                            onDismissNotice = { successNotice = null },
                            onOpenProfile = { currentScreen = SuiteScreen.Profile },
                            onOpenFirebaseHub = { activeTab = 3 }
                        )

                        1 -> SuiteTasksAndStorageTab(
                            user = user,
                            ecosystem = ecosystem
                        )

                        2 -> SuiteMessagingAndGrowTab(
                            user = user,
                            ecosystem = ecosystem
                        )

                        3 -> SuiteAllServicesHubTab(
                            user = user,
                            ecosystem = ecosystem,
                            onOpenProfile = { currentScreen = SuiteScreen.Profile }
                        )
                    }
                }
            }

            if (showAddTaskDialog) {
                var title by remember { mutableStateOf("") }
                var dueTime by remember { mutableStateOf("20:00") }
                var category by remember { mutableStateOf("Học tập") }

                AlertDialog(
                    onDismissRequest = { showAddTaskDialog = false },
                    title = { Text("Thêm việc (Realtime Database)", fontWeight = FontWeight.Bold) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = title,
                                onValueChange = { title = it },
                                label = { Text("Tên công việc") },
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = dueTime,
                                onValueChange = { dueTime = it },
                                label = { Text("Giờ hạn chót") },
                                singleLine = true
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                for (cat in listOf("Học tập", "Cuộc sống")) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (category == cat) BrandBlue else Color(0xFFE2E8F0))
                                            .clickable { category = cat }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = cat,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (category == cat) Color.White else Color(0xFF334155)
                                        )
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                val uid = userProfile?.uid ?: "uth_uid"
                                ecosystem.addTask(uid, title, category, dueTime)
                                showAddTaskDialog = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                        ) {
                            Text("Đồng bộ lên Cloud")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showAddTaskDialog = false }) { Text("Hủy") }
                    }
                )
            }
        }

        SuiteScreen.Profile -> {
            val user = userProfile ?: FirebaseUserProfile(
                uid = "uth_uid_default",
                displayName = "Minh Anh",
                contact = "minhanh@example.com",
                initials = "MA",
                provider = AuthProviderKind.GOOGLE
            )
            SuiteProfileScreen(
                user = user,
                ecosystem = ecosystem,
                onBack = { currentScreen = SuiteScreen.MainWorkspace },
                onSignOut = {
                    ecosystem.signOut()
                    userProfile = null
                    currentScreen = SuiteScreen.Login
                }
            )
        }
    }
}

@Composable
private fun SuiteLoginScreen(
    isBusy: Boolean,
    errorNotice: String?,
    onGoogle: () -> Unit,
    onTestError: () -> Unit,
    onFacebook: () -> Unit,
    onEmail: (String, String) -> Unit,
    onPhone: (String, String) -> Unit,
    onGuest: () -> Unit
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
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(15.dp))
                        .background(BrandBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🔥", fontSize = 26.sp)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFFFF3E0))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Full Firebase Suite",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = FirebaseAmber
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Chào mừng đến với\nUTH Todo Cloud",
                fontSize = 26.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Tích hợp đầy đủ: Authentication, Realtime DB, Firestore, Cloud Storage, Messaging, Analytics, Remote Config, Crashlytics & AdMob.",
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = Color(0xFF64748B)
            )

            if (errorNotice != null) {
                Spacer(modifier = Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFFFEBEE))
                        .padding(12.dp)
                ) {
                    Text("❌ $errorNotice", fontSize = 12.sp, color = DangerRed, fontWeight = FontWeight.Medium)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(12.dp))
                    .clickable(enabled = !isBusy) { onGoogle() },
                contentAlignment = Alignment.Center
            ) {
                if (isBusy) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp, color = BrandBlue)
                } else {
                    Text("G   Tiếp tục với Google", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(onClick = onFacebook, modifier = Modifier.weight(1f)) {
                    Text("Facebook", fontSize = 12.sp)
                }
                OutlinedButton(onClick = { showEmailDialog = true }, modifier = Modifier.weight(1f)) {
                    Text("Email", fontSize = 12.sp)
                }
                OutlinedButton(onClick = { showPhoneDialog = true }, modifier = Modifier.weight(1f)) {
                    Text("Phone", fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = onTestError,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Test đăng nhập lỗi (Thông báo lỗi)", fontSize = 12.sp, color = DangerRed)
            }

            TextButton(onClick = onGuest) {
                Text("Dùng thử không cần tài khoản", color = BrandBlue, fontWeight = FontWeight.SemiBold)
            }
        }
    }

    if (showEmailDialog) {
        var email by remember { mutableStateOf("minhanh@example.com") }
        var password by remember { mutableStateOf("123456") }
        AlertDialog(
            onDismissRequest = { showEmailDialog = false },
            title = { Text("Firebase Email Auth", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, singleLine = true)
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    showEmailDialog = false
                    onEmail(email, password)
                }) { Text("Đăng nhập") }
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
            title = { Text("Firebase Phone OTP", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Số điện thoại") }, singleLine = true)
                    OutlinedTextField(value = otp, onValueChange = { otp = it }, label = { Text("OTP (123456)") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    showPhoneDialog = false
                    onPhone(phone, otp)
                }) { Text("Xác nhận") }
            },
            dismissButton = {
                TextButton(onClick = { showPhoneDialog = false }) { Text("Hủy") }
            }
        )
    }
}

// =========================================================================
// TAB 0: TRANG CHỦ UTH TODO (KHỚP GIAO DIỆN SLIDE 54 + ĐỒNG BỘ REALTIME DB & REMOTE CONFIG)
// =========================================================================
@Composable
private fun SuiteHomeTab(
    user: FirebaseUserProfile,
    ecosystem: FirebaseEcosystemManager,
    successNotice: String?,
    onDismissNotice: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenFirebaseHub: () -> Unit
) {
    val doneCount = ecosystem.tasks.count { it.isCompleted }
    val totalCount = ecosystem.tasks.size.coerceAtLeast(1)
    val percent = (doneCount * 100) / totalCount
    val studyLeft = ecosystem.tasks.count { it.category == "Học tập" && !it.isCompleted }
    val lifeLeft = ecosystem.tasks.count { it.category == "Cuộc sống" && !it.isCompleted }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        if (successNotice != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFE8F5E9))
                    .clickable { onDismissNotice() }
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("✓ $successNotice", fontSize = 12.sp, color = OkGreen, fontWeight = FontWeight.SemiBold)
                Text("✕", fontSize = 12.sp, color = OkGreen)
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Header: Avatar MA -> mở Profile, nút Firebase Hub bên phải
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
                    .padding(2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFDCE7FF)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(user.initials, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = BrandBlue)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text("Thứ Ba, 20 tháng 10", fontSize = 11.sp, color = Color(0xFF64748B))
                    Text("Chào ${user.displayName}!", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFFFFF3E0))
                    .clickable { onOpenFirebaseHub() }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text("🔥 10 Dịch vụ", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = FirebaseAmber)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Thẻ Tiến độ hôm nay (câu cổ vũ lấy từ Firebase Remote Config!)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(BrandBlue)
                .padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Tiến độ hôm nay", fontSize = 12.sp, color = Color.White.copy(alpha = 0.85f))
                Spacer(modifier = Modifier.height(4.dp))
                Text("$doneCount/${ecosystem.tasks.size} việc", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(modifier = Modifier.height(4.dp))
                Text(ecosystem.remoteMotivationBanner, fontSize = 12.sp, color = Color.White.copy(alpha = 0.92f))
            }

            Box(modifier = Modifier.size(62.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                    drawArc(Color.White.copy(alpha = 0.25f), 0f, 360f, false, style = stroke)
                    drawArc(Color.White, -90f, 360f * (percent / 100f), false, style = stroke)
                }
                Text("$percent%", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "☁️ ${ecosystem.realtimeSyncState}",
            fontSize = 11.sp,
            color = Color(0xFF0F766E)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 2 thẻ Học tập & Cuộc sống
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HomeCatCard("🎓", Color(0xFFE3ECFF), "Học tập", "$studyLeft việc còn lại", Modifier.weight(1f))
            HomeCatCard("🏠", Color(0xFFFFF3DC), "Cuộc sống", "$lifeLeft việc còn lại", Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Việc hôm nay", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
            Text(
                text = "Xem tất cả",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = BrandBlue,
                modifier = Modifier.clickable { onOpenFirebaseHub() }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            for (task in ecosystem.tasks) {
                val isStudy = task.category == "Học tập"
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White)
                        .clickable { ecosystem.toggleTask(user.uid, task.id) }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (task.isCompleted) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(BrandBlue),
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
                            text = task.title,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (task.isCompleted) Color(0xFF94A3B8) else Color(0xFF1E293B),
                            textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isStudy) Color(0xFFE3ECFF) else Color(0xFFFFF3DC))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = task.category,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isStudy) BrandBlue else Color(0xFFB86E00)
                                )
                            }
                            Text(task.dueTime, fontSize = 11.sp, color = Color(0xFF94A3B8))
                        }
                    }

                    Text("›", fontSize = 18.sp, color = Color(0xFFCBD5E1))
                }
            }
        }

        // Nhóm EARN trên Slide 54: AdMob Smart Banner (bật/tắt từ Remote Config)
        if (ecosystem.showPartnerAdBanner) {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFFFF8E1))
                    .border(1.dp, Color(0xFFFFE082), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("AdMob Smart Banner · EARN", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = FirebaseAmber)
                    Text("Khóa học Kotlin & Firebase thực chiến tại UTH", fontSize = 12.sp, color = Color(0xFF334155))
                }
                Text("Ad", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = FirebaseAmber)
            }
        }
    }
}

@Composable
private fun HomeCatCard(
    emoji: String,
    bg: Color,
    title: String,
    sub: String,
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
                .background(bg),
            contentAlignment = Alignment.Center
        ) {
            Text(emoji, fontSize = 16.sp)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
        Text(sub, fontSize = 11.sp, color = Color(0xFF64748B))
    }
}

// =========================================================================
// TAB 1: CLOUD STORAGE & QUẢN LÝ TỆP ĐÍNH KÈM CÔNG VIỆC
// =========================================================================
@Composable
private fun SuiteTasksAndStorageTab(
    user: FirebaseUserProfile,
    ecosystem: FirebaseEcosystemManager
) {
    var newFileName by remember { mutableStateOf("bai_tap_tuan_5.pdf") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(18.dp)
    ) {
        Text("Firebase Cloud Storage", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
        Text("Lưu trữ tài liệu học tập & ảnh đính kèm trên bucket uth-todo-firebase.appspot.com", fontSize = 12.sp, color = Color(0xFF64748B))

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = newFileName,
                onValueChange = { newFileName = it },
                label = { Text("Tên tệp tải lên Storage") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    ecosystem.uploadAttachmentToStorage(user.uid, newFileName)
                },
                colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
            ) {
                Text("Upload")
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(ecosystem.uploadedFiles) { file ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("📄 ${file.fileName}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("${file.sizeKb} KB · ${file.uploadedAt}", fontSize = 11.sp, color = Color(0xFF64748B))
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(file.cloudPath, fontSize = 11.sp, color = BrandBlue)
                }
            }
        }
    }
}

// =========================================================================
// TAB 2: CLOUD MESSAGING (FCM), NOTIFICATIONS & DYNAMIC INVITES (GROW)
// =========================================================================
@Composable
private fun SuiteMessagingAndGrowTab(
    user: FirebaseUserProfile,
    ecosystem: FirebaseEcosystemManager
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(18.dp)
    ) {
        Text("Cloud Messaging & Grow", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
        Text("FCM Token: ${ecosystem.fcmTokenPreview}", fontSize = 11.sp, color = Color(0xFF64748B))

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Đăng ký Topic: uth_todo_reminders", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text("Nhận thông báo nhắc hạn bài tập tự động", fontSize = 12.sp, color = Color(0xFF64748B))
            }
            Switch(
                checked = ecosystem.fcmTopicSubscribed,
                onCheckedChange = { ecosystem.toggleFcmTopic() }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = { ecosystem.refreshFcmTokenAndSendTestPush() },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
            ) {
                Text("Bắn Push FCM", fontSize = 12.sp)
            }
            OutlinedButton(
                onClick = { ecosystem.shareInviteDynamicLink(context, user.uid) },
                modifier = Modifier.weight(1f)
            ) {
                Text("Chia sẻ Invite Link", fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("Lịch sử thông báo FCM", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(ecosystem.notifications) { item ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("🔔 ${item.title}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(item.receivedAt, fontSize = 11.sp, color = Color(0xFF94A3B8))
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(item.body, fontSize = 12.sp, color = Color(0xFF475569))
                }
            }
        }
    }
}

// =========================================================================
// TAB 3: TRUNG TÂM TẤT CẢ DỊCH VỤ FIREBASE (DEVELOP + ANALYTICS + GROW + EARN)
// =========================================================================
@Composable
private fun SuiteAllServicesHubTab(
    user: FirebaseUserProfile,
    ecosystem: FirebaseEcosystemManager,
    onOpenProfile: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Trung tâm Firebase Suite", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                Text("Toàn bộ dịch vụ trên sơ đồ Firebase đã kích hoạt", fontSize = 12.sp, color = Color(0xFF64748B))
            }
            TextButton(onClick = onOpenProfile) {
                Text("Hồ sơ ›", fontWeight = FontWeight.Bold, color = BrandBlue)
            }
        }

        ServiceStatusCard("1. Authentication", "${user.provider.label} · UID: ${user.uid}", "Đang hoạt động")
        ServiceStatusCard("2. Realtime Database", ecosystem.realtimeSyncState, "Đồng bộ tức thì")
        ServiceStatusCard("3. Cloud Firestore", ecosystem.firestoreSyncState, "Đã kết nối")
        ServiceStatusCard("4. Cloud Storage", "Đã lưu ${ecosystem.uploadedFiles.size} tệp trên bucket Storage", "Sẵn sàng")
        ServiceStatusCard("5. Cloud Messaging (FCM)", "Topic subscribed: ${ecosystem.fcmTopicSubscribed}", "Active")

        // Nút thao tác trực tiếp cho Remote Config & Crashlytics
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("6. Remote Config & 7. Crashlytics", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(
                text = "Banner hiện tại: \"${ecosystem.remoteMotivationBanner}\" · Báo cáo lỗi Crashlytics đã gửi: ${ecosystem.crashlyticsReportCount}",
                fontSize = 12.sp,
                color = Color(0xFF475569)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { ecosystem.fetchAndActivateRemoteConfig() },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                ) {
                    Text("Fetch Remote Config", fontSize = 11.sp)
                }
                OutlinedButton(
                    onClick = { ecosystem.recordNonFatalCrashlyticsReport() },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Log Crashlytics", fontSize = 11.sp, color = DangerRed)
                }
            }
        }

        ServiceStatusCard("8. Hosting & Test Lab", "Web Portal: ${ecosystem.remoteHostingUrl} · Instrumentation Ready", "Configured")
        ServiceStatusCard("9. Dynamic Links / Invites & AdMob", "Quảng cáo AdMob: ${if (ecosystem.showPartnerAdBanner) "Đang bật" else "Đang ẩn"}", "Grow & Earn")

        // Nhật ký sự kiện Firebase Analytics trực tiếp
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF0F172A))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text("📊 10. Firebase Analytics Live Event Stream", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF38BDF8))
            for (entry in ecosystem.analyticsLogs.take(6)) {
                Text(
                    text = "[${entry.timestamp}] ${entry.eventName} (${entry.paramsSummary})",
                    fontSize = 11.sp,
                    color = Color(0xFFE2E8F0)
                )
            }
        }
    }
}

@Composable
private fun ServiceStatusCard(
    title: String,
    detail: String,
    badge: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF1E293B))
            Spacer(modifier = Modifier.height(2.dp))
            Text(detail, fontSize = 12.sp, color = Color(0xFF64748B))
        }
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(Color(0xFFE8F5E9))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(badge, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = OkGreen)
        }
    }
}

@Composable
private fun SuiteProfileScreen(
    user: FirebaseUserProfile,
    ecosystem: FirebaseEcosystemManager,
    onBack: () -> Unit,
    onSignOut: () -> Unit
) {
    val done = ecosystem.tasks.count { it.isCompleted }
    val pending = ecosystem.tasks.count { !it.isCompleted }
    val pct = (done * 100) / ecosystem.tasks.size.coerceAtLeast(1)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgSoft)
            .statusBarsPadding()
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "‹ Quay lại",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = BrandBlue,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .clickable { onBack() }
            )
            Text(
                text = "Hồ sơ Firebase",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .size(76.dp)
                .clip(CircleShape)
                .background(Color(0xFFDCE7FF)),
            contentAlignment = Alignment.Center
        ) {
            Text(user.initials, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = BrandBlue)
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(user.displayName, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(user.contact, fontSize = 13.sp, color = Color(0xFF64748B))

        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFFE8F5E9))
                .padding(horizontal = 12.dp, vertical = 5.dp)
        ) {
            Text("✓ ${user.provider.label}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = OkGreen)
        }

        Spacer(modifier = Modifier.height(22.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HomeCatCard("✅", Color(0xFFE8F5E9), "$done", "Việc đã xong", Modifier.weight(1f))
            HomeCatCard("⏳", Color(0xFFFFF3DC), "$pending", "Đang chờ", Modifier.weight(1f))
            HomeCatCard("📈", Color(0xFFE3ECFF), "$pct%", "Hoàn thành", Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.weight(1f))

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
            Text("[→  Đăng xuất", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = DangerRed)
        }
    }
}

@Composable
private fun SuiteBottomBar(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    onQuickAddTask: () -> Unit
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
                .padding(vertical = 8.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavSlot("🏠", "Trang chủ", selectedTab == 0) { onSelectTab(0) }
            BottomNavSlot("☁️", "Storage", selectedTab == 1) { onSelectTab(1) }

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(BrandBlue)
                    .clickable { onQuickAddTask() },
                contentAlignment = Alignment.Center
            ) {
                Text("+", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }

            BottomNavSlot("🔔", "Thông báo", selectedTab == 2) { onSelectTab(2) }
            BottomNavSlot("🔥", "Firebase", selectedTab == 3) { onSelectTab(3) }
        }
    }
}

@Composable
private fun BottomNavSlot(
    icon: String,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(icon, fontSize = 16.sp)
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) BrandBlue else Color(0xFF94A3B8)
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun UthFullFirebaseAppPreview() {
    MyApplicationTheme(darkTheme = false, dynamicColor = false) {
        UthFullFirebaseApp()
    }
}
