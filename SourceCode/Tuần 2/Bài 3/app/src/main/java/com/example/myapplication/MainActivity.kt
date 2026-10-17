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
import androidx.compose.foundation.layout.width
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
import java.util.Locale

// 1. Tạo class Student gồm name (String) và score (Double?)
class Student(
    val name: String,
    val score: Double?
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyApplicationTheme(darkTheme = false, dynamicColor = false) {
                ClassScoreboardScreen()
            }
        }
    }
}

// Hàm xếp loại học lực (tái sử dụng từ Bài 2)
fun classifyScore(score: Double): String {
    if (score < 0.0 || score > 10.0) {
        return "Không hợp lệ"
    } else if (score >= 8.0) {
        return "Giỏi"
    } else if (score >= 6.5) {
        return "Khá"
    } else if (score >= 5.0) {
        return "Trung bình"
    } else {
        return "Yếu"
    }
}

// Hàm chọn màu chữ theo xếp loại bằng if / else
fun getRankTextColor(rank: String): Color {
    if (rank == "Giỏi") {
        return Color(0xFF2E7D32)
    } else if (rank == "Khá") {
        return Color(0xFF1565C0)
    } else if (rank == "Trung bình") {
        return Color(0xFFB45309)
    } else if (rank == "Yếu") {
        return Color(0xFFC62828)
    } else {
        return Color(0xFF94A3B8)
    }
}

@Composable
fun ClassScoreboardScreen() {
    // Khai báo sẵn dữ liệu: An 9.0 · Bình 7.2 · Chi (chưa có) · Dũng 4.5 · Em 5.8
    val students = listOf(
        Student(name = "Nguyễn Văn An", score = 9.0),
        Student(name = "Trần Thị Bình", score = 7.2),
        Student(name = "Lê Minh Chi", score = null),
        Student(name = "Phạm Quốc Dũng", score = 4.5),
        Student(name = "Võ Thanh Em", score = 5.8)
    )

    // 3. Dùng for + if để tính thống kê lớp
    var totalScore = 0.0
    var gradedCount = 0
    var goodStudentCount = 0
    var missingScoreCount = 0
    var highestScore = 0.0

    for (student in students) {
        val currentScore = student.score
        if (currentScore == null) {
            missingScoreCount++
        } else {
            totalScore += currentScore
            gradedCount++

            if (classifyScore(currentScore) == "Giỏi") {
                goodStudentCount++
            }

            if (gradedCount == 1 || currentScore > highestScore) {
                highestScore = currentScore
            }
        }
    }

    val averageScore = if (gradedCount > 0) totalScore / gradedCount else 0.0
    val averageText = String.format(Locale.US, "%.2f", averageScore)
    val highestText = String.format(Locale.US, "%.1f", highestScore)

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF284373))
                    .statusBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 16.dp)
            ) {
                Text(
                    text = "Bảng điểm lớp",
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
            // Thẻ thống kê điểm trung bình lớp màu xanh đậm
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF284373))
                    .padding(18.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Điểm trung bình lớp",
                        fontSize = 12.sp,
                        color = Color(0xFFBFD0EA)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = averageText,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Color(0x33FFFFFF))
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Giỏi",
                                fontSize = 11.sp,
                                color = Color(0xFFBFD0EA)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "$goodStudentCount",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        Spacer(modifier = Modifier.width(36.dp))

                        Column {
                            Text(
                                text = "Chưa có điểm",
                                fontSize = 11.sp,
                                color = Color(0xFFBFD0EA)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "$missingScoreCount",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        Spacer(modifier = Modifier.width(36.dp))

                        Column {
                            Text(
                                text = "Cao nhất",
                                fontSize = 11.sp,
                                color = Color(0xFFBFD0EA)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = highestText,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Tiêu đề danh sách
            Text(
                text = "DANH SÁCH · ${students.size} SINH VIÊN",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF64748B),
                letterSpacing = 0.4.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            // 2. Dùng for hiển thị tên, điểm, xếp loại. Nếu score == null thì hiện "Chưa có điểm"
            for (student in students) {
                val studentScore = student.score
                val rankLabel = if (studentScore == null) {
                    "Chưa có điểm"
                } else {
                    classifyScore(studentScore)
                }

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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = student.name,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E293B)
                            )

                            Spacer(modifier = Modifier.height(3.dp))

                            Text(
                                text = rankLabel,
                                fontSize = 12.sp,
                                fontStyle = if (studentScore == null) FontStyle.Italic else FontStyle.Normal,
                                fontWeight = if (studentScore == null) FontWeight.Normal else FontWeight.Medium,
                                color = if (studentScore == null) Color(0xFF94A3B8) else getRankTextColor(rankLabel)
                            )
                        }

                        Text(
                            text = if (studentScore == null) "—" else String.format(Locale.US, "%.1f", studentScore),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (studentScore == null) Color(0xFF94A3B8) else Color(0xFF1E293B)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ClassScoreboardScreenPreview() {
    MyApplicationTheme(darkTheme = false, dynamicColor = false) {
        ClassScoreboardScreen()
    }
}
