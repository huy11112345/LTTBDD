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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.ui.theme.MyApplicationTheme

private val RoyalBlue = Color(0xFF2F55D4)
private val SoftScreenBg = Color(0xFFF5F7FB)
private val StudyBadgeBg = Color(0xFFE3ECFF)
private val LifeBadgeBg = Color(0xFFFFF3DC)
private val LifeBadgeText = Color(0xFFB86E00)
private val UrgentRedBg = Color(0xFFFFEBEE)
private val UrgentRedText = Color(0xFFD32F2F)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyApplicationTheme(darkTheme = false, dynamicColor = false) {
                SmartTasksRootApp()
            }
        }
    }
}

@Composable
fun SmartTasksRootApp(
    vm: SmartTasksViewModel = viewModel(),
    addTaskVm: AddTaskViewModel = viewModel()
) {
    var activeTab by remember { mutableIntStateOf(0) } // 0: Trang chủ, 1: Danh sách
    var openedTaskId by remember { mutableStateOf<Int?>(null) }
    var showCreateScreen by remember { mutableStateOf(false) }

    BackHandler(enabled = showCreateScreen || openedTaskId != null || activeTab != 0) {
        when {
            showCreateScreen -> showCreateScreen = false
            openedTaskId != null -> openedTaskId = null
            else -> activeTab = 0
        }
    }

    if (showCreateScreen) {
        val nextId = (vm.tasks.maxOfOrNull { it.id } ?: 0) + 1
        AddNewTaskMvvmScreen(
            addVm = addTaskVm,
            nextId = nextId,
            referenceDate = vm.referenceDate,
            onCancel = { showCreateScreen = false },
            onTaskCreated = { createdTask, msg ->
                vm.insertCreatedTask(createdTask, msg)
                showCreateScreen = false
            }
        )
    } else if (openedTaskId != null) {
        val task = vm.detailTask ?: vm.tasks.firstOrNull { it.id == openedTaskId }
        TaskDetailFlowScreen(
            task = task,
            isLoading = vm.detailLoading,
            referenceDate = vm.referenceDate,
            onBack = { openedTaskId = null },
            onToggleDone = { id -> vm.toggleDone(id) },
            onToggleSubtask = { id, idx -> vm.toggleSubtask(id, idx) },
            onAddSubtask = { id, title -> vm.addSubtask(id, title) },
            onRemoveSubtask = { id, idx -> vm.removeSubtask(id, idx) },
            onEditTask = { id, title, note -> vm.editTask(id, title, note) },
            onDeleteTask = { id ->
                vm.deleteTask(id)
                openedTaskId = null
            }
        )
    } else {
        Scaffold(
            containerColor = SoftScreenBg,
            bottomBar = {
                SmartTasksBottomBar(
                    selectedTab = activeTab,
                    onSelectTab = { tab ->
                        if (tab <= 1) activeTab = tab else vm.loadTasks()
                    },
                    onAddClick = { showCreateScreen = true }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (val state = vm.listState) {
                    LoadState.Loading -> LoadingStateView()
                    is LoadState.Error -> ErrorStateView(
                        errorMessage = state.message,
                        onRetry = { vm.loadTasks() }
                    )
                    LoadState.Success -> {
                        if (activeTab == 0) {
                            HomeFlowScreen(
                                tasks = vm.tasks,
                                referenceDate = vm.referenceDate,
                                latencyMs = vm.lastLatencyMs,
                                bannerMessage = vm.message,
                                onDismissBanner = { vm.consumeMessage() },
                                onRefresh = { vm.loadTasks() },
                                onViewAllClick = { activeTab = 1 },
                                onToggleDone = { vm.toggleDone(it) },
                                onOpenTask = { id ->
                                    vm.openDetail(id)
                                    openedTaskId = id
                                }
                            )
                        } else {
                            TaskListFlowScreen(
                                tasks = vm.tasks,
                                referenceDate = vm.referenceDate,
                                onToggleDone = { vm.toggleDone(it) },
                                onOpenTask = { id ->
                                    vm.openDetail(id)
                                    openedTaskId = id
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// FLOW 1: TRANG CHỦ (UI + GET /mock/teach/tasks + THỐNG KÊ HÔM NAY) — SLIDE 86
// =========================================================================
@Composable
private fun HomeFlowScreen(
    tasks: List<SmartTask>,
    referenceDate: String,
    latencyMs: Long,
    bannerMessage: String?,
    onDismissBanner: () -> Unit,
    onRefresh: () -> Unit,
    onViewAllClick: () -> Unit,
    onToggleDone: (Int) -> Unit,
    onOpenTask: (Int) -> Unit
) {
    val todayTasks = tasks.filter { it.date == referenceDate }.ifEmpty { tasks }
    val doneToday = todayTasks.count { it.done }
    val totalToday = todayTasks.size.coerceAtLeast(1)
    val percent = (doneToday * 100) / totalToday

    val studyLeft = tasks.count { it.category == TaskCategory.STUDY && !it.done }
    val lifeLeft = tasks.count { it.category == TaskCategory.LIFE && !it.done }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        if (bannerMessage != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFE8F5E9))
                    .clickable { onDismissBanner() }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(bannerMessage, fontSize = 12.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Medium)
                Text("✕", fontSize = 12.sp, color = Color(0xFF2E7D32))
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Header: Avatar K + Ngày + Chào bạn! + nút tải lại API
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(StudyBadgeBg),
                    contentAlignment = Alignment.Center
                ) {
                    Text("K", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = RoyalBlue)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text("Thứ Ba, 20 tháng 10", fontSize = 11.sp, color = Color(0xFF64748B))
                    Text("Chào bạn!", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                        .clickable { onRefresh() }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text("↻ ${latencyMs}ms", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = RoyalBlue)
                }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🔔", fontSize = 15.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Thẻ Tiến độ hôm nay
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(RoyalBlue)
                .padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Tiến độ hôm nay", fontSize = 12.sp, color = Color.White.copy(alpha = 0.85f))
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$doneToday/${todayTasks.size} việc",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (percent >= 50) "Đã hơn nửa chặng, cố lên!" else "Bắt đầu hoàn thành từng việc nhé!",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.9f)
                )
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

        Spacer(modifier = Modifier.height(14.dp))

        // 2 thẻ Học tập & Cuộc sống
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CategoryStatCard("🎓", StudyBadgeBg, "Học tập", "$studyLeft việc còn lại", Modifier.weight(1f))
            CategoryStatCard("🏠", LifeBadgeBg, "Cuộc sống", "$lifeLeft việc còn lại", Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(20.dp))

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
                color = RoyalBlue,
                modifier = Modifier.clickable { onViewAllClick() }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            for (task in todayTasks) {
                TaskCardRow(
                    task = task,
                    timeText = task.time,
                    showUrgentBadge = false,
                    onToggleDone = { onToggleDone(task.id) },
                    onOpenDetail = { onOpenTask(task.id) }
                )
            }
        }
    }
}

// =========================================================================
// FLOW 2: DANH SÁCH (TÌM KIẾM + LỌC NHÓM + CẦN LÀM / ĐÃ XONG) — SLIDE 87
// =========================================================================
@Composable
private fun TaskListFlowScreen(
    tasks: List<SmartTask>,
    referenceDate: String,
    onToggleDone: (Int) -> Unit,
    onOpenTask: (Int) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<TaskCategory?>(null) }

    val filtered = tasks.filter { task ->
        val matchesCategory = selectedCategory == null || task.category == selectedCategory
        val matchesSearch = searchQuery.isBlank() ||
            task.title.contains(searchQuery.trim(), ignoreCase = true) ||
            task.note.contains(searchQuery.trim(), ignoreCase = true)
        matchesCategory && matchesSearch
    }

    val pendingList = filtered.filter { !it.done }
    val completedList = filtered.filter { it.done }
    val totalUnfinished = tasks.count { !it.done }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Danh sách", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
            Text("$totalUnfinished việc chưa xong", fontSize = 12.sp, color = Color(0xFF64748B))
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Thanh tìm kiếm công việc
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFEDF1F7))
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("🔍", fontSize = 14.sp)
            Spacer(modifier = Modifier.width(8.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (searchQuery.isEmpty()) {
                    Text("Tìm công việc", fontSize = 14.sp, color = Color(0xFF94A3B8))
                }
                BasicTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    singleLine = true,
                    textStyle = TextStyle(fontSize = 14.sp, color = Color(0xFF1E293B)),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Hàng chip lọc: Tất cả | Học tập | Cuộc sống
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterPill(label = "Tất cả", selected = selectedCategory == null) {
                selectedCategory = null
            }
            for (cat in TaskCategory.entries) {
                FilterPill(label = cat.label, selected = selectedCategory == cat) {
                    selectedCategory = cat
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Nhóm CẦN LÀM
        Text(
            text = "CẦN LÀM",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF64748B),
            letterSpacing = 0.5.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            for (task in pendingList) {
                TaskCardRow(
                    task = task,
                    timeText = formatRelativeDateLabel(task.date, task.time, referenceDate),
                    showUrgentBadge = task.priority == TaskPriority.HIGH,
                    onToggleDone = { onToggleDone(task.id) },
                    onOpenDetail = { onOpenTask(task.id) }
                )
            }
        }

        if (completedList.isNotEmpty()) {
            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "ĐÃ XONG",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF64748B),
                letterSpacing = 0.5.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                for (task in completedList) {
                    TaskCardRow(
                        task = task,
                        timeText = "",
                        showUrgentBadge = false,
                        onToggleDone = { onToggleDone(task.id) },
                        onOpenDetail = { onOpenTask(task.id) }
                    )
                }
            }
        }
    }
}

// =========================================================================
// FLOW 3: CHI TIẾT CÔNG VIỆC (GET / PATCH / DELETE /mock/teach/tasks/{id}) — SLIDE 88
// =========================================================================
@Composable
private fun TaskDetailFlowScreen(
    task: SmartTask?,
    isLoading: Boolean,
    referenceDate: String,
    onBack: () -> Unit,
    onToggleDone: (Int) -> Unit,
    onToggleSubtask: (Int, Int) -> Unit,
    onAddSubtask: (Int, String) -> Unit,
    onRemoveSubtask: (Int, Int) -> Unit,
    onEditTask: (Int, String, String) -> Unit,
    onDeleteTask: (Int) -> Unit
) {
    var newSubtaskTitle by remember { mutableStateOf("") }
    var showEditDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftScreenBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        // Thanh đầu trang: < Trang chủ | Sửa
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "‹ Trang chủ",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = RoyalBlue,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { onBack() }
                    .padding(vertical = 4.dp, horizontal = 2.dp)
            )

            if (task != null) {
                Text(
                    text = "Sửa",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = RoyalBlue,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { showEditDialog = true }
                        .padding(vertical = 4.dp, horizontal = 6.dp)
                )
            }
        }

        if (task == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = RoyalBlue)
            }
            return@Column
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(14.dp))

            // Nhãn Học tập / Cuộc sống + Mức độ ưu tiên
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                val isStudy = task.category == TaskCategory.STUDY
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isStudy) StudyBadgeBg else LifeBadgeBg)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = task.category.label,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isStudy) RoyalBlue else LifeBadgeText
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (task.priority == TaskPriority.HIGH) UrgentRedBg else Color(0xFFE2E8F0))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = task.priority.label,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (task.priority == TaskPriority.HIGH) UrgentRedText else Color(0xFF475569)
                    )
                }

                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = RoyalBlue)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = task.title,
                fontSize = 21.sp,
                lineHeight = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Thẻ Hạn chót & Nhắc nhở
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("📅  Hạn chót", fontSize = 13.sp, color = Color(0xFF64748B))
                    Text(
                        text = formatRelativeDateLabel(task.date, task.time, referenceDate),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = Color(0xFFF1F5F9))
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("🔔  Nhắc nhở", fontSize = 13.sp, color = Color(0xFF64748B))
                    Text(
                        text = if (task.remind) "Trước 15 phút" else "Không bật",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Phần Ghi chú
            Text("Ghi chú", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF64748B))
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White)
                    .padding(14.dp)
            ) {
                Text(
                    text = task.note.ifBlank { "Chưa có ghi chú cho công việc này." },
                    fontSize = 13.sp,
                    color = if (task.note.isBlank()) Color(0xFF94A3B8) else Color(0xFF1E293B)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Phần Việc nhỏ (Subtasks)
            val doneSub = task.subtasks.count { it.done }
            val totalSub = task.subtasks.size
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Việc nhỏ", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF64748B))
                Text("$doneSub/$totalSub", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF475569))
            }

            Spacer(modifier = Modifier.height(6.dp))

            LinearProgressIndicator(
                progress = { if (totalSub == 0) 0f else doneSub.toFloat() / totalSub },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = RoyalBlue,
                trackColor = Color(0xFFDBE4F3)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White)
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                task.subtasks.forEachIndexed { index, sub ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (sub.done) RoyalBlue else Color.Transparent)
                                .border(
                                    width = 1.5.dp,
                                    color = if (sub.done) RoyalBlue else Color(0xFFCBD5E1),
                                    shape = RoundedCornerShape(6.dp)
                                )
                                .clickable { onToggleSubtask(task.id, index) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (sub.done) {
                                Text("✓", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Text(
                            text = sub.title,
                            fontSize = 13.sp,
                            color = if (sub.done) Color(0xFF94A3B8) else Color(0xFF1E293B),
                            textDecoration = if (sub.done) TextDecoration.LineThrough else TextDecoration.None,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onToggleSubtask(task.id, index) }
                        )

                        Text(
                            text = "🗑",
                            fontSize = 13.sp,
                            modifier = Modifier
                                .clickable { onRemoveSubtask(task.id, index) }
                                .padding(4.dp)
                        )
                    }
                    HorizontalDivider(color = Color(0xFFF1F5F9))
                }

                // Ô thêm việc nhỏ mới
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("+", fontSize = 16.sp, color = Color(0xFF94A3B8))
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (newSubtaskTitle.isEmpty()) {
                            Text("Thêm việc nhỏ", fontSize = 13.sp, color = Color(0xFF94A3B8))
                        }
                        BasicTextField(
                            value = newSubtaskTitle,
                            onValueChange = { newSubtaskTitle = it },
                            singleLine = true,
                            textStyle = TextStyle(fontSize = 13.sp, color = Color(0xFF1E293B)),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Text(
                        text = "Thêm",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = RoyalBlue,
                        modifier = Modifier
                            .clickable {
                                if (newSubtaskTitle.isNotBlank()) {
                                    onAddSubtask(task.id, newSubtaskTitle)
                                    newSubtaskTitle = ""
                                }
                            }
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }

        // Nút Đánh dấu hoàn thành (PATCH) & Xóa công việc (DELETE)
        Button(
            onClick = { onToggleDone(task.id) },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
        ) {
            Text(
                text = if (task.done) "Đánh dấu chưa xong" else "Đánh dấu hoàn thành",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        TextButton(
            onClick = { onDeleteTask(task.id) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Xóa công việc",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = UrgentRedText
            )
        }
    }

    if (showEditDialog && task != null) {
        var editTitle by remember(task) { mutableStateOf(task.title) }
        var editNote by remember(task) { mutableStateOf(task.note) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Sửa công việc", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = editTitle, onValueChange = { editTitle = it }, label = { Text("Tiêu đề") })
                    OutlinedTextField(value = editNote, onValueChange = { editNote = it }, label = { Text("Ghi chú") })
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onEditTask(task.id, editTitle, editNote)
                        showEditDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                ) {
                    Text("Cập nhật API")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("Hủy") }
            }
        )
    }
}

@Composable
private fun TaskCardRow(
    task: SmartTask,
    timeText: String,
    showUrgentBadge: Boolean,
    onToggleDone: () -> Unit,
    onOpenDetail: () -> Unit
) {
    val isStudy = task.category == TaskCategory.STUDY
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
            .clickable { onOpenDetail() }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(if (task.done) RoyalBlue else Color.Transparent)
                .border(
                    width = 1.5.dp,
                    color = if (task.done) RoyalBlue else Color(0xFFCBD5E1),
                    shape = CircleShape
                )
                .clickable { onToggleDone() },
            contentAlignment = Alignment.Center
        ) {
            if (task.done) {
                Text("✓", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = task.title,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (task.done) Color(0xFF94A3B8) else Color(0xFF1E293B),
                textDecoration = if (task.done) TextDecoration.LineThrough else TextDecoration.None
            )

            if (!task.done || timeText.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isStudy) StudyBadgeBg else LifeBadgeBg)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = task.category.label,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isStudy) RoyalBlue else LifeBadgeText
                        )
                    }
                    if (timeText.isNotEmpty()) {
                        Text(timeText, fontSize = 11.sp, color = Color(0xFF94A3B8))
                    }
                }
            }
        }

        if (showUrgentBadge) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(UrgentRedBg)
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text("Gấp", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = UrgentRedText)
            }
        } else {
            Text("›", fontSize = 18.sp, color = Color(0xFFCBD5E1))
        }
    }
}

@Composable
private fun CategoryStatCard(
    emoji: String,
    bg: Color,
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
                .background(bg),
            contentAlignment = Alignment.Center
        ) {
            Text(emoji, fontSize = 16.sp)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
        Text(subtitle, fontSize = 11.sp, color = Color(0xFF64748B))
    }
}

@Composable
private fun FilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) Color(0xFF0F172A) else Color.White)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) Color.White else Color(0xFF475569)
        )
    }
}

@Composable
private fun SmartTasksBottomBar(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    onAddClick: () -> Unit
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
            BottomTabItem("🏠", "Trang chủ", selectedTab == 0) { onSelectTab(0) }
            BottomTabItem("☰", "Danh sách", selectedTab == 1) { onSelectTab(1) }

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(RoyalBlue)
                    .clickable { onAddClick() },
                contentAlignment = Alignment.Center
            ) {
                Text("+", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }

            BottomTabItem("🔔", "Thông báo", false) { onSelectTab(2) }
            BottomTabItem("⚙️", "Cài đặt", false) { onSelectTab(3) }
        }
    }
}

@Composable
private fun BottomTabItem(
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
        Text(icon, fontSize = 15.sp)
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) RoyalBlue else Color(0xFF94A3B8)
        )
    }
}

@Composable
private fun LoadingStateView() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(color = RoyalBlue)
        Spacer(modifier = Modifier.height(12.dp))
        Text("Đang tải dữ liệu từ API...", fontSize = 14.sp, color = Color(0xFF64748B))
    }
}

@Composable
private fun ErrorStateView(errorMessage: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("⚠️ Không thể tải danh sách", fontSize = 17.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))
        Text(errorMessage, fontSize = 13.sp, color = Color(0xFF64748B), textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onRetry, colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)) {
            Text("Thử lại")
        }
    }
}

@Composable
private fun CreateTaskDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, TaskCategory, TaskPriority, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("20:00") }
    var category by remember { mutableStateOf(TaskCategory.STUDY) }
    var priority by remember { mutableStateOf(TaskPriority.MEDIUM) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Thêm việc mới (POST API)", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Tên công việc") }, singleLine = true)
                OutlinedTextField(value = time, onValueChange = { time = it }, label = { Text("Giờ (VD: 20:00)") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (cat in TaskCategory.entries) {
                        OutlinedButton(onClick = { category = cat }, modifier = Modifier.weight(1f)) {
                            Text(if (category == cat) "✓ ${cat.label}" else cat.label, fontSize = 11.sp)
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (prio in TaskPriority.entries) {
                        OutlinedButton(onClick = { priority = prio }, modifier = Modifier.weight(1f)) {
                            Text(if (priority == prio) "✓ ${prio.apiValue}" else prio.apiValue, fontSize = 10.sp)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(title, category, priority, time) },
                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
            ) {
                Text("Tạo mới")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy") }
        }
    )
}

private fun formatRelativeDateLabel(date: String, time: String, referenceDate: String): String {
    val prefix = when (date) {
        referenceDate -> "Hôm nay"
        "2026-10-21" -> "Ngày mai"
        else -> "Tuần này"
    }
    return "$prefix, $time"
}
