package com.example.myapplication

// =========================================================================
// TẦNG MODEL (MVVM): Định nghĩa cấu trúc dữ liệu Thông báo & Trạng thái UI
// =========================================================================

enum class NotificationKind {
    DUE_SOON,
    OVERDUE,
    WELL_DONE,
    REMINDER
}

data class NotificationItem(
    val id: Int,
    val title: String,
    val message: String,
    val timeText: String,
    val kind: NotificationKind,
    val isUnread: Boolean
)

data class NotificationUiState(
    val notifications: List<NotificationItem> = emptyList(),
    val secondsUntilClear: Int = 10
)
