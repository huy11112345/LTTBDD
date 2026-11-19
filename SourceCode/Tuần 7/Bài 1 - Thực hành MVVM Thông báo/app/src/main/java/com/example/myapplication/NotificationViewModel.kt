package com.example.myapplication

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// =========================================================================
// TẦNG VIEWMODEL (MVVM):
// 1. Tạo danh sách thông báo ban đầu trong ViewModel (StateFlow một chiều)
// 2. Sau đúng 10 giây tự động đưa danh sách về rỗng -> View tự chuyển sang emptyView
// =========================================================================
class NotificationViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(NotificationUiState())
    val uiState: StateFlow<NotificationUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    init {
        resetSampleNotificationsAndStartCountdown()
    }

    fun resetSampleNotificationsAndStartCountdown() {
        timerJob?.cancel()
        _uiState.value = NotificationUiState(
            notifications = buildInitialNotifications(),
            secondsUntilClear = 10
        )

        timerJob = viewModelScope.launch {
            for (remaining in 9 downTo 1) {
                delay(1_000)
                _uiState.update { it.copy(secondsUntilClear = remaining) }
            }
            delay(1_000)
            // Sau 10 giây, đưa danh sách thông báo về rỗng -> hiển thị emptyView
            _uiState.update {
                it.copy(
                    notifications = emptyList(),
                    secondsUntilClear = 0
                )
            }
        }
    }

    fun markAllAsRead() {
        _uiState.update { state ->
            state.copy(
                notifications = state.notifications.map { it.copy(isUnread = false) }
            )
        }
    }

    fun clearImmediately() {
        timerJob?.cancel()
        _uiState.update {
            it.copy(notifications = emptyList(), secondsUntilClear = 0)
        }
    }

    private fun buildInitialNotifications(): List<NotificationItem> = listOf(
        NotificationItem(
            id = 1,
            title = "Sắp đến hạn",
            message = "Ôn chương 3 – Cấu trúc dữ liệu lúc 14:00.",
            timeText = "13:45",
            kind = NotificationKind.DUE_SOON,
            isUnread = true
        ),
        NotificationItem(
            id = 2,
            title = "Đã quá hạn",
            message = "Bài đọc tham khảo môn Mạng máy tính chưa xong.",
            timeText = "10:10",
            kind = NotificationKind.OVERDUE,
            isUnread = true
        ),
        NotificationItem(
            id = 3,
            title = "Làm tốt lắm!",
            message = "Bạn đã xong 2 việc trong sáng nay.",
            timeText = "11:30",
            kind = NotificationKind.WELL_DONE,
            isUnread = false
        ),
        NotificationItem(
            id = 4,
            title = "Nhắc việc",
            message = "Họp nhóm đồ án trong tuần này.",
            timeText = "Hôm qua",
            kind = NotificationKind.REMINDER,
            isUnread = false
        )
    )
}
