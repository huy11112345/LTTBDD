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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.MyApplicationTheme
import kotlinx.coroutines.delay

private val BrandBlue = Color(0xFF2F55D4)
private val SoftCardBlue = Color(0xFFF1F4FC)

// Điều hướng OOP bằng Sealed Class cho các màn hình
sealed class TodoRoute {
    data object Splash : TodoRoute()
    data class Onboarding(val stepIndex: Int) : TodoRoute()
    data object Home : TodoRoute()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyApplicationTheme(darkTheme = false, dynamicColor = false) {
                UthTodoApp()
            }
        }
    }
}

@Composable
fun UthTodoApp() {
    val repository = remember { UthTodoRepository() }
    val navStack = remember { mutableStateListOf<TodoRoute>(TodoRoute.Splash) }
    val currentRoute = navStack.last()

    BackHandler(enabled = navStack.size > 1) {
        navStack.removeAt(navStack.lastIndex)
    }

    when (val route = currentRoute) {
        TodoRoute.Splash -> SplashScreen(
            brandConfig = repository.brandConfig,
            onFinishSplash = {
                navStack.clear()
                navStack.add(TodoRoute.Onboarding(0))
            }
        )

        is TodoRoute.Onboarding -> {
            val stepModel = repository.getStepAt(route.stepIndex)
            OnboardingScreen(
                brandConfig = repository.brandConfig,
                stepModel = stepModel,
                currentIndex = route.stepIndex,
                totalSteps = repository.getStepCount(),
                onNextClick = {
                    if (stepModel.isFinalStep()) {
                        navStack.clear()
                        navStack.add(TodoRoute.Home)
                    } else {
                        navStack.add(TodoRoute.Onboarding(route.stepIndex + 1))
                    }
                },
                onSkipClick = {
                    navStack.clear()
                    navStack.add(TodoRoute.Home)
                }
            )
        }

        TodoRoute.Home -> TodoHomeScreen(
            repository = repository,
            onReplayOnboarding = {
                navStack.clear()
                navStack.add(TodoRoute.Splash)
            }
        )
    }
}

@Composable
private fun SplashScreen(
    brandConfig: AppBrandConfig,
    onFinishSplash: () -> Unit
) {
    LaunchedEffect(Unit) {
        delay(1700)
        onFinishSplash()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandBlue)
            .clickable { onFinishSplash() }
            .padding(28.dp)
    ) {
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Icon UTH Todo màu trắng ở trung tâm
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                ChecklistLogoGraphic(
                    primaryColor = BrandBlue,
                    secondaryColor = Color(0xFF94A3B8),
                    modifier = Modifier.size(44.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = brandConfig.appName,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = brandConfig.slogan,
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.85f)
            )
        }

        // Thanh tiến trình & Phiên bản ở cuối màn hình
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .width(96.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color.White.copy(alpha = 0.3f))
            ) {
                Box(
                    modifier = Modifier
                        .width(46.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color.White)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = brandConfig.versionLabel,
                fontSize = 10.sp,
                color = Color.White.copy(alpha = 0.75f)
            )
        }
    }
}

@Composable
private fun OnboardingScreen(
    brandConfig: AppBrandConfig,
    stepModel: OnboardingStepModel,
    currentIndex: Int,
    totalSteps: Int,
    onNextClick: () -> Unit,
    onSkipClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .padding(horizontal = 24.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Thanh đầu trang: Logo UTH Todo + nút Bỏ qua
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(BrandBlue),
                    contentAlignment = Alignment.Center
                ) {
                    ChecklistLogoGraphic(
                        primaryColor = Color.White,
                        secondaryColor = Color.White.copy(alpha = 0.75f),
                        modifier = Modifier.size(16.dp)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = brandConfig.appName,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B)
                )
            }

            Text(
                text = brandConfig.skipActionLabel,
                fontSize = 13.sp,
                color = Color(0xFF64748B),
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { onSkipClick() }
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            )
        }

        // Hình minh họa trung tâm (Đa hình theo từng lớp OnboardingStepModel)
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(width = 235.dp, height = 250.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(SoftCardBlue)
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                when (stepModel) {
                    is OrganizeOnboardingStep -> OrganizeStepIllustration(stepModel)
                    is CategorizeOnboardingStep -> CategorizeStepIllustration(stepModel)
                    is ReminderOnboardingStep -> ReminderStepIllustration(stepModel)
                }
            }
        }

        // Nội dung tiêu đề, mô tả, chỉ báo trang và nút Tiếp tục / Bắt đầu ngay
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stepModel.title,
                fontSize = 21.sp,
                lineHeight = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = stepModel.description,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = Color(0xFF64748B)
            )

            Spacer(modifier = Modifier.height(22.dp))

            // Dấu chấm chỉ trang (Page Indicator)
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (index in 0 until totalSteps) {
                    val isSelected = index == currentIndex
                    Box(
                        modifier = Modifier
                            .width(if (isSelected) 18.dp else 6.dp)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(if (isSelected) BrandBlue else Color(0xFFCBD5E1))
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = onNextClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
            ) {
                Text(
                    text = stepModel.actionButtonLabel,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun OrganizeStepIllustration(step: OrganizeOnboardingStep) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        for (row in step.previewRows) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
                    .padding(horizontal = 14.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (row.isChecked) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(BrandBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("✓", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .border(1.5.dp, Color(0xFFCBD5E1), CircleShape)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth(row.lineWidthFraction)
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFFDEE4F0))
                )
            }
        }
    }
}

@Composable
private fun CategorizeStepIllustration(step: CategorizeOnboardingStep) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        for (card in step.categoryCards) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White)
                    .padding(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(card.badgeBgHex))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = card.badgeTitle,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(card.badgeTextHex)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFFDEE4F0))
                )
            }
        }
    }
}

@Composable
private fun ReminderStepIllustration(step: ReminderOnboardingStep) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            BellIconGraphic(color = Color(0xFF334155), modifier = Modifier.size(28.dp))
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Text(
                text = step.sampleReminderLabel,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF1E293B)
            )
        }
    }
}

@Composable
private fun TodoHomeScreen(
    repository: UthTodoRepository,
    onReplayOnboarding: () -> Unit
) {
    var selectedFilter by remember { mutableStateOf<TodoGroupType?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    val visibleTasks = repository.getTasks(selectedFilter)

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BrandBlue)
                    .statusBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = repository.brandConfig.appName,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = repository.brandConfig.slogan,
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }

                Text(
                    text = "Onboarding",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = BrandBlue,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White)
                        .clickable { onReplayOnboarding() }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        },
        containerColor = Color(0xFFF4F6FB)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // Thanh lọc nhóm công việc (Tất cả / Học tập / Cuộc sống)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChipItem(
                    label = "Tất cả",
                    selected = selectedFilter == null,
                    onClick = { selectedFilter = null }
                )
                for (group in TodoGroupType.entries) {
                    FilterChipItem(
                        label = group.label,
                        selected = selectedFilter == group,
                        onClick = { selectedFilter = group }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(visibleTasks, key = { it.id }) { task ->
                    val group = task.getGroupType()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White)
                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(14.dp))
                            .clickable { repository.toggleTaskById(task.id) }
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = task.isDone,
                            onCheckedChange = { repository.toggleTaskById(task.id) },
                            colors = CheckboxDefaults.colors(checkedColor = BrandBlue)
                        )

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = task.title,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (task.isDone) Color(0xFF94A3B8) else Color(0xFF1E293B),
                                textDecoration = if (task.isDone) TextDecoration.LineThrough else TextDecoration.None
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(group.bgHex))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = group.label,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(group.textHex)
                                    )
                                }

                                Text(
                                    text = "⏰ ${task.reminderTime}",
                                    fontSize = 12.sp,
                                    color = Color(0xFF64748B)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { showAddDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
            ) {
                Text("+ Thêm công việc mới", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }

    if (showAddDialog) {
        AddTodoTaskDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { title, time, group ->
                repository.addNewTask(title, time, group)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun FilterChipItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) BrandBlue else Color.White)
            .border(
                width = 1.dp,
                color = if (selected) BrandBlue else Color(0xFFCBD5E1),
                shape = RoundedCornerShape(20.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) Color.White else Color(0xFF475569)
        )
    }
}

@Composable
private fun AddTodoTaskDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, TodoGroupType) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var reminderTime by remember { mutableStateOf("19:00") }
    var selectedGroup by remember { mutableStateOf(TodoGroupType.STUDY) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Thêm việc mới", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Tên công việc") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = reminderTime,
                    onValueChange = { reminderTime = it },
                    label = { Text("Giờ nhắc (VD: 19:00)") },
                    singleLine = true
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    for (group in TodoGroupType.entries) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clickable { selectedGroup = group }
                                .padding(end = 12.dp)
                        ) {
                            RadioButton(
                                selected = selectedGroup == group,
                                onClick = { selectedGroup = group }
                            )
                            Text(text = group.label, fontSize = 13.sp)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(title, reminderTime, selectedGroup) },
                colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
            ) {
                Text("Lưu")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    )
}

@Composable
private fun ChecklistLogoGraphic(
    primaryColor: Color,
    secondaryColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeW = w * 0.1f

        // Dòng 1: dấu tick + thanh ngang
        drawLine(
            color = primaryColor,
            start = Offset(w * 0.12f, h * 0.30f),
            end = Offset(w * 0.23f, h * 0.41f),
            strokeWidth = strokeW,
            cap = StrokeCap.Round
        )
        drawLine(
            color = primaryColor,
            start = Offset(w * 0.23f, h * 0.41f),
            end = Offset(w * 0.39f, h * 0.21f),
            strokeWidth = strokeW,
            cap = StrokeCap.Round
        )
        drawLine(
            color = primaryColor,
            start = Offset(w * 0.52f, h * 0.31f),
            end = Offset(w * 0.88f, h * 0.31f),
            strokeWidth = strokeW,
            cap = StrokeCap.Round
        )

        // Dòng 2: vòng tròn + thanh ngang
        drawCircle(
            color = secondaryColor,
            radius = w * 0.11f,
            center = Offset(w * 0.25f, h * 0.72f),
            style = Stroke(width = strokeW * 0.85f)
        )
        drawLine(
            color = secondaryColor,
            start = Offset(w * 0.52f, h * 0.72f),
            end = Offset(w * 0.88f, h * 0.72f),
            strokeWidth = strokeW,
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun BellIconGraphic(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.08f, cap = StrokeCap.Round)

        drawArc(
            color = color,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.2f, h * 0.15f),
            size = androidx.compose.ui.geometry.Size(w * 0.6f, h * 0.55f),
            style = stroke
        )
        drawLine(
            color = color,
            start = Offset(w * 0.2f, h * 0.42f),
            end = Offset(w * 0.2f, h * 0.72f),
            strokeWidth = w * 0.08f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = Offset(w * 0.8f, h * 0.42f),
            end = Offset(w * 0.8f, h * 0.72f),
            strokeWidth = w * 0.08f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = Offset(w * 0.12f, h * 0.72f),
            end = Offset(w * 0.88f, h * 0.72f),
            strokeWidth = w * 0.08f,
            cap = StrokeCap.Round
        )
        drawArc(
            color = color,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.38f, h * 0.70f),
            size = androidx.compose.ui.geometry.Size(w * 0.24f, h * 0.18f),
            style = stroke
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun UthTodoAppPreview() {
    MyApplicationTheme(darkTheme = false, dynamicColor = false) {
        UthTodoApp()
    }
}
