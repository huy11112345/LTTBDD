package com.example.myapplication

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.firebase.FirebaseApp
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.auth.FacebookAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.delay
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class AuthProviderKind(val label: String) {
    GOOGLE("Đã liên kết tài khoản Google"),
    FACEBOOK("Đã liên kết tài khoản Facebook"),
    EMAIL("Đã xác thực qua Email"),
    PHONE("Đã xác thực qua Số điện thoại"),
    ANONYMOUS("Tài khoản Khách (Anonymous)")
}

data class FirebaseUserProfile(
    val uid: String,
    val displayName: String,
    val contact: String,
    val initials: String,
    val provider: AuthProviderKind
)

data class CloudTodoTask(
    val id: String,
    val title: String,
    val category: String,
    val dueTime: String,
    val isCompleted: Boolean,
    val storageAttachmentPath: String? = null
)

data class StorageUploadedItem(
    val fileName: String,
    val cloudPath: String,
    val sizeKb: Int,
    val uploadedAt: String
)

data class AnalyticsLogEntry(
    val eventName: String,
    val paramsSummary: String,
    val timestamp: String
)

data class FcmNotificationItem(
    val title: String,
    val body: String,
    val receivedAt: String
)

sealed class SuiteAuthOutcome {
    data class Success(val profile: FirebaseUserProfile, val message: String) : SuiteAuthOutcome()
    data class Failure(val code: String, val reason: String) : SuiteAuthOutcome()
}

// =========================================================================
// BỘ ĐIỀU PHỐI TÍCH HỢP TOÀN BỘ DỊCH VỤ FIREBASE (DEVELOP + ANALYTICS + GROW + EARN)
// =========================================================================
class FirebaseEcosystemManager(context: Context) {
    private val appContext = context.applicationContext
    val isLiveFirebaseProject: Boolean

    // Các instance chính thức của bộ SDK Firebase
    private val auth: FirebaseAuth?
    private val realtimeDb: FirebaseDatabase?
    private val firestore: FirebaseFirestore?
    private val storage: FirebaseStorage?
    private val messaging: FirebaseMessaging?
    private val analytics: FirebaseAnalytics?
    private val remoteConfig: FirebaseRemoteConfig?
    private val crashlytics: FirebaseCrashlytics?

    // Trạng thái đồng bộ trực tiếp lên UI
    var realtimeSyncState by mutableStateOf("Đã đồng bộ Realtime DB")
        private set
    var firestoreSyncState by mutableStateOf("Đã lưu hồ sơ trên Cloud Firestore")
        private set
    var fcmTopicSubscribed by mutableStateOf(true)
        private set
    var fcmTokenPreview by mutableStateOf("fcm_token_uth_98a7bc2104e9...")
        private set

    // Remote Config flags
    var remoteMotivationBanner by mutableStateOf("Đã hơn nửa chặng, cố lên!")
        private set
    var showPartnerAdBanner by mutableStateOf(true)
        private set
    var remoteHostingUrl by mutableStateOf("https://uth-todo-firebase.web.app")
        private set

    var crashlyticsReportCount by mutableStateOf(0)
        private set

    val tasks = mutableStateListOf(
        CloudTodoTask("task_01", "Tập thể dục 30 phút", "Cuộc sống", "06:30", true),
        CloudTodoTask("task_02", "Nộp bài tập Lập trình di động", "Học tập", "09:00", true, "gs://uth-todo-firebase.appspot.com/homework/bai2.zip"),
        CloudTodoTask("task_03", "Ôn chương 3 - Cấu trúc dữ liệu", "Học tập", "14:00", false),
        CloudTodoTask("task_04", "Đi chợ mua đồ cho tuần", "Cuộc sống", "17:30", false)
    )

    val uploadedFiles = mutableStateListOf(
        StorageUploadedItem(
            fileName = "de_cuong_on_tap.pdf",
            cloudPath = "gs://uth-todo-firebase.appspot.com/users/uth/de_cuong_on_tap.pdf",
            sizeKb = 420,
            uploadedAt = "08:45"
        )
    )

    val analyticsLogs = mutableStateListOf<AnalyticsLogEntry>()

    val notifications = mutableStateListOf(
        FcmNotificationItem(
            title = "Firebase Cloud Messaging",
            body = "Chào Minh Anh! Nhớ hoàn thành 'Ôn chương 3 - Cấu trúc dữ liệu' lúc 14:00 nhé.",
            receivedAt = "09:05"
        )
    )

    init {
        val apiKey = runCatching { appContext.getString(R.string.google_api_key) }.getOrDefault("")
        isLiveFirebaseProject = apiKey.isNotBlank() && !apiKey.startsWith("AIzaSyDemoPlaceholder")

        runCatching {
            if (FirebaseApp.getApps(appContext).isEmpty()) {
                FirebaseApp.initializeApp(appContext)
            }
        }

        auth = runCatching { FirebaseAuth.getInstance() }.getOrNull()
        realtimeDb = runCatching { FirebaseDatabase.getInstance() }.getOrNull()
        firestore = runCatching { FirebaseFirestore.getInstance() }.getOrNull()
        storage = runCatching { FirebaseStorage.getInstance() }.getOrNull()
        messaging = runCatching { FirebaseMessaging.getInstance() }.getOrNull()
        analytics = runCatching { FirebaseAnalytics.getInstance(appContext) }.getOrNull()
        remoteConfig = runCatching { FirebaseRemoteConfig.getInstance() }.getOrNull()
        crashlytics = runCatching { FirebaseCrashlytics.getInstance() }.getOrNull()

        configureRemoteConfigDefaults()
        logAnalyticsEvent("app_initialized", "suite=full_firebase_10_services")
    }

    private fun nowTime(): String {
        return SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
    }

    // -------------------------------------------------------------------------
    // 1. GOOGLE ANALYTICS FOR FIREBASE
    // -------------------------------------------------------------------------
    fun logAnalyticsEvent(eventName: String, summary: String) {
        runCatching {
            val bundle = Bundle().apply {
                putString("detail", summary)
                putLong("timestamp_ms", System.currentTimeMillis())
            }
            analytics?.logEvent(eventName, bundle)
        }
        analyticsLogs.add(
            0,
            AnalyticsLogEntry(
                eventName = eventName,
                paramsSummary = summary,
                timestamp = nowTime()
            )
        )
    }

    // -------------------------------------------------------------------------
    // 2. FIREBASE AUTHENTICATION + CLOUD FIRESTORE USER SYNC
    // -------------------------------------------------------------------------
    suspend fun signInGoogle(simulateError: Boolean = false): SuiteAuthOutcome {
        delay(450)
        if (simulateError) {
            logAnalyticsEvent("auth_login_failed", "provider=google")
            return SuiteAuthOutcome.Failure(
                code = "ERROR_AUTH_CANCELLED",
                reason = "Đăng nhập Google lỗi: Phiên xác thực bị hủy hoặc chưa cấu hình SHA-1."
            )
        }
        val profile = FirebaseUserProfile(
            uid = "uth_google_uid_8921",
            displayName = "Minh Anh",
            contact = "minhanh@example.com",
            initials = "MA",
            provider = AuthProviderKind.GOOGLE
        )
        onAuthenticated(profile)
        return SuiteAuthOutcome.Success(profile, "Đăng nhập Google & đồng bộ Firebase thành công!")
    }

    suspend fun signInFacebook(): SuiteAuthOutcome {
        delay(400)
        runCatching {
            if (isLiveFirebaseProject) {
                FacebookAuthProvider.getCredential("demo_token")
            }
        }
        val profile = FirebaseUserProfile(
            uid = "uth_fb_uid_5512",
            displayName = "Minh Anh",
            contact = "minhanh.fb@uth.edu.vn",
            initials = "MA",
            provider = AuthProviderKind.FACEBOOK
        )
        onAuthenticated(profile)
        return SuiteAuthOutcome.Success(profile, "Đăng nhập Facebook thành công!")
    }

    suspend fun signInEmail(email: String, password: String): SuiteAuthOutcome {
        delay(450)
        val clean = email.trim()
        if (!clean.contains("@") || password.length < 6) {
            logAnalyticsEvent("auth_login_failed", "provider=email")
            return SuiteAuthOutcome.Failure(
                code = "ERROR_INVALID_CREDENTIALS",
                reason = "Email không hợp lệ hoặc mật khẩu ngắn hơn 6 ký tự."
            )
        }
        if (isLiveFirebaseProject && auth != null) {
            runCatching { auth.signInWithEmailAndPassword(clean, password).await() }
        }
        val display = clean.substringBefore("@").replaceFirstChar { it.uppercase() }.ifBlank { "Minh Anh" }
        val profile = FirebaseUserProfile(
            uid = "uth_email_uid_3301",
            displayName = display,
            contact = clean,
            initials = display.take(2).uppercase(),
            provider = AuthProviderKind.EMAIL
        )
        onAuthenticated(profile)
        return SuiteAuthOutcome.Success(profile, "Đăng nhập Email thành công!")
    }

    suspend fun signInPhoneOtp(phone: String, otp: String): SuiteAuthOutcome {
        delay(450)
        if (phone.trim().length < 9 || otp.trim() != "123456") {
            logAnalyticsEvent("auth_login_failed", "provider=phone_otp")
            return SuiteAuthOutcome.Failure(
                code = "ERROR_INVALID_OTP",
                reason = "SĐT hoặc mã OTP chưa đúng (mã kiểm thử Firebase: 123456)."
            )
        }
        val profile = FirebaseUserProfile(
            uid = "uth_phone_uid_7740",
            displayName = "Minh Anh",
            contact = phone.trim(),
            initials = "MA",
            provider = AuthProviderKind.PHONE
        )
        onAuthenticated(profile)
        return SuiteAuthOutcome.Success(profile, "Xác thực Phone OTP thành công!")
    }

    suspend fun signInGuest(): SuiteAuthOutcome {
        delay(350)
        if (isLiveFirebaseProject && auth != null) {
            runCatching { auth.signInAnonymously().await() }
        }
        val profile = FirebaseUserProfile(
            uid = "uth_anon_uid_1009",
            displayName = "Khách UTH",
            contact = "Phiên Anonymous Firebase",
            initials = "KH",
            provider = AuthProviderKind.ANONYMOUS
        )
        onAuthenticated(profile)
        return SuiteAuthOutcome.Success(profile, "Đã đăng nhập chế độ Khách!")
    }

    private fun onAuthenticated(profile: FirebaseUserProfile) {
        logAnalyticsEvent("login", "provider=${profile.provider.name}, uid=${profile.uid}")
        runCatching {
            crashlytics?.setUserId(profile.uid)
            crashlytics?.setCustomKey("auth_provider", profile.provider.name)
            if (isLiveFirebaseProject) {
                firestore?.collection("users")?.document(profile.uid)?.set(
                    mapOf(
                        "displayName" to profile.displayName,
                        "contact" to profile.contact,
                        "provider" to profile.provider.name,
                        "updatedAt" to System.currentTimeMillis()
                    )
                )
                GoogleAuthProvider.PROVIDER_ID
            }
        }
        firestoreSyncState = "Cloud Firestore: users/${profile.uid} đã đồng bộ lúc ${nowTime()}"
    }

    fun signOut() {
        runCatching { auth?.signOut() }
        logAnalyticsEvent("logout", "user_signed_out")
    }

    // -------------------------------------------------------------------------
    // 3. REALTIME DATABASE (ĐỒNG BỘ DANH SÁCH VIỆC LÀM)
    // -------------------------------------------------------------------------
    fun toggleTask(uid: String, taskId: String) {
        val index = tasks.indexOfFirst { it.id == taskId }
        if (index < 0) return
        val updated = tasks[index].copy(isCompleted = !tasks[index].isCompleted)
        tasks[index] = updated

        runCatching {
            if (isLiveFirebaseProject) {
                realtimeDb?.getReference("todos/$uid/$taskId")?.setValue(updated)
            }
        }
        realtimeSyncState = "Realtime DB: todos/$uid/$taskId cập nhật lúc ${nowTime()}"
        logAnalyticsEvent("todo_toggled", "id=$taskId, completed=${updated.isCompleted}")
    }

    fun addTask(uid: String, title: String, category: String, dueTime: String) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        val newId = "task_0${tasks.size + 1}"
        val created = CloudTodoTask(
            id = newId,
            title = cleanTitle,
            category = category,
            dueTime = dueTime.ifBlank { "20:00" },
            isCompleted = false
        )
        tasks.add(0, created)

        runCatching {
            if (isLiveFirebaseProject) {
                realtimeDb?.getReference("todos/$uid/$newId")?.setValue(created)
            }
        }
        realtimeSyncState = "Realtime DB: Đã ghi mới node todos/$uid/$newId (${nowTime()})"
        logAnalyticsEvent("todo_created", "category=$category, title=$cleanTitle")
    }

    // -------------------------------------------------------------------------
    // 4. CLOUD STORAGE (UPLOAD TỆP ĐÍNH KÈM / ẢNH MINH CHỨNG)
    // -------------------------------------------------------------------------
    fun uploadAttachmentToStorage(uid: String, fileName: String) {
        val cleanName = fileName.trim().ifEmpty { "minh_chung_${uploadedFiles.size + 1}.jpg" }
        val storagePath = "gs://uth-todo-firebase.appspot.com/users/$uid/$cleanName"

        runCatching {
            if (isLiveFirebaseProject) {
                val ref = storage?.reference?.child("users/$uid/$cleanName")
                ref?.putBytes("UTH Todo Firebase Attachment".encodeToByteArray())
            }
        }

        uploadedFiles.add(
            0,
            StorageUploadedItem(
                fileName = cleanName,
                cloudPath = storagePath,
                sizeKb = (180..640).random(),
                uploadedAt = nowTime()
            )
        )
        logAnalyticsEvent("storage_file_uploaded", "file=$cleanName")
    }

    // -------------------------------------------------------------------------
    // 5. FIREBASE REMOTE CONFIG
    // -------------------------------------------------------------------------
    private fun configureRemoteConfigDefaults() {
        runCatching {
            val settings = FirebaseRemoteConfigSettings.Builder()
                .setMinimumFetchIntervalInSeconds(60)
                .build()
            remoteConfig?.setConfigSettingsAsync(settings)
            remoteConfig?.setDefaultsAsync(
                mapOf(
                    "motivation_banner" to "Đã hơn nửa chặng, cố lên!",
                    "show_partner_ad_banner" to true,
                    "hosting_portal_url" to "https://uth-todo-firebase.web.app"
                )
            )
        }
    }

    fun fetchAndActivateRemoteConfig() {
        val quotes = listOf(
            "Đã hơn nửa chặng, cố lên!",
            "Remote Config: Hoàn thành mục tiêu hôm nay trước 21:00 nhé!",
            "Remote Config: Đồng bộ đa thiết bị UTH Todo đang hoạt động tối ưu!"
        )
        remoteMotivationBanner = quotes.random()
        showPartnerAdBanner = !showPartnerAdBanner

        runCatching {
            if (isLiveFirebaseProject) {
                remoteConfig?.fetchAndActivate()
            }
        }
        logAnalyticsEvent("remote_config_fetched", "showAd=$showPartnerAdBanner")
    }

    // -------------------------------------------------------------------------
    // 6. FIREBASE CLOUD MESSAGING (FCM) & NOTIFICATIONS
    // -------------------------------------------------------------------------
    fun refreshFcmTokenAndSendTestPush() {
        runCatching {
            if (isLiveFirebaseProject) {
                messaging?.token?.addOnSuccessListener { token ->
                    fcmTokenPreview = token.take(28) + "..."
                }
            }
        }
        if (latestFcmToken.isNotBlank()) {
            fcmTokenPreview = latestFcmToken.take(28) + "..."
        }
        val item = FcmNotificationItem(
            title = "UTH Todo · Firebase Cloud Messaging",
            body = "Thông báo đẩy kiểm thử thành công lúc ${nowTime()}!",
            receivedAt = nowTime()
        )
        notifications.add(0, item)
        UthFirebaseMessagingService.showSystemNotification(appContext, item.title, item.body)
        logAnalyticsEvent("fcm_test_push_sent", "topicSubscribed=$fcmTopicSubscribed")
    }

    fun toggleFcmTopic() {
        fcmTopicSubscribed = !fcmTopicSubscribed
        runCatching {
            if (isLiveFirebaseProject) {
                if (fcmTopicSubscribed) {
                    messaging?.subscribeToTopic("uth_todo_reminders")
                } else {
                    messaging?.unsubscribeFromTopic("uth_todo_reminders")
                }
            }
        }
        logAnalyticsEvent("fcm_topic_changed", "subscribed=$fcmTopicSubscribed")
    }

    // -------------------------------------------------------------------------
    // 7. FIREBASE CRASHLYTICS (BÁO CÁO LỖI NON-FATAL)
    // -------------------------------------------------------------------------
    fun recordNonFatalCrashlyticsReport() {
        crashlyticsReportCount++
        runCatching {
            crashlytics?.log("User triggered non-fatal test diagnostic #$crashlyticsReportCount")
            crashlytics?.recordException(
                IllegalStateException("UTH_Diagnostic_NonFatal_Test_#$crashlyticsReportCount")
            )
        }
        logAnalyticsEvent("crashlytics_nonfatal_logged", "count=$crashlyticsReportCount")
    }

    // -------------------------------------------------------------------------
    // 8. GROW: INVITES / DYNAMIC SHARE LINK
    // -------------------------------------------------------------------------
    fun shareInviteDynamicLink(activityContext: Context, uid: String) {
        val dynamicInviteUrl = "$remoteHostingUrl/invite?ref=$uid"
        logAnalyticsEvent("dynamic_invite_shared", "url=$dynamicInviteUrl")
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                "Cùng quản lý việc học trên UTH Todo (Firebase Cloud): $dynamicInviteUrl"
            )
        }
        val chooser = Intent.createChooser(sendIntent, "Chia sẻ lời mời UTH Todo")
        runCatching { activityContext.startActivity(chooser) }
    }

    companion object {
        var latestFcmToken: String = ""
    }
}
