package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.MyApplicationTheme

private val ActionBlue = Color(0xFF1952A6)
private val CheckMaroon = Color(0xFF94293B)
private val GrayPanel = Color(0xFFDCDCDC)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyApplicationTheme(darkTheme = false, dynamicColor = false) {
                LibraryManagementApp()
            }
        }
    }
}

@Composable
fun LibraryManagementApp() {
    val manager = remember { LibraryManager() }
    var currentTab by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .statusBarsPadding()
                    .padding(top = 18.dp, bottom = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Hệ thống\nQuản lý Thư viện",
                    fontSize = 20.sp,
                    lineHeight = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A1A1A),
                    textAlign = TextAlign.Center
                )
            }
        },
        bottomBar = {
            LibraryBottomBar(
                selectedTab = currentTab,
                onSelectTab = { currentTab = it }
            )
        },
        containerColor = Color.White
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                0 -> ManageBorrowScreen(manager = manager)
                1 -> BookListTabScreen(manager = manager)
                2 -> StudentListTabScreen(
                    manager = manager,
                    onChooseStudent = { student ->
                        manager.selectStudent(student)
                        currentTab = 0
                    }
                )
            }
        }
    }
}

@Composable
private fun ManageBorrowScreen(manager: LibraryManager) {
    val activeStudent = manager.currentStudent
    val borrowedBooks = manager.getBorrowedBooksOf(activeStudent)

    var showChangeStudentDialog by remember { mutableStateOf(false) }
    var showBorrowBookDialog by remember { mutableStateOf(false) }
    var selectedBookDetail by remember { mutableStateOf<Book?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 22.dp, vertical = 12.dp)
    ) {
        Text(
            text = "Sinh viên",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1F1F1F)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Hàng hiển thị tên sinh viên + nút Thay đổi theo đúng mẫu
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, Color(0xFFBDBDBD), RoundedCornerShape(10.dp))
                    .background(Color.White)
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = activeStudent.name,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF1F1F1F)
                )
            }

            Button(
                onClick = { showChangeStudentDialog = true },
                modifier = Modifier.height(46.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ActionBlue)
            ) {
                Text(
                    text = "Thay đổi",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = "Danh sách sách",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1F1F1F)
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Khung nền xám chứa danh sách sách đang mượn theo hình đề bài
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 230.dp, max = 320.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(GrayPanel)
                .padding(16.dp)
        ) {
            if (borrowedBooks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Bạn chưa mượn quyển sách nào\nNhấn 'Thêm' để bắt đầu hành trình đọc sách!",
                        fontSize = 13.sp,
                        color = Color(0xFF4A4A4A),
                        textAlign = TextAlign.Center,
                        lineHeight = 19.sp
                    )
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(borrowedBooks, key = { it.id }) { book ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(2.dp, RoundedCornerShape(24.dp))
                                .clip(RoundedCornerShape(24.dp))
                                .clickable { selectedBookDetail = book },
                            shape = RoundedCornerShape(24.dp),
                            color = Color.White
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = true,
                                    onCheckedChange = { checked ->
                                        if (!checked) {
                                            manager.returnBook(activeStudent, book)
                                        }
                                    },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = CheckMaroon,
                                        checkmarkColor = Color.White
                                    )
                                )

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = book.title,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFF222222)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(26.dp))

        // Nút Thêm ở giữa phía dưới
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Button(
                onClick = { showBorrowBookDialog = true },
                modifier = Modifier
                    .width(175.dp)
                    .height(46.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ActionBlue)
            ) {
                Text(
                    text = "Thêm",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }

    // Hộp thoại chọn đổi sinh viên
    if (showChangeStudentDialog) {
        AlertDialog(
            onDismissRequest = { showChangeStudentDialog = false },
            title = { Text("Chọn sinh viên", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (student in manager.students) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (student.id == activeStudent.id) Color(0xFFE8F0FE) else Color(0xFFF8FAFC)
                                )
                                .clickable {
                                    manager.selectStudent(student)
                                    showChangeStudentDialog = false
                                }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = student.id == activeStudent.id,
                                onClick = {
                                    manager.selectStudent(student)
                                    showChangeStudentDialog = false
                                }
                            )
                            Column {
                                Text(student.name, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text(student.getProfileSummary(), fontSize = 12.sp, color = Color(0xFF64748B))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showChangeStudentDialog = false }) {
                    Text("Đóng")
                }
            }
        )
    }

    // Hộp thoại mượn thêm sách còn trong kho
    if (showBorrowBookDialog) {
        val availableBooks = manager.findBooks(onlyAvailable = true)
        AlertDialog(
            onDismissRequest = { showBorrowBookDialog = false },
            title = { Text("Chọn sách để mượn", fontWeight = FontWeight.Bold) },
            text = {
                if (availableBooks.isEmpty()) {
                    Text("Tất cả sách hiện đã được mượn hết. Bạn có thể thêm sách mới ở tab 'DS Sách'.")
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (book in availableBooks) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFFF8FAFC))
                                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(10.dp))
                                    .clickable {
                                        manager.borrowBook(activeStudent, book)
                                        showBorrowBookDialog = false
                                    }
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(book.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(book.getBookInfo(), fontSize = 12.sp, color = Color(0xFF64748B))
                                }
                                Text("+ Mượn", color = ActionBlue, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showBorrowBookDialog = false }) {
                    Text("Đóng")
                }
            }
        )
    }

    // Hộp thoại xem chi tiết thông tin sách (thể hiện Đa hình getBookInfo)
    selectedBookDetail?.let { book ->
        AlertDialog(
            onDismissRequest = { selectedBookDetail = null },
            title = { Text("Thông tin sách", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Mã sách: ${book.id}", fontSize = 14.sp)
                    Text("Phân loại: ${book.getCategoryName()}", fontSize = 14.sp, color = ActionBlue, fontWeight = FontWeight.SemiBold)
                    Text("Chi tiết: ${book.getBookInfo()}", fontSize = 14.sp)
                    Text("Người đang mượn: ${book.borrowerName ?: "Chưa có"}", fontSize = 14.sp)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        manager.returnBook(activeStudent, book)
                        selectedBookDetail = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CheckMaroon)
                ) {
                    Text("Trả sách")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedBookDetail = null }) {
                    Text("Đóng")
                }
            }
        )
    }
}

@Composable
private fun BookListTabScreen(manager: LibraryManager) {
    var keyword by remember { mutableStateOf("") }
    var showAddBookDialog by remember { mutableStateOf(false) }

    val filteredBooks = manager.findBooks(keyword)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        OutlinedTextField(
            value = keyword,
            onValueChange = { keyword = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Tìm kiếm tên sách...") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filteredBooks, key = { it.id }) { book ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF8FAFC))
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(book.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (book.isBorrowed) Color(0xFFFFEBEE) else Color(0xFFE8F5E9))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = if (book.isBorrowed) "Đang mượn (${book.borrowerName})" else "Còn sẵn",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (book.isBorrowed) CheckMaroon else Color(0xFF2E7D32)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = book.getBookInfo(),
                        fontSize = 13.sp,
                        color = Color(0xFF475569)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = { showAddBookDialog = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ActionBlue)
        ) {
            Text("+ Thêm sách mới vào thư viện", fontWeight = FontWeight.SemiBold)
        }
    }

    if (showAddBookDialog) {
        var title by remember { mutableStateOf("Sách 0${manager.books.size + 1}") }
        var author by remember { mutableStateOf("") }
        var topic by remember { mutableStateOf("") }
        var isTextBook by remember { mutableStateOf(true) }

        AlertDialog(
            onDismissRequest = { showAddBookDialog = false },
            title = { Text("Thêm sách mới", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Tên sách") }, singleLine = true)
                    OutlinedTextField(value = author, onValueChange = { author = it }, label = { Text("Tác giả") }, singleLine = true)
                    OutlinedTextField(value = topic, onValueChange = { topic = it }, label = { Text("Môn học / Chuyên đề") }, singleLine = true)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = isTextBook, onClick = { isTextBook = true })
                        Text("Giáo trình", fontSize = 13.sp)
                        Spacer(modifier = Modifier.width(10.dp))
                        RadioButton(selected = !isTextBook, onClick = { isTextBook = false })
                        Text("Tham khảo", fontSize = 13.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        manager.addBook(title, author, topic, isTextBook)
                        showAddBookDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ActionBlue)
                ) {
                    Text("Lưu")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddBookDialog = false }) { Text("Hủy") }
            }
        )
    }
}

@Composable
private fun StudentListTabScreen(
    manager: LibraryManager,
    onChooseStudent: (Student) -> Unit
) {
    var showAddStudentDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(manager.students, key = { it.id }) { student ->
                val isCurrent = student.id == manager.currentStudent.id
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isCurrent) Color(0xFFE8F0FE) else Color(0xFFF8FAFC))
                        .border(
                            width = 1.dp,
                            color = if (isCurrent) ActionBlue else Color(0xFFE2E8F0),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { onChooseStudent(student) }
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(student.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(student.getProfileSummary(), fontSize = 12.sp, color = Color(0xFF475569))
                    }
                    Text(
                        text = if (isCurrent) "Đang chọn" else "Chọn ›",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ActionBlue
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = { showAddStudentDialog = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ActionBlue)
        ) {
            Text("+ Thêm sinh viên mới", fontWeight = FontWeight.SemiBold)
        }
    }

    if (showAddStudentDialog) {
        var name by remember { mutableStateOf("") }
        var code by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddStudentDialog = false },
            title = { Text("Thêm sinh viên", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Họ và tên") }, singleLine = true)
                    OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Mã số sinh viên") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        manager.addStudent(name, code)
                        showAddStudentDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ActionBlue)
                ) {
                    Text("Lưu")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddStudentDialog = false }) { Text("Hủy") }
            }
        )
    }
}

@Composable
private fun LibraryBottomBar(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit
) {
    val labels = listOf("Quản lý", "DS Sách", "Sinh viên")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .navigationBarsPadding()
    ) {
        HorizontalDivider(color = Color(0xFFE0E0E0))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            labels.forEachIndexed { index, title ->
                val isSelected = selectedTab == index
                val tint = if (isSelected) ActionBlue else Color(0xFFB0B0B0)

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onSelectTab(index) }
                        .padding(horizontal = 18.dp, vertical = 4.dp)
                ) {
                    when (index) {
                        0 -> HomeTabIcon(color = tint, modifier = Modifier.size(24.dp))
                        1 -> DocTabIcon(color = tint, modifier = Modifier.size(24.dp))
                        2 -> UserTabIcon(color = tint, modifier = Modifier.size(24.dp))
                    }

                    Spacer(modifier = Modifier.height(3.dp))

                    Text(
                        text = title,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        color = tint
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeTabIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val roof = Path().apply {
            moveTo(w * 0.5f, h * 0.12f)
            lineTo(w * 0.1f, h * 0.48f)
            lineTo(w * 0.9f, h * 0.48f)
            close()
        }
        drawPath(roof, color = color)
        drawRect(
            color = color,
            topLeft = Offset(w * 0.22f, h * 0.46f),
            size = Size(w * 0.56f, h * 0.42f)
        )
        drawRect(
            color = Color.White,
            topLeft = Offset(w * 0.42f, h * 0.62f),
            size = Size(w * 0.16f, h * 0.26f)
        )
    }
}

@Composable
private fun DocTabIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.2f, h * 0.12f),
            size = Size(w * 0.6f, h * 0.76f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.08f, w * 0.08f)
        )
        for (lineIdx in 0..2) {
            val y = h * (0.34f + lineIdx * 0.17f)
            drawLine(
                color = Color.White,
                start = Offset(w * 0.32f, y),
                end = Offset(w * 0.68f, y),
                strokeWidth = w * 0.07f
            )
        }
    }
}

@Composable
private fun UserTabIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawCircle(
            color = color,
            radius = w * 0.20f,
            center = Offset(w * 0.5f, h * 0.32f)
        )
        drawArc(
            color = color,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(w * 0.18f, h * 0.56f),
            size = Size(w * 0.64f, h * 0.56f)
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun LibraryManagementAppPreview() {
    MyApplicationTheme(darkTheme = false, dynamicColor = false) {
        LibraryManagementApp()
    }
}
