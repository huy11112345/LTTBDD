package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.MyApplicationTheme

private val SkyBlue = Color(0xFF3E92F2)
private val UthTeal = Color(0xFF0A7E78)
private val UthRed = Color(0xFFD63B2F)
private val InputBg = Color(0xFFF8FAFC)
private val InputBorder = Color(0xFFE2E8F0)

// Đối tượng đóng gói dữ liệu truyền qua các màn hình (Data Flow Model)
data class PasswordResetFlowData(
    val email: String,
    val otp: String,
    val password: String
)

// Hệ thống Route thể hiện rõ luồng dữ liệu truyền tiến (1 -> 2 -> 3 -> 4) và trả ngược (4 -> 1)
sealed class ResetNavRoute {
    data class EnterEmail(val returnedData: PasswordResetFlowData? = null) : ResetNavRoute()
    data class VerifyOtp(val email: String) : ResetNavRoute()
    data class CreatePassword(val email: String, val otp: String) : ResetNavRoute()
    data class ConfirmSubmission(val flowData: PasswordResetFlowData) : ResetNavRoute()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyApplicationTheme(darkTheme = false, dynamicColor = false) {
                SmartTasksDataFlowApp()
            }
        }
    }
}

@Composable
fun SmartTasksDataFlowApp() {
    val navStack = remember {
        mutableStateListOf<ResetNavRoute>(ResetNavRoute.EnterEmail())
    }
    val currentRoute = navStack.last()

    val popBack: () -> Unit = {
        if (navStack.size > 1) {
            navStack.removeAt(navStack.lastIndex)
        }
    }

    BackHandler(enabled = navStack.size > 1) {
        popBack()
    }

    when (val route = currentRoute) {
        is ResetNavRoute.EnterEmail -> ForgetPasswordScreen(
            returnedData = route.returnedData,
            onNext = { email ->
                navStack.add(ResetNavRoute.VerifyOtp(email = email))
            }
        )

        is ResetNavRoute.VerifyOtp -> VerifyCodeScreen(
            email = route.email,
            onBack = popBack,
            onNext = { otp ->
                navStack.add(
                    ResetNavRoute.CreatePassword(
                        email = route.email,
                        otp = otp
                    )
                )
            }
        )

        is ResetNavRoute.CreatePassword -> CreateNewPasswordScreen(
            email = route.email,
            otp = route.otp,
            onBack = popBack,
            onNext = { newPassword ->
                navStack.add(
                    ResetNavRoute.ConfirmSubmission(
                        flowData = PasswordResetFlowData(
                            email = route.email,
                            otp = route.otp,
                            password = newPassword
                        )
                    )
                )
            }
        )

        is ResetNavRoute.ConfirmSubmission -> ConfirmResetScreen(
            flowData = route.flowData,
            onBack = popBack,
            onSubmit = { confirmedData ->
                // Truyền ngược dữ liệu (email, otp, pass) từ màn hình 4 về lại màn hình 1
                navStack.clear()
                navStack.add(ResetNavRoute.EnterEmail(returnedData = confirmedData))
            }
        )
    }
}

@Composable
private fun UthSmartTasksHeader(
    showBackButton: Boolean,
    onBack: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp)
        ) {
            if (showBackButton && onBack != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(SkyBlue)
                        .clickable { onBack() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "‹",
                        color = Color.White,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Cụm Logo UTH + SmartTasks
        Text(
            text = "UTH",
            fontSize = 32.sp,
            fontWeight = FontWeight.ExtraBold,
            fontFamily = FontFamily.Serif,
            color = UthTeal,
            letterSpacing = 1.sp
        )
        Text(
            text = "UNIVERSITY\nOF TRANSPORT\nHOCHIMINH CITY",
            fontSize = 8.sp,
            lineHeight = 10.sp,
            fontWeight = FontWeight.Bold,
            color = UthRed,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "SmartTasks",
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            color = SkyBlue
        )
    }
}

// =========================================================================
// MÀN HÌNH 1: FORGET PASSWORD (NHẬP EMAIL & NHẬN KẾT QUẢ TRẢ VỀ TỪ MÀN HÌNH 4)
// =========================================================================
@Composable
private fun ForgetPasswordScreen(
    returnedData: PasswordResetFlowData?,
    onNext: (String) -> Unit
) {
    var email by remember(returnedData) {
        mutableStateOf(returnedData?.email ?: "")
    }
    var errorMessage by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        UthSmartTasksHeader(showBackButton = false)

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "Forget Password?",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1E293B)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Enter your Email, we will send you a verification code.",
            fontSize = 12.sp,
            lineHeight = 18.sp,
            color = Color(0xFF64748B),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(22.dp))

        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                errorMessage = ""
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            leadingIcon = {
                Text("✉", fontSize = 16.sp, color = Color(0xFF94A3B8))
            },
            placeholder = {
                Text("Your Email", fontSize = 14.sp, color = Color(0xFF94A3B8))
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = InputBg,
                unfocusedContainerColor = InputBg,
                focusedBorderColor = SkyBlue,
                unfocusedBorderColor = InputBorder
            )
        )

        if (errorMessage.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = errorMessage,
                fontSize = 12.sp,
                color = UthRed,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        Button(
            onClick = {
                val cleanEmail = email.trim()
                if (cleanEmail.isEmpty() || !cleanEmail.contains("@")) {
                    errorMessage = "Vui lòng nhập địa chỉ Email hợp lệ (VD: uth@gmail.com)"
                } else {
                    onNext(cleanEmail)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(24.dp),
            colors = ButtonDefaults.buttonColors(containerColor = SkyBlue)
        ) {
            Text("Next", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }

        // Khung màu xanh nhạt hiển thị dữ liệu (email, otp, pass) truyền về từ màn hình 4
        if (returnedData != null) {
            Spacer(modifier = Modifier.height(28.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFFDCEAFB))
                    .padding(20.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Dữ liệu nhận về từ màn hình Confirm",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E3A8A)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Email: ${returnedData.email}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = UthRed
                    )
                    Text(
                        text = "OTP: ${returnedData.otp}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = UthRed
                    )
                    Text(
                        text = "Pass: ${returnedData.password}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = UthRed
                    )
                }
            }
        }
    }
}

// =========================================================================
// MÀN HÌNH 2: VERIFY CODE (NHẬN EMAIL TỪ MÀN 1 -> NHẬP OTP -> TRUYỀN SANG MÀN 3)
// =========================================================================
@Composable
private fun VerifyCodeScreen(
    email: String,
    onBack: () -> Unit,
    onNext: (String) -> Unit
) {
    val otpLength = 5
    val digits = remember { mutableStateListOf("", "", "", "", "") }
    val focusRequesters = remember { List(otpLength) { FocusRequester() } }
    var errorMessage by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        UthSmartTasksHeader(showBackButton = true, onBack = onBack)

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "Verify Code",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1E293B)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Enter the code\nwe just sent you on your registered Email\n($email)",
            fontSize = 12.sp,
            lineHeight = 18.sp,
            color = Color(0xFF64748B),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        // 5 ô nhập mã OTP theo đúng thiết kế màn hình Verification
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            for (index in 0 until otpLength) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFF1F5F9))
                        .border(
                            width = 1.dp,
                            color = if (digits[index].isNotEmpty()) SkyBlue else Color(0xFFE2E8F0),
                            shape = RoundedCornerShape(10.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    BasicTextField(
                        value = digits[index],
                        onValueChange = { value ->
                            errorMessage = ""
                            val filtered = value.filter { it.isDigit() }
                            if (filtered.length <= 1) {
                                digits[index] = filtered
                                if (filtered.isNotEmpty() && index < otpLength - 1) {
                                    focusRequesters[index + 1].requestFocus()
                                }
                            } else {
                                // Hỗ trợ dán nhanh chuỗi OTP
                                for (offset in filtered.indices) {
                                    if (index + offset < otpLength) {
                                        digits[index + offset] = filtered[offset].toString()
                                    }
                                }
                                val targetFocus = minOf(index + filtered.length, otpLength - 1)
                                focusRequesters[targetFocus].requestFocus()
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        textStyle = TextStyle(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E293B),
                            textAlign = TextAlign.Center
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequesters[index])
                    )
                }
            }
        }

        if (errorMessage.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = errorMessage, fontSize = 12.sp, color = UthRed)
        }

        Spacer(modifier = Modifier.height(26.dp))

        Button(
            onClick = {
                val combinedOtp = digits.joinToString("")
                if (combinedOtp.length < otpLength) {
                    errorMessage = "Vui lòng nhập đủ $otpLength chữ số mã xác thực"
                } else {
                    onNext(combinedOtp)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(24.dp),
            colors = ButtonDefaults.buttonColors(containerColor = SkyBlue)
        ) {
            Text("Next", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

// =========================================================================
// MÀN HÌNH 3: CREATE NEW PASSWORD (NHẬN EMAIL + OTP -> TẠO PASSWORD -> MÀN 4)
// =========================================================================
@Composable
private fun CreateNewPasswordScreen(
    email: String,
    otp: String,
    onBack: () -> Unit,
    onNext: (String) -> Unit
) {
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        UthSmartTasksHeader(showBackButton = true, onBack = onBack)

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "Create new password",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1E293B)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Your new password must be different from\npreviously used password",
            fontSize = 12.sp,
            lineHeight = 18.sp,
            color = Color(0xFF64748B),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(22.dp))

        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                errorMessage = ""
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            leadingIcon = { Text("🔒", fontSize = 15.sp) },
            trailingIcon = {
                TextButton(onClick = { showPassword = !showPassword }) {
                    Text(if (showPassword) "Ẩn" else "Hiện", fontSize = 12.sp, color = SkyBlue)
                }
            },
            placeholder = { Text("Password", fontSize = 14.sp, color = Color(0xFF94A3B8)) },
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = InputBg,
                unfocusedContainerColor = InputBg,
                focusedBorderColor = SkyBlue,
                unfocusedBorderColor = InputBorder
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = confirmPassword,
            onValueChange = {
                confirmPassword = it
                errorMessage = ""
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            leadingIcon = { Text("🔒", fontSize = 15.sp) },
            placeholder = { Text("Confirm Password", fontSize = 14.sp, color = Color(0xFF94A3B8)) },
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = InputBg,
                unfocusedContainerColor = InputBg,
                focusedBorderColor = SkyBlue,
                unfocusedBorderColor = InputBorder
            )
        )

        if (errorMessage.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = errorMessage,
                fontSize = 12.sp,
                color = UthRed,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (password.length < 4) {
                    errorMessage = "Mật khẩu phải có ít nhất 4 ký tự"
                } else if (password != confirmPassword) {
                    errorMessage = "Mật khẩu xác nhận không khớp"
                } else {
                    onNext(password)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(24.dp),
            colors = ButtonDefaults.buttonColors(containerColor = SkyBlue)
        ) {
            Text("Next", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Đang đặt mật khẩu cho: $email (OTP: $otp)",
            fontSize = 11.sp,
            color = Color(0xFF94A3B8)
        )
    }
}

// =========================================================================
// MÀN HÌNH 4: CONFIRM (HIỂN THỊ EMAIL + OTP + PASSWORD & TRẢ KẾT QUẢ VỀ MÀN 1)
// =========================================================================
@Composable
private fun ConfirmResetScreen(
    flowData: PasswordResetFlowData,
    onBack: () -> Unit,
    onSubmit: (PasswordResetFlowData) -> Unit
) {
    var showPassword by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        UthSmartTasksHeader(showBackButton = true, onBack = onBack)

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "Confirm",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1E293B)
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "We are here to help you!",
            fontSize = 12.sp,
            color = Color(0xFF64748B)
        )

        Spacer(modifier = Modifier.height(22.dp))

        // Ô 1: Email nhận từ Màn hình 1
        OutlinedTextField(
            value = flowData.email,
            onValueChange = {},
            readOnly = true,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            leadingIcon = { Text("👤", fontSize = 15.sp) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = InputBg,
                unfocusedContainerColor = InputBg,
                focusedBorderColor = InputBorder,
                unfocusedBorderColor = InputBorder
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Ô 2: Mã OTP nhận từ Màn hình 2
        OutlinedTextField(
            value = flowData.otp,
            onValueChange = {},
            readOnly = true,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            leadingIcon = { Text("✉", fontSize = 15.sp) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = InputBg,
                unfocusedContainerColor = InputBg,
                focusedBorderColor = InputBorder,
                unfocusedBorderColor = InputBorder
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Ô 3: Password nhận từ Màn hình 3
        OutlinedTextField(
            value = flowData.password,
            onValueChange = {},
            readOnly = true,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            leadingIcon = { Text("🔒", fontSize = 15.sp) },
            trailingIcon = {
                TextButton(onClick = { showPassword = !showPassword }) {
                    Text(if (showPassword) "Ẩn" else "Hiện", fontSize = 12.sp, color = SkyBlue)
                }
            },
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = InputBg,
                unfocusedContainerColor = InputBg,
                focusedBorderColor = InputBorder,
                unfocusedBorderColor = InputBorder
            )
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Nút Summit theo đúng nhãn trong thiết kế -> trả dữ liệu về màn hình 1
        Button(
            onClick = { onSubmit(flowData) },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(24.dp),
            colors = ButtonDefaults.buttonColors(containerColor = SkyBlue)
        ) {
            Text("Summit", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SmartTasksDataFlowAppPreview() {
    MyApplicationTheme(darkTheme = false, dynamicColor = false) {
        SmartTasksDataFlowApp()
    }
}
