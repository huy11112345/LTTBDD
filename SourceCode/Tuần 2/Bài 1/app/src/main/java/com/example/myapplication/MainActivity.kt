package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.MyApplicationTheme

// 1. Tạo class Student gồm name (String), email (String?), phone (String?)
class Student(
    val name: String,
    val email: String?,
    val phone: String?
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyApplicationTheme(darkTheme = false, dynamicColor = false) {
                StudentListScreen()
            }
        }
    }
}

@Composable
fun StudentListScreen() {
    // 2. Tạo list 5 sinh viên, trong đó có vài người thiếu email hoặc số điện thoại (null)
    val students = listOf(
        Student(name = "Nguyễn Văn An", email = "an@sv.edu.vn", phone = "0901 234 567"),
        Student(name = "Trần Thị Bình", email = null, phone = "0912 888 999"),
        Student(name = "Lê Minh Chi", email = "chi@sv.edu.vn", phone = null),
        Student(name = "Phạm Quốc Dũng", email = null, phone = null),
        Student(name = "Võ Thanh Em", email = "em@sv.edu.vn", phone = "0933 111 222")
    )

    // 5. Dùng vòng lặp for để đếm số sinh viên thiếu email
    var missingEmailCount = 0
    for (student in students) {
        if (student.email == null) {
            missingEmailCount++
        }
    }

    Scaffold(
        topBar = {
            // AppBar xanh đậm theo mẫu
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF284373))
                    .statusBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 16.dp)
            ) {
                Text(
                    text = "Danh sách sinh viên",
                    color = Color.White,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        containerColor = Color(0xFFF3F5F8)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // 3. Dùng vòng lặp for để tạo các thẻ sinh viên trong danh sách
            for (student in students) {
                // 4. Nếu một trường bị null thì hiện chữ "Chưa cập nhật" bằng toán tử Elvis ?:
                val emailText = student.email ?: "Chưa cập nhật"
                val phoneText = student.phone ?: "Chưa cập nhật"

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White)
                        .border(
                            width = 1.dp,
                            color = Color(0xFFE5E8EC),
                            shape = RoundedCornerShape(10.dp)
                        )
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Column {
                        Text(
                            text = student.name,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E293B)
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Row {
                            Text(
                                text = "Email: ",
                                fontSize = 13.sp,
                                color = Color(0xFF64748B)
                            )
                            Text(
                                text = emailText,
                                fontSize = 13.sp,
                                fontStyle = if (student.email == null) FontStyle.Italic else FontStyle.Normal,
                                color = if (student.email == null) Color(0xFFB45346) else Color(0xFF64748B)
                            )
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        Row {
                            Text(
                                text = "SĐT: ",
                                fontSize = 13.sp,
                                color = Color(0xFF64748B)
                            )
                            Text(
                                text = phoneText,
                                fontSize = 13.sp,
                                fontStyle = if (student.phone == null) FontStyle.Italic else FontStyle.Normal,
                                color = if (student.phone == null) Color(0xFFB45346) else Color(0xFF64748B)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
            }

            Spacer(modifier = Modifier.height(2.dp))

            // Thanh tổng kết ở cuối danh sách
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFE5ECF5))
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row {
                        Text(
                            text = "Tổng: ",
                            fontSize = 13.sp,
                            color = Color(0xFF475569)
                        )
                        Text(
                            text = "${students.size} sinh viên",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E293B)
                        )
                    }

                    Row {
                        Text(
                            text = "Thiếu email: ",
                            fontSize = 13.sp,
                            color = Color(0xFF475569)
                        )
                        Text(
                            text = "$missingEmailCount",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFD32F2F)
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun StudentListScreenPreview() {
    MyApplicationTheme(darkTheme = false, dynamicColor = false) {
        StudentListScreen()
    }
}
