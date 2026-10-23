package com.example.myapplication

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Calendar
import java.util.Locale

@Composable
fun RenderComponentDetail(componentId: String) {
    when (componentId) {
        "Text" -> TextDetail()
        "Image" -> ImagesDetail()
        "TextField" -> TextFieldDetail()
        "PasswordField" -> PasswordFieldDetail()
        "Column" -> ColumnDetail()
        "Row" -> RowDetail()
        "Toggle" -> ToggleDetail()
        "Slider" -> SliderDetail()
        "DatePicker" -> DatePickerDetail()
        "Button" -> ButtonDetail()
        "Checkbox" -> CheckboxDetail()
        "RadioButton" -> RadioButtonDetail()
        "Picker" -> PickerDetail()
        "NavigationView" -> NavigationViewDetail()
        "TabBar" -> TabBarDetail()
        "Menu" -> MenuDetail()
        "List" -> ListDetail()
        "Card" -> CardDetail()
        "Divider" -> DividerDetail()
        else -> TextDetail()
    }
}

@Composable
private fun TextDetail() {
    val styledText = buildAnnotatedString {
        append("The ")

        pushStyle(SpanStyle(textDecoration = TextDecoration.LineThrough))
        append("quick")
        pop()

        append(" ")

        pushStyle(
            SpanStyle(
                color = Color(0xFFB87920),
                fontSize = 34.sp,
                fontWeight = FontWeight.Normal
            )
        )
        append("Brown")
        pop()

        append("\nfox j u m p s ")

        pushStyle(
            SpanStyle(
                fontWeight = FontWeight.Bold,
                fontStyle = FontStyle.Italic
            )
        )
        append("over")
        pop()

        append("\n")

        pushStyle(SpanStyle(textDecoration = TextDecoration.Underline))
        append("the")
        pop()

        append(" ")

        pushStyle(
            SpanStyle(
                fontFamily = FontFamily.Cursive,
                fontStyle = FontStyle.Italic,
                fontSize = 24.sp
            )
        )
        append("lazy")
        pop()

        append(" dog.")
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = styledText,
            fontSize = 26.sp,
            lineHeight = 42.sp,
            color = Color(0xFF1F1F1F)
        )

        Spacer(modifier = Modifier.height(18.dp))

        HorizontalDivider(color = Color(0xFFE2E8F0))
    }
}

@Composable
private fun ImagesDetail() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(6.dp))

        Image(
            painter = painterResource(id = R.drawable.uth),
            contentDescription = "UTH Logo & Campus",
            modifier = Modifier
                .fillMaxWidth()
                .height(185.dp)
                .clip(RoundedCornerShape(14.dp)),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "https://giaothongvantaitphcm.edu.vn/wp-content/uploads/2025/01/Logo-GTVT.png",
            fontSize = 12.sp,
            color = Color(0xFF334155),
            textDecoration = TextDecoration.Underline,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        )

        Spacer(modifier = Modifier.height(22.dp))

        Image(
            painter = painterResource(id = R.drawable.khuong_vien),
            contentDescription = "In app image",
            modifier = Modifier
                .fillMaxWidth()
                .height(185.dp)
                .clip(RoundedCornerShape(14.dp)),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "In app",
            fontSize = 13.sp,
            color = Color(0xFF475569)
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun TextFieldDetail() {
    var inputText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OutlinedTextField(
            value = inputText,
            onValueChange = { inputText = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            placeholder = {
                Text(
                    text = "Thông tin nhập",
                    color = Color(0xFF9E9E9E),
                    fontSize = 14.sp
                )
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = PrimaryBlue,
                unfocusedBorderColor = Color(0xFFC4C4C4)
            )
        )

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = if (inputText.isEmpty()) {
                "Tự động cập nhật dữ liệu theo textfield"
            } else {
                inputText
            },
            color = Color(0xFFD32F2F),
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun PasswordFieldDetail() {
    var password by remember { mutableStateOf("") }
    var visible by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            placeholder = {
                Text("Nhập mật khẩu", color = Color(0xFF9E9E9E))
            },
            visualTransformation = if (visible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            trailingIcon = {
                TextButton(onClick = { visible = !visible }) {
                    Text(
                        text = if (visible) "Ẩn" else "Hiện",
                        color = PrimaryBlue,
                        fontSize = 13.sp
                    )
                }
            }
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Độ dài mật khẩu: ${password.length} ký tự",
            fontSize = 14.sp,
            color = Color(0xFF475569)
        )
    }
}

@Composable
private fun ColumnDetail() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFFF3F5F8))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        for (i in 1..4) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (i % 2 == 0) Color(0xFF4A80F0) else Color(0xFFA7C2F4)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Column Item $i",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun RowDetail() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Top
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(4) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF3F5F8))
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    repeat(3) { colIndex ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(58.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (colIndex == 1) {
                                        Color(0xFF4A80F0)
                                    } else {
                                        Color(0xFFA7C2F4)
                                    }
                                )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ToggleDetail() {
    var wifiEnabled by remember { mutableStateOf(true) }
    var notificationEnabled by remember { mutableStateOf(true) }
    var batterySaver by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFFF8FAFC))
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(14.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ToggleItemRow("Wi-Fi", wifiEnabled) { wifiEnabled = it }
        HorizontalDivider(color = Color(0xFFE2E8F0))
        ToggleItemRow("Thông báo ứng dụng", notificationEnabled) { notificationEnabled = it }
        HorizontalDivider(color = Color(0xFFE2E8F0))
        ToggleItemRow("Tiết kiệm pin", batterySaver) { batterySaver = it }
    }
}

@Composable
private fun ToggleItemRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(text = label, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Text(
                text = if (checked) "Trạng thái: Đang bật" else "Trạng thái: Đang tắt",
                fontSize = 12.sp,
                color = if (checked) Color(0xFF2E7D32) else Color(0xFF64748B)
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SliderDetail() {
    var sliderValue by remember { mutableFloatStateOf(50f) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "${sliderValue.toInt()}%",
            fontSize = 38.sp,
            fontWeight = FontWeight.Bold,
            color = PrimaryBlue
        )

        Spacer(modifier = Modifier.height(12.dp))

        Slider(
            value = sliderValue,
            onValueChange = { sliderValue = it },
            valueRange = 0f..100f,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Kéo thanh trượt để chọn giá trị từ 0 đến 100",
            fontSize = 13.sp,
            color = Color(0xFF64748B)
        )
    }
}

@Composable
private fun DatePickerDetail() {
    val context = LocalContext.current
    val calendar = remember { Calendar.getInstance() }
    var selectedDate by remember {
        mutableStateOf(
            String.format(
                Locale.US,
                "%02d/%02d/%04d",
                calendar.get(Calendar.DAY_OF_MONTH),
                calendar.get(Calendar.MONTH) + 1,
                calendar.get(Calendar.YEAR)
            )
        )
    }
    var selectedTime by remember {
        mutableStateOf(
            String.format(
                Locale.US,
                "%02d:%02d",
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE)
            )
        )
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(CardLightBlue)
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Ngày & giờ đã chọn", fontSize = 13.sp, color = Color(0xFF334155))
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "$selectedDate — $selectedTime",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = {
                    DatePickerDialog(
                        context,
                        { _, year, month, dayOfMonth ->
                            selectedDate = String.format(
                                Locale.US,
                                "%02d/%02d/%04d",
                                dayOfMonth,
                                month + 1,
                                year
                            )
                        },
                        calendar.get(Calendar.YEAR),
                        calendar.get(Calendar.MONTH),
                        calendar.get(Calendar.DAY_OF_MONTH)
                    ).show()
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
            ) {
                Text("Chọn ngày")
            }

            OutlinedButton(
                onClick = {
                    TimePickerDialog(
                        context,
                        { _, hourOfDay, minute ->
                            selectedTime = String.format(Locale.US, "%02d:%02d", hourOfDay, minute)
                        },
                        calendar.get(Calendar.HOUR_OF_DAY),
                        calendar.get(Calendar.MINUTE),
                        true
                    ).show()
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Chọn giờ")
            }
        }
    }
}

@Composable
private fun ButtonDetail() {
    var clickCount by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Số lần bấm: $clickCount",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1E293B)
        )

        Button(
            onClick = { clickCount++ },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
        ) {
            Text("Primary Button (+1)")
        }

        FilledTonalButton(
            onClick = { clickCount += 5 },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Tonal Button (+5)")
        }

        OutlinedButton(
            onClick = { clickCount = 0 },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Reset về 0")
        }
    }
}

@Composable
private fun CheckboxDetail() {
    val options = listOf("Kotlin", "Jetpack Compose", "Material Design 3", "Android Studio")
    val selected = remember { mutableStateListOf("Kotlin", "Jetpack Compose") }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        for (option in options) {
            val isChecked = option in selected
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFF8FAFC))
                    .clickable {
                        if (isChecked) selected.remove(option) else selected.add(option)
                    }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = isChecked,
                    onCheckedChange = { checked ->
                        if (checked) {
                            if (option !in selected) selected.add(option)
                        } else {
                            selected.remove(option)
                        }
                    }
                )
                Text(text = option, fontSize = 15.sp, color = Color(0xFF1E293B))
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = if (selected.isEmpty()) "Chưa chọn mục nào" else "Đã chọn: ${selected.joinToString(", ")}",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = PrimaryBlue
        )
    }
}

@Composable
private fun RadioButtonDetail() {
    val levels = listOf("Cơ bản (Beginner)", "Trung bình (Intermediate)", "Nâng cao (Advanced)")
    var selectedLevel by remember { mutableStateOf(levels[0]) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        for (level in levels) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFF8FAFC))
                    .clickable { selectedLevel = level }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = selectedLevel == level,
                    onClick = { selectedLevel = level }
                )
                Text(text = level, fontSize = 15.sp, color = Color(0xFF1E293B))
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Lựa chọn hiện tại: $selectedLevel",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = PrimaryBlue
        )
    }
}

@Composable
private fun PickerDetail() {
    val majors = listOf(
        "Công nghệ thông tin",
        "Kỹ thuật phần mềm",
        "Hệ thống thông tin",
        "Khoa học dữ liệu",
        "An toàn thông tin"
    )
    var expanded by remember { mutableStateOf(false) }
    var chosenMajor by remember { mutableStateOf(majors[0]) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Chọn chuyên ngành từ danh sách:",
            fontSize = 14.sp,
            color = Color(0xFF64748B),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        Box(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, PrimaryBlue, RoundedCornerShape(12.dp))
                    .clickable { expanded = true }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = chosenMajor,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF1E293B)
                )
                Text(text = "▼", color = PrimaryBlue, fontSize = 13.sp)
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                for (major in majors) {
                    DropdownMenuItem(
                        text = { Text(major) },
                        onClick = {
                            chosenMajor = major
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun NavigationViewDetail() {
    var subPage by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(14.dp))
            .background(Color(0xFFF8FAFC))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Thanh Navigation bar mẫu có nút Back và Title
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PrimaryBlue)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (subPage != null) {
                    Text(
                        text = "← Quay lại",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clickable { subPage = null }
                            .padding(end = 12.dp)
                    )
                }
                Text(
                    text = subPage ?: "Trang chính",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (subPage == null) {
                    Text(
                        text = "Chọn một mục bên dưới để điều hướng sang màn hình con:",
                        fontSize = 13.sp,
                        color = Color(0xFF475569)
                    )
                    for (topic in listOf("Bài giảng Tuần 1", "Bài giảng Tuần 2", "Bài giảng Tuần 3")) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White)
                                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(10.dp))
                                .clickable { subPage = topic }
                                .padding(14.dp)
                        ) {
                            Text(text = "$topic  ›", fontWeight = FontWeight.Medium)
                        }
                    }
                } else {
                    Text(
                        text = "Đang xem nội dung của: $subPage",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )
                    Text(
                        text = "Bấm '← Quay lại' trên thanh tiêu đề để trở về Trang chính.",
                        fontSize = 13.sp,
                        color = Color(0xFF64748B)
                    )
                }
            }
        }
    }
}

@Composable
private fun TabBarDetail() {
    val tabs = listOf("Trang chủ", "Khám phá", "Cá nhân")
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Text(
                            text = title,
                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(16.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFFF3F5F8)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Nội dung mục: ${tabs[selectedTab]}",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = PrimaryBlue
            )
        }
    }
}

@Composable
private fun MenuDetail() {
    var menuExpanded by remember { mutableStateOf(false) }
    var lastAction by remember { mutableStateOf("Chưa chọn thao tác nào") }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box {
            Button(
                onClick = { menuExpanded = true },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
            ) {
                Text("Mở Menu thao tác ⋮")
            }

            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false }
            ) {
                for (action in listOf("Chỉnh sửa", "Chia sẻ", "Nhân bản", "Xóa mục")) {
                    DropdownMenuItem(
                        text = { Text(action) },
                        onClick = {
                            lastAction = "Đã chọn: $action"
                            menuExpanded = false
                        }
                    )
                }
            }
        }

        Text(
            text = lastAction,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF334155)
        )
    }
}

@Composable
private fun ListDetail() {
    val courses = listOf(
        "Lập trình thiết bị di động",
        "Cấu trúc dữ liệu & Giải thuật",
        "Cơ sở dữ liệu",
        "Mạng máy tính",
        "Công nghệ phần mềm",
        "Trí tuệ nhân tạo",
        "An toàn thông tin"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        itemsIndexed(courses) { index, title ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFF8FAFC))
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(10.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(PrimaryBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${index + 1}",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF1E293B)
                )
            }
        }
    }
}

@Composable
private fun CardDetail() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = CardLightBlue),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Jetpack Compose Card",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Card là khung chứa nội dung có bo góc, màu nền và đổ bóng giúp nhóm thông tin trực quan.",
                    fontSize = 13.sp,
                    color = Color(0xFF334155)
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "UTH — Đại học Giao thông Vận tải TP.HCM",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryBlue
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Học phần: Lập trình thiết bị di động",
                    fontSize = 13.sp,
                    color = Color(0xFF64748B)
                )
            }
        }
    }
}

@Composable
private fun DividerDetail() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFFF8FAFC))
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(14.dp))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column {
            Text("Phần 1: Giới thiệu", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text("Divider giúp phân tách rõ ràng giữa các vùng nội dung.", fontSize = 13.sp, color = Color(0xFF64748B))
        }

        HorizontalDivider(thickness = 1.dp, color = Color(0xFFCBD5E1))

        Column {
            Text("Phần 2: Thành phần UI", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text("Có thể tùy chỉnh độ dày (thickness) và màu sắc của đường kẻ.", fontSize = 13.sp, color = Color(0xFF64748B))
        }

        HorizontalDivider(thickness = 2.dp, color = PrimaryBlue)

        Column {
            Text("Phần 3: Kết luận", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text("Giúp bố cục màn hình gọn gàng, dễ đọc hơn.", fontSize = 13.sp, color = Color(0xFF64748B))
        }
    }
}
