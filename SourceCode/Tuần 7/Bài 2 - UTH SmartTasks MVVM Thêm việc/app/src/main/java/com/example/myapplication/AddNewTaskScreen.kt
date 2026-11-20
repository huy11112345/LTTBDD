package com.example.myapplication

import android.app.TimePickerDialog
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

private val PrimaryBlue = Color(0xFF2F55D4)
private val SelectedSoftBlue = Color(0xFFE9EFFD)
private val PageBg = Color(0xFFF5F6FA)

/**
 * Màn hình "Việc mới" (Add Task) thiết kế chuẩn UI/UX theo Slide 55 và kết nối AddTaskViewModel.
 */
@Composable
fun AddNewTaskMvvmScreen(
    addVm: AddTaskViewModel,
    nextId: Int,
    referenceDate: String,
    onCancel: () -> Unit,
    onTaskCreated: (SmartTask, String) -> Unit
) {
    val state by addVm.uiState.collectAsState()
    val context = LocalContext.current

    val triggerSave = {
        if (state.canSave) {
            addVm.saveNewTask(
                nextId = nextId,
                referenceDate = referenceDate,
                onSavedSuccess = onTaskCreated
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PageBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            // 1. Thanh điều hướng trên cùng: Hủy | Việc mới | Lưu
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Hủy",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = PrimaryBlue,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable {
                            addVm.resetForm()
                            onCancel()
                        }
                        .padding(vertical = 4.dp, horizontal = 4.dp)
                )

                Text(
                    text = "Việc mới",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )

                Text(
                    text = "Lưu",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (state.canSave) PrimaryBlue else Color(0xFFCBD5E1),
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(enabled = state.canSave) { triggerSave() }
                        .padding(vertical = 4.dp, horizontal = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 2. Khung nhập Tên công việc & Ghi chú
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Text(
                    text = "Tên công việc",
                    fontSize = 11.sp,
                    color = Color(0xFF94A3B8)
                )

                Spacer(modifier = Modifier.height(6.dp))

                Box(modifier = Modifier.fillMaxWidth()) {
                    if (state.title.isEmpty()) {
                        Text(
                            text = "Ví dụ: Ôn chương 4 – Giải thuật",
                            fontSize = 15.sp,
                            color = Color(0xFFCBD5E1)
                        )
                    }
                    BasicTextField(
                        value = state.title,
                        onValueChange = { addVm.onTitleChange(it) },
                        singleLine = true,
                        textStyle = TextStyle(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF0F172A)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = Color(0xFFF1F5F9))
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Ghi chú",
                    fontSize = 11.sp,
                    color = Color(0xFF94A3B8)
                )

                Spacer(modifier = Modifier.height(6.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    if (state.note.isEmpty()) {
                        Text(
                            text = "Thêm ghi chú (không bắt buộc)",
                            fontSize = 14.sp,
                            color = Color(0xFFCBD5E1)
                        )
                    }
                    BasicTextField(
                        value = state.note,
                        onValueChange = { addVm.onNoteChange(it) },
                        textStyle = TextStyle(
                            fontSize = 14.sp,
                            color = Color(0xFF1E293B)
                        ),
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            if (state.errorText != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = state.errorText!!, fontSize = 12.sp, color = Color(0xFFD32F2F))
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 3. Nhóm (Học tập | Cuộc sống)
            Text(
                text = "Nhóm",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF64748B)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                for (category in TaskCategory.entries) {
                    val isSelected = state.category == category
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) SelectedSoftBlue else Color.White)
                            .border(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) PrimaryBlue else Color(0xFFE2E8F0),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { addVm.onCategoryChange(category) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = category.label,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) PrimaryBlue else Color(0xFF334155)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 4. Ngày (Hôm nay | Ngày mai | Tuần này)
            Text(
                text = "Ngày",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF64748B)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (option in DueDateOption.entries) {
                    val isSelected = state.dueDateOption == option
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) SelectedSoftBlue else Color.White)
                            .border(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) PrimaryBlue else Color(0xFFE2E8F0),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { addVm.onDateOptionChange(option) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = option.label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) PrimaryBlue else Color(0xFF334155)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 5. Khung Giờ & Nhắc tôi (Switch xanh lá)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🕒", fontSize = 15.sp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Giờ",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF0F172A)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFF1F5F9))
                            .clickable {
                                val parts = state.time.split(":")
                                val initH = parts.getOrNull(0)?.toIntOrNull() ?: 19
                                val initM = parts.getOrNull(1)?.toIntOrNull() ?: 0
                                TimePickerDialog(
                                    context,
                                    { _, h, m ->
                                        addVm.onTimeChange(String.format(Locale.US, "%02d:%02d", h, m))
                                    },
                                    initH,
                                    initM,
                                    true
                                ).show()
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "${state.time}  🕒",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                HorizontalDivider(color = Color(0xFFF1F5F9))
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🔔", fontSize = 15.sp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Nhắc tôi",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF0F172A)
                            )
                            Text(
                                text = "Trước 15 phút",
                                fontSize = 11.sp,
                                color = Color(0xFF94A3B8)
                            )
                        }
                    }

                    Switch(
                        checked = state.remind,
                        onCheckedChange = { addVm.onRemindChange(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Color(0xFF34C759)
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 6. Mức ưu tiên (Segmented Control: Thấp | Vừa | Cao)
            Text(
                text = "Mức ưu tiên",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF64748B)
            )

            Spacer(modifier = Modifier.height(8.dp))

            val priorityItems = listOf(
                TaskPriority.LOW to "Thấp",
                TaskPriority.MEDIUM to "Vừa",
                TaskPriority.HIGH to "Cao"
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFE9ECF2))
                    .padding(3.dp)
            ) {
                for ((prio, shortLabel) in priorityItems) {
                    val isSelected = state.priority == prio
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .then(
                                if (isSelected) {
                                    Modifier.shadow(2.dp, RoundedCornerShape(8.dp))
                                } else {
                                    Modifier
                                }
                            )
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) Color.White else Color.Transparent)
                            .clickable { addVm.onPriorityChange(prio) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = shortLabel,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) Color(0xFF0F172A) else Color(0xFF64748B)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        // 7. Nút dưới cùng: Lưu công việc (xám mờ khi rỗng, xanh đậm khi đã nhập tiêu đề)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (state.canSave) PrimaryBlue else Color(0xFFE5E7EB))
                .clickable(enabled = state.canSave) { triggerSave() },
            contentAlignment = Alignment.Center
        ) {
            if (state.isSaving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.5.dp,
                    color = Color.White
                )
            } else {
                Text(
                    text = "Lưu công việc",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (state.canSave) Color.White else Color(0xFF9CA3AF)
                )
            }
        }
    }
}
