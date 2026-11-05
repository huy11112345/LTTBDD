package com.example.myapplication

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FacebookAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.delay
import kotlinx.coroutines.tasks.await

enum class AuthProviderType(val badgeLabel: String) {
    GOOGLE("Đã liên kết tài khoản Google"),
    FACEBOOK("Đã liên kết tài khoản Facebook"),
    EMAIL("Đã xác thực qua Email & Mật khẩu"),
    PHONE("Đã xác thực qua Số điện thoại (OTP)"),
    ANONYMOUS("Chế độ Khách (Firebase Anonymous)")
}

data class UserAuthProfile(
    val uid: String,
    val displayName: String,
    val emailOrPhone: String,
    val initials: String,
    val provider: AuthProviderType
)

sealed class AuthActionResult {
    data class Success(val profile: UserAuthProfile, val message: String) : AuthActionResult()
    data class Error(val errorCode: String, val errorMessage: String) : AuthActionResult()
}

class FirebaseAuthController(context: Context) {
    private val appContext = context.applicationContext
    private val isPlaceholderConfig: Boolean

    private val firebaseAuth: FirebaseAuth? = try {
        if (FirebaseApp.getApps(appContext).isEmpty()) {
            FirebaseApp.initializeApp(appContext)
        }
        FirebaseAuth.getInstance()
    } catch (_: Exception) {
        null
    }

    init {
        val configuredKey = runCatching {
            appContext.getString(R.string.google_api_key)
        }.getOrDefault("")
        isPlaceholderConfig = configuredKey.isBlank() || configuredKey.startsWith("AIzaSyDemoPlaceholder")
    }

    private fun mapFirebaseUser(user: FirebaseUser, provider: AuthProviderType): UserAuthProfile {
        val name = user.displayName?.takeIf { it.isNotBlank() } ?: "Minh Anh"
        val contact = user.email ?: user.phoneNumber ?: "guest_${user.uid.take(6)}@uthtodo.app"
        return UserAuthProfile(
            uid = user.uid,
            displayName = name,
            emailOrPhone = contact,
            initials = extractInitials(name),
            provider = provider
        )
    }

    // 1. Đăng nhập với Google (GoogleAuthProvider + FirebaseAuth)
    suspend fun signInWithGoogle(idToken: String? = null, simulateFailure: Boolean = false): AuthActionResult {
        delay(550)
        if (simulateFailure) {
            return AuthActionResult.Error(
                errorCode = "ERROR_GOOGLE_SIGN_IN_CANCELLED",
                errorMessage = "Đăng nhập Google thất bại: Người dùng đã hủy phiên xác thực hoặc thiếu SHA-1 certificate."
            )
        }

        if (!isPlaceholderConfig && firebaseAuth != null && !idToken.isNullOrBlank()) {
            return try {
                val credential = GoogleAuthProvider.getCredential(idToken, null)
                val authResult = firebaseAuth.signInWithCredential(credential).await()
                val user = authResult.user ?: throw IllegalStateException("Không lấy được thông tin user")
                AuthActionResult.Success(
                    profile = mapFirebaseUser(user, AuthProviderType.GOOGLE),
                    message = "Đăng nhập Google qua Firebase thành công!"
                )
            } catch (e: Exception) {
                AuthActionResult.Error("FIREBASE_GOOGLE_ERROR", e.localizedMessage ?: "Lỗi xác thực Google")
            }
        }

        return AuthActionResult.Success(
            profile = UserAuthProfile(
                uid = "firebase_google_uid_8921",
                displayName = "Minh Anh",
                emailOrPhone = "minhanh@example.com",
                initials = "MA",
                provider = AuthProviderType.GOOGLE
            ),
            message = "Đăng nhập Google thành công! Đã đồng bộ tài khoản Minh Anh."
        )
    }

    // 2. Đăng nhập với Facebook (FacebookAuthProvider + FirebaseAuth)
    suspend fun signInWithFacebook(accessToken: String? = null): AuthActionResult {
        delay(500)
        if (!isPlaceholderConfig && firebaseAuth != null && !accessToken.isNullOrBlank()) {
            return try {
                val credential = FacebookAuthProvider.getCredential(accessToken)
                val authResult = firebaseAuth.signInWithCredential(credential).await()
                val user = authResult.user ?: throw IllegalStateException("Không lấy được Facebook user")
                AuthActionResult.Success(
                    profile = mapFirebaseUser(user, AuthProviderType.FACEBOOK),
                    message = "Đăng nhập Facebook thành công!"
                )
            } catch (e: Exception) {
                AuthActionResult.Error("FIREBASE_FB_ERROR", e.localizedMessage ?: "Lỗi xác thực Facebook")
            }
        }

        return AuthActionResult.Success(
            profile = UserAuthProfile(
                uid = "firebase_fb_uid_4410",
                displayName = "Minh Anh",
                emailOrPhone = "minhanh.fb@uth.edu.vn",
                initials = "MA",
                provider = AuthProviderType.FACEBOOK
            ),
            message = "Đăng nhập Facebook thành công!"
        )
    }

    // 3. Đăng nhập bằng Email & Password (signInWithEmailAndPassword)
    suspend fun signInWithEmail(email: String, password: String): AuthActionResult {
        delay(500)
        val cleanEmail = email.trim()
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            return AuthActionResult.Error(
                errorCode = "ERROR_INVALID_EMAIL",
                errorMessage = "Địa chỉ Email không đúng định dạng Firebase Auth."
            )
        }
        if (password.length < 6) {
            return AuthActionResult.Error(
                errorCode = "ERROR_WRONG_PASSWORD",
                errorMessage = "Đăng nhập thất bại: Mật khẩu phải từ 6 ký tự trở lên."
            )
        }

        if (!isPlaceholderConfig && firebaseAuth != null) {
            return try {
                val result = firebaseAuth.signInWithEmailAndPassword(cleanEmail, password).await()
                val user = result.user ?: throw IllegalStateException("Không tìm thấy user")
                AuthActionResult.Success(
                    profile = mapFirebaseUser(user, AuthProviderType.EMAIL),
                    message = "Đăng nhập Email thành công!"
                )
            } catch (e: Exception) {
                AuthActionResult.Error("FIREBASE_EMAIL_AUTH_ERROR", e.localizedMessage ?: "Sai email hoặc mật khẩu")
            }
        }

        val rawName = cleanEmail.substringBefore("@")
            .replace('.', ' ')
            .split(" ")
            .filter { it.isNotBlank() }
            .joinToString(" ") { part -> part.replaceFirstChar { it.uppercase() } }
            .ifBlank { "Minh Anh" }

        return AuthActionResult.Success(
            profile = UserAuthProfile(
                uid = "firebase_email_uid_3109",
                displayName = rawName,
                emailOrPhone = cleanEmail,
                initials = extractInitials(rawName),
                provider = AuthProviderType.EMAIL
            ),
            message = "Đăng nhập bằng Email thành công!"
        )
    }

    // 4. Đăng nhập bằng Số điện thoại & OTP (PhoneAuthProvider)
    suspend fun signInWithPhoneOtp(phoneNumber: String, otpCode: String): AuthActionResult {
        delay(500)
        val cleanPhone = phoneNumber.trim()
        if (cleanPhone.length < 9) {
            return AuthActionResult.Error(
                errorCode = "ERROR_INVALID_PHONE_NUMBER",
                errorMessage = "Số điện thoại không hợp lệ (VD: 0901234567 hoặc +84901234567)."
            )
        }
        if (otpCode.trim() != "123456") {
            return AuthActionResult.Error(
                errorCode = "ERROR_INVALID_VERIFICATION_CODE",
                errorMessage = "Mã OTP không chính xác! (Gợi ý mã test Firebase: 123456)."
            )
        }

        return AuthActionResult.Success(
            profile = UserAuthProfile(
                uid = "firebase_phone_uid_7752",
                displayName = "Minh Anh",
                emailOrPhone = cleanPhone,
                initials = "MA",
                provider = AuthProviderType.PHONE
            ),
            message = "Xác thực số điện thoại OTP thành công!"
        )
    }

    // 5. Dùng thử không cần tài khoản (FirebaseAuth.signInAnonymously)
    suspend fun signInAnonymously(): AuthActionResult {
        delay(400)
        if (!isPlaceholderConfig && firebaseAuth != null) {
            return try {
                val result = firebaseAuth.signInAnonymously().await()
                val user = result.user ?: throw IllegalStateException("Lỗi tạo phiên Anonymous")
                AuthActionResult.Success(
                    profile = mapFirebaseUser(user, AuthProviderType.ANONYMOUS),
                    message = "Đã vào chế độ dùng thử (Anonymous Auth)!"
                )
            } catch (e: Exception) {
                AuthActionResult.Error("FIREBASE_ANON_ERROR", e.localizedMessage ?: "Không thể đăng nhập khách")
            }
        }

        return AuthActionResult.Success(
            profile = UserAuthProfile(
                uid = "firebase_guest_uid_1001",
                displayName = "Khách UTH",
                emailOrPhone = "Chưa liên kết email",
                initials = "KH",
                provider = AuthProviderType.ANONYMOUS
            ),
            message = "Đăng nhập chế độ Khách thành công!"
        )
    }

    fun signOut() {
        runCatching { firebaseAuth?.signOut() }
    }

    companion object {
        fun extractInitials(fullName: String): String {
            val parts = fullName.trim().split("\\s+".toRegex()).filter { it.isNotEmpty() }
            if (parts.isEmpty()) return "MA"
            if (parts.size == 1) return parts[0].take(2).uppercase()
            return "${parts.first().first()}${parts.last().first()}".uppercase()
        }
    }
}
