package com.example.myapplication

import androidx.compose.runtime.mutableStateListOf

// =====================================================================
// TẤT CẢ DỮ LIỆU TRONG ỨNG DỤNG ĐỀU ĐƯỢC TỔ CHỨC BẰNG LẬP TRÌNH HƯỚNG ĐỐI TƯỢNG (OOP)
// =====================================================================

// 1. Lớp đóng gói thông tin thương hiệu & cấu hình màn hình khởi động (Splash)
class AppBrandConfig(
    val appName: String,
    val slogan: String,
    val versionLabel: String,
    val skipActionLabel: String
)

// 2. Các lớp mô tả dữ liệu minh họa cho từng bước Onboarding
class ChecklistPreviewRow(
    val isChecked: Boolean,
    val lineWidthFraction: Float
)

class CategoryPreviewCard(
    val badgeTitle: String,
    val badgeBgHex: Long,
    val badgeTextHex: Long
)

// 3. Lớp trừu tượng cơ sở cho một trang Onboarding (Kế thừa & Đa hình)
abstract class OnboardingStepModel(
    val stepNumber: Int,
    val title: String,
    val description: String,
    val actionButtonLabel: String
) {
    abstract fun isFinalStep(): Boolean
}

class OrganizeOnboardingStep(
    val previewRows: List<ChecklistPreviewRow>
) : OnboardingStepModel(
    stepNumber = 1,
    title = "Mọi việc, gọn trong một chỗ",
    description = "Ghi lại bài tập, việc nhà, lịch hẹn. Không còn quên việc nào.",
    actionButtonLabel = "Tiếp tục"
) {
    override fun isFinalStep(): Boolean = false
}

class CategorizeOnboardingStep(
    val categoryCards: List<CategoryPreviewCard>
) : OnboardingStepModel(
    stepNumber = 2,
    title = "Chia theo Học tập và Cuộc sống",
    description = "Mỗi việc có nhóm riêng, nhìn là biết hôm nay cần làm gì.",
    actionButtonLabel = "Tiếp tục"
) {
    override fun isFinalStep(): Boolean = false
}

class ReminderOnboardingStep(
    val sampleReminderLabel: String
) : OnboardingStepModel(
    stepNumber = 3,
    title = "Nhắc đúng lúc",
    description = "Bật thông báo để UTH Todo nhắc bạn trước hạn chót.",
    actionButtonLabel = "Bắt đầu ngay"
) {
    override fun isFinalStep(): Boolean = true
}

// 4. Phân loại công việc bằng OOP
enum class TodoGroupType(
    val label: String,
    val bgHex: Long,
    val textHex: Long
) {
    STUDY("Học tập", 0xFFE3ECFF, 0xFF2F55D4),
    LIFE("Cuộc sống", 0xFFFFF3DC, 0xFFB86E00)
}

// 5. Lớp trừu tượng Công việc (TodoTask) và các lớp con kế thừa
abstract class TodoTask(
    val id: Int,
    private var _title: String,
    private var _reminderTime: String,
    initialDone: Boolean = false
) {
    private var _isDone: Boolean = initialDone

    val title: String
        get() = _title

    val reminderTime: String
        get() = _reminderTime

    val isDone: Boolean
        get() = _isDone

    fun toggleStatus(): TodoTask {
        return cloneWithDone(!_isDone)
    }

    abstract fun getGroupType(): TodoGroupType
    protected abstract fun cloneWithDone(newDone: Boolean): TodoTask
}

class StudyTask(
    id: Int,
    title: String,
    reminderTime: String,
    val courseName: String,
    isDone: Boolean = false
) : TodoTask(id, title, reminderTime, isDone) {
    override fun getGroupType(): TodoGroupType = TodoGroupType.STUDY

    override fun cloneWithDone(newDone: Boolean): TodoTask {
        return StudyTask(id, title, reminderTime, courseName, newDone)
    }
}

class LifeTask(
    id: Int,
    title: String,
    reminderTime: String,
    val locationNote: String,
    isDone: Boolean = false
) : TodoTask(id, title, reminderTime, isDone) {
    override fun getGroupType(): TodoGroupType = TodoGroupType.LIFE

    override fun cloneWithDone(newDone: Boolean): TodoTask {
        return LifeTask(id, title, reminderTime, locationNote, newDone)
    }
}

// 6. Lớp quản lý toàn bộ dữ liệu và trạng thái điều hướng của UTH Todo V2
class UthTodoRepository {
    val brandConfig = AppBrandConfig(
        appName = "UTH Todo",
        slogan = "Việc học, việc nhà – gọn gàng mỗi ngày",
        versionLabel = "Phiên bản 2.1.0",
        skipActionLabel = "Bỏ qua"
    )

    private val _onboardingSteps: List<OnboardingStepModel> = listOf(
        OrganizeOnboardingStep(
            previewRows = listOf(
                ChecklistPreviewRow(isChecked = true, lineWidthFraction = 0.72f),
                ChecklistPreviewRow(isChecked = false, lineWidthFraction = 0.84f),
                ChecklistPreviewRow(isChecked = false, lineWidthFraction = 0.65f)
            )
        ),
        CategorizeOnboardingStep(
            categoryCards = listOf(
                CategoryPreviewCard("Học tập", 0xFFE3ECFF, 0xFF2F55D4),
                CategoryPreviewCard("Cuộc sống", 0xFFFFF3DC, 0xFFB86E00)
            )
        ),
        ReminderOnboardingStep(
            sampleReminderLabel = "Ôn bài Toán lúc 19:00"
        )
    )

    private val _tasks = mutableStateListOf<TodoTask>(
        StudyTask(
            id = 1,
            title = "Ôn bài Toán lúc 19:00",
            reminderTime = "19:00",
            courseName = "Toán cao cấp",
            isDone = false
        ),
        StudyTask(
            id = 2,
            title = "Nộp bài tập Navigation + OOP lên GitHub",
            reminderTime = "21:30",
            courseName = "Lập trình TBDD",
            isDone = true
        ),
        LifeTask(
            id = 3,
            title = "Dọn góc học tập & mua đồ dùng",
            reminderTime = "17:30",
            locationNote = "Ở nhà",
            isDone = false
        )
    )

    private var _nextId = 4

    fun getOnboardingSteps(): List<OnboardingStepModel> = _onboardingSteps

    fun getStepAt(index: Int): OnboardingStepModel = _onboardingSteps[index]

    fun getStepCount(): Int = _onboardingSteps.size

    fun getTasks(filterGroup: TodoGroupType?): List<TodoTask> {
        if (filterGroup == null) return _tasks
        val filtered = mutableListOf<TodoTask>()
        for (task in _tasks) {
            if (task.getGroupType() == filterGroup) {
                filtered.add(task)
            }
        }
        return filtered
    }

    fun toggleTaskById(taskId: Int) {
        val index = _tasks.indexOfFirst { it.id == taskId }
        if (index >= 0) {
            _tasks[index] = _tasks[index].toggleStatus()
        }
    }

    fun addNewTask(title: String, reminderTime: String, groupType: TodoGroupType) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        val cleanTime = reminderTime.trim().ifEmpty { "20:00" }
        val createdTask: TodoTask = when (groupType) {
            TodoGroupType.STUDY -> StudyTask(
                id = _nextId++,
                title = cleanTitle,
                reminderTime = cleanTime,
                courseName = "Môn học UTH"
            )
            TodoGroupType.LIFE -> LifeTask(
                id = _nextId++,
                title = cleanTitle,
                reminderTime = cleanTime,
                locationNote = "Cá nhân"
            )
        }
        _tasks.add(0, createdTask)
    }
}
