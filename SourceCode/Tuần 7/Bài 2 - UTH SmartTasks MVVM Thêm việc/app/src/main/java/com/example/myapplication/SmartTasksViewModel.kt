package com.example.myapplication

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import java.time.LocalDate

sealed interface LoadState {
    data object Loading : LoadState
    data object Success : LoadState
    data class Error(val message: String) : LoadState
}

/**
 * ViewModel giữ state cho 3 flow: Trang chủ, Danh sách, Chi tiết.
 * - Mọi request chạy trong viewModelScope (tự huỷ khi màn hình bị huỷ).
 * - Cập nhật lạc quan (optimistic update): UI đổi ngay, request PATCH/DELETE chạy nền.
 */
class SmartTasksViewModel(
    private val repository: SmartTasksRepository = SmartTasksRepository()
) : ViewModel() {

    val tasks = mutableStateListOf<SmartTask>()

    var listState by mutableStateOf<LoadState>(LoadState.Loading)
        private set
    var detailTask by mutableStateOf<SmartTask?>(null)
        private set
    var detailLoading by mutableStateOf(false)
        private set
    var message by mutableStateOf<String?>(null)
        private set
    var lastLatencyMs by mutableLongStateOf(0L)
        private set

    // Những task đã sửa cục bộ -> không bị dữ liệu server ghi đè khi mở chi tiết
    private val locallyEdited = mutableSetOf<Int>()

    /** Ngày "hôm nay" của bộ dữ liệu mẫu (ngày sớm nhất trong API: 2026-10-20). */
    val referenceDate: String
        get() = tasks.minOfOrNull { it.date } ?: LocalDate.now().toString()

    init {
        loadTasks()
    }

    fun consumeMessage() {
        message = null
    }

    // ---------------- GET /mock/teach/tasks ----------------
    fun loadTasks() {
        viewModelScope.launch {
            listState = LoadState.Loading
            val startedAt = System.currentTimeMillis()
            repository.fetchTasks()
                .onSuccess { remote ->
                    lastLatencyMs = System.currentTimeMillis() - startedAt
                    tasks.clear()
                    tasks.addAll(remote.sortedWith(compareBy({ it.date }, { it.time })))
                    locallyEdited.clear()
                    listState = LoadState.Success
                }
                .onFailure { error ->
                    listState = LoadState.Error(error.toFriendlyMessage())
                }
        }
    }

    // ---------------- GET /mock/teach/tasks/{id} ----------------
    fun openDetail(id: Int) {
        detailTask = tasks.firstOrNull { it.id == id }
        if (id in locallyEdited) return

        viewModelScope.launch {
            detailLoading = true
            repository.fetchTaskDetail(id)
                .onSuccess { remote ->
                    if (id !in locallyEdited) {
                        detailTask = remote
                        replaceLocal(remote)
                    }
                }
                .onFailure { error ->
                    if (detailTask == null) message = "Không tải được chi tiết: ${error.toFriendlyMessage()}"
                }
            detailLoading = false
        }
    }

    // ---------------- PATCH /mock/teach/tasks/{id} ----------------
    fun toggleDone(id: Int) {
        val current = tasks.firstOrNull { it.id == id } ?: return
        val newDone = !current.done
        updateTask(id, mapOf("done" to newDone)) { it.copy(done = newDone) }
    }

    fun toggleSubtask(id: Int, index: Int) {
        val current = tasks.firstOrNull { it.id == id } ?: return
        if (index !in current.subtasks.indices) return
        val newSubtasks = current.subtasks.mapIndexed { i, sub ->
            if (i == index) sub.copy(done = !sub.done) else sub
        }
        updateTask(id, mapOf("subtasks" to newSubtasks.toPatchBody())) { it.copy(subtasks = newSubtasks) }
    }

    fun addSubtask(id: Int, title: String) {
        val clean = title.trim()
        if (clean.isEmpty()) return
        val current = tasks.firstOrNull { it.id == id } ?: return
        val newSubtasks = current.subtasks + SubTask(clean, false)
        updateTask(id, mapOf("subtasks" to newSubtasks.toPatchBody())) { it.copy(subtasks = newSubtasks) }
    }

    fun removeSubtask(id: Int, index: Int) {
        val current = tasks.firstOrNull { it.id == id } ?: return
        if (index !in current.subtasks.indices) return
        val newSubtasks = current.subtasks.filterIndexed { i, _ -> i != index }
        updateTask(id, mapOf("subtasks" to newSubtasks.toPatchBody())) { it.copy(subtasks = newSubtasks) }
    }

    fun editTask(id: Int, title: String, note: String) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        updateTask(id, mapOf("title" to cleanTitle, "note" to note.trim())) {
            it.copy(title = cleanTitle, note = note.trim())
        }
    }

    private fun updateTask(id: Int, patch: Map<String, Any>, transform: (SmartTask) -> SmartTask) {
        val index = tasks.indexOfFirst { it.id == id }
        if (index < 0) return
        val updated = transform(tasks[index])
        tasks[index] = updated
        if (detailTask?.id == id) detailTask = updated
        locallyEdited += id

        viewModelScope.launch {
            repository.patchTask(id, patch).onFailure { error ->
                message = "Đã lưu trên máy, đồng bộ server lỗi: ${error.toFriendlyMessage()}"
            }
        }
    }

    // ---------------- DELETE /mock/teach/tasks/{id} ----------------
    fun deleteTask(id: Int) {
        val removed = tasks.firstOrNull { it.id == id } ?: return
        tasks.remove(removed)
        if (detailTask?.id == id) detailTask = null
        message = "Đã xoá \"${removed.title}\""

        viewModelScope.launch {
            repository.deleteTask(id).onFailure { error ->
                message = "Đã xoá trên máy, server báo: ${error.toFriendlyMessage()}"
            }
        }
    }

    // ---------------- POST /mock/teach/tasks ----------------
    fun addTask(title: String, category: TaskCategory, priority: TaskPriority, time: String) {
        val clean = title.trim()
        if (clean.isEmpty()) return
        val newTask = SmartTask(
            id = (tasks.maxOfOrNull { it.id } ?: 0) + 1,
            title = clean,
            note = "",
            category = category,
            date = referenceDate,
            time = time.trim().ifEmpty { "20:00" },
            priority = priority,
            remind = true,
            done = false,
            subtasks = emptyList()
        )
        val sorted = (tasks + newTask).sortedWith(compareBy({ it.date }, { it.time }))
        tasks.clear()
        tasks.addAll(sorted)
        locallyEdited += newTask.id
        message = "Đã thêm \"$clean\""

        viewModelScope.launch {
            repository.createTask(newTask).onFailure { error ->
                message = "Đã thêm trên máy, server báo: ${error.toFriendlyMessage()}"
            }
        }
    }

    fun insertCreatedTask(created: SmartTask, statusMessage: String) {
        val sorted = (tasks + created).sortedWith(compareBy({ it.date }, { it.time }))
        tasks.clear()
        tasks.addAll(sorted)
        locallyEdited += created.id
        message = statusMessage
    }

    private fun replaceLocal(task: SmartTask) {
        val index = tasks.indexOfFirst { it.id == task.id }
        if (index >= 0) tasks[index] = task
    }
}
