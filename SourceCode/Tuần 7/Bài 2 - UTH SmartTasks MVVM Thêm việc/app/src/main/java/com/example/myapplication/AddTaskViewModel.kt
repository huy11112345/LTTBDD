package com.example.myapplication

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class DueDateOption(val label: String) {
    TODAY("Hôm nay"),
    TOMORROW("Ngày mai"),
    THIS_WEEK("Tuần này");

    fun resolveIsoDate(referenceDate: String): String = when (this) {
        TODAY -> referenceDate
        TOMORROW -> "2026-10-21"
        THIS_WEEK -> "2026-10-25"
    }
}

data class AddTaskUiState(
    val title: String = "",
    val note: String = "",
    val category: TaskCategory = TaskCategory.STUDY,
    val dueDateOption: DueDateOption = DueDateOption.TODAY,
    val time: String = "19:00",
    val remind: Boolean = true,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val isSaving: Boolean = false,
    val errorText: String? = null
) {
    val canSave: Boolean
        get() = title.trim().isNotEmpty() && !isSaving
}

/**
 * ViewModel chuyên trách màn hình "Việc mới" theo chuẩn kiến trúc MVVM:
 * - StateFlow bất biến một chiều (Unidirectional Data Flow)
 * - Xử lý kiểm tra hợp lệ (validation) và gọi POST /mock/teach/tasks qua Repository
 */
class AddTaskViewModel(
    private val repository: SmartTasksRepository = SmartTasksRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddTaskUiState())
    val uiState: StateFlow<AddTaskUiState> = _uiState.asStateFlow()

    fun onTitleChange(value: String) {
        _uiState.update { it.copy(title = value, errorText = null) }
    }

    fun onNoteChange(value: String) {
        _uiState.update { it.copy(note = value) }
    }

    fun onCategoryChange(category: TaskCategory) {
        _uiState.update { it.copy(category = category) }
    }

    fun onDateOptionChange(option: DueDateOption) {
        _uiState.update { it.copy(dueDateOption = option) }
    }

    fun onTimeChange(newTime: String) {
        _uiState.update { it.copy(time = newTime) }
    }

    fun onRemindChange(enabled: Boolean) {
        _uiState.update { it.copy(remind = enabled) }
    }

    fun onPriorityChange(priority: TaskPriority) {
        _uiState.update { it.copy(priority = priority) }
    }

    fun resetForm() {
        _uiState.value = AddTaskUiState()
    }

    fun saveNewTask(
        nextId: Int,
        referenceDate: String,
        onSavedSuccess: (SmartTask, String) -> Unit
    ) {
        val current = _uiState.value
        val cleanTitle = current.title.trim()
        if (cleanTitle.isEmpty()) {
            _uiState.update { it.copy(errorText = "Vui lòng nhập tên công việc") }
            return
        }

        val createdTask = SmartTask(
            id = nextId,
            title = cleanTitle,
            note = current.note.trim(),
            category = current.category,
            date = current.dueDateOption.resolveIsoDate(referenceDate),
            time = current.time,
            priority = current.priority,
            remind = current.remind,
            done = false,
            subtasks = emptyList()
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorText = null) }
            val result = repository.createTask(createdTask)
            _uiState.update { it.copy(isSaving = false) }

            val statusMessage = result.fold(
                onSuccess = { "Đã lưu \"$cleanTitle\" và đồng bộ lên API thành công!" },
                onFailure = { err -> "Đã lưu \"$cleanTitle\" trên máy (API: ${err.toFriendlyMessage()})" }
            )
            resetForm()
            onSavedSuccess(createdTask, statusMessage)
        }
    }
}
